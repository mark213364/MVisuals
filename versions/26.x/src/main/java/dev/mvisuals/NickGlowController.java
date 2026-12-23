package dev.mvisuals;

import dev.mvisuals.v26.MVisualsClient;
import dev.mvisuals.config.MVisualsConfig;
import dev.mvisuals.config.PlayerGlowOverride;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.Optional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Client-only player outline controller for the unobfuscated 26.x game APIs.
 * Team assignments are made only in the local client scoreboard and are restored
 * when an override stops applying or the client leaves the world.
 */
public final class NickGlowController {
    private static final Map<UUID, AppliedGlow> APPLIED = new HashMap<>();

    private static final class AppliedGlow {
        final Player player;
        final Scoreboard scoreboard;
        final PlayerTeam visualTeam;
        String previousTeamName;
        final boolean previousGlowing;

        AppliedGlow(Player player, Scoreboard scoreboard, PlayerTeam visualTeam,
                    String previousTeamName, boolean previousGlowing) {
            this.player = player;
            this.scoreboard = scoreboard;
            this.visualTeam = visualTeam;
            this.previousTeamName = previousTeamName;
            this.previousGlowing = previousGlowing;
        }
    }

    private NickGlowController() {}

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(NickGlowController::tick);
    }

    private static void tick(Minecraft client) {
        if (client.level == null || client.player == null) {
            restoreAll();
            return;
        }

        MVisualsConfig config = MVisualsClient.config();
        if (config == null || !config.nickGlowEnabled) {
            restoreAll();
            return;
        }

        Scoreboard scoreboard = client.level.getScoreboard();
        Set<UUID> seen = new HashSet<>();
        double maxDistanceSquared = config.renderDistance * config.renderDistance;

        for (Player player : client.level.players()) {
            if (player == client.player || player.isRemoved() || !player.isAlive()) continue;
            if (client.player.distanceToSqr(player) > maxDistanceSquared) continue;

            UUID id = player.getUUID();
            seen.add(id);
            PlayerGlowOverride override = config.getOverride(player.getGameProfile().name());
            boolean enabled = override == null || override.enabled;
            if (!enabled) {
                restore(id);
                continue;
            }

            boolean outline = override != null ? override.useOutline : config.defaultOutline;
            boolean glow = override != null ? override.useGlow : config.defaultGlow;
            if (!outline && !glow) {
                restore(id);
                continue;
            }

            apply(player, scoreboard, config.colorFor(player.getGameProfile().name()), outline || glow);
        }

        for (UUID id : new HashSet<>(APPLIED.keySet())) {
            if (!seen.contains(id)) restore(id);
        }
    }

    private static void apply(Player player, Scoreboard scoreboard, String hexColor, boolean glowing) {
        UUID id = player.getUUID();
        AppliedGlow applied = APPLIED.get(id);
        String scoreboardName = player.getScoreboardName();

        if (applied == null || applied.scoreboard != scoreboard) {
            if (applied != null) restore(id);
            String teamName = "mvisuals_" + id.toString().replace("-", "");
            PlayerTeam visualTeam = scoreboard.getPlayerTeam(teamName);
            if (visualTeam == null) visualTeam = scoreboard.addPlayerTeam(teamName);
            String previousTeam = scoreboard.getPlayersTeam(scoreboardName) == null
                    ? null : scoreboard.getPlayersTeam(scoreboardName).getName();
            applied = new AppliedGlow(player, scoreboard, visualTeam, previousTeam, player.hasGlowingTag());
            APPLIED.put(id, applied);
        } else {
            PlayerTeam currentTeam = scoreboard.getPlayersTeam(scoreboardName);
            if (currentTeam != null && currentTeam != applied.visualTeam) {
                applied.previousTeamName = currentTeam.getName();
            } else if (currentTeam == null) {
                applied.previousTeamName = null;
            }
        }

        setTeamColor(applied.visualTeam, parseRgb(hexColor));
        if (scoreboard.getPlayersTeam(scoreboardName) != applied.visualTeam) {
            scoreboard.removePlayerFromTeam(scoreboardName);
            scoreboard.addPlayerToTeam(scoreboardName, applied.visualTeam);
        }
        player.setGlowingTag(glowing);
    }

    private static int parseRgb(String value) {
        try {
            return Integer.parseInt(PlayerGlowOverride.normalizeColor(value).substring(1), 16);
        } catch (RuntimeException ignored) {
            return 0xFF3B30;
        }
    }

    private static String nearestTeamColorName(int rgb) {
        String best = "RED";
        long bestDistance = Long.MAX_VALUE;
        for (String candidate : new String[]{"BLACK", "DARK_BLUE", "DARK_GREEN", "DARK_AQUA", "DARK_RED", "DARK_PURPLE", "GOLD", "GRAY", "DARK_GRAY", "BLUE", "GREEN", "AQUA", "RED", "LIGHT_PURPLE", "YELLOW", "WHITE"}) {
            int other = switch (candidate) {
                case "BLACK" -> 0x000000;
                case "DARK_BLUE" -> 0x0000AA;
                case "DARK_GREEN" -> 0x00AA00;
                case "DARK_AQUA" -> 0x00AAAA;
                case "DARK_RED" -> 0xAA0000;
                case "DARK_PURPLE" -> 0xAA00AA;
                case "GOLD" -> 0xFFAA00;
                case "GRAY" -> 0xAAAAAA;
                case "DARK_GRAY" -> 0x555555;
                case "BLUE" -> 0x5555FF;
                case "GREEN" -> 0x55FF55;
                case "AQUA" -> 0x55FFFF;
                case "RED" -> 0xFF5555;
                case "LIGHT_PURPLE" -> 0xFF55FF;
                case "YELLOW" -> 0xFFFF55;
                case "WHITE" -> 0xFFFFFF;
                default -> -1;
            };
            if (other < 0) continue;
            int dr = ((rgb >> 16) & 255) - ((other >> 16) & 255);
            int dg = ((rgb >> 8) & 255) - ((other >> 8) & 255);
            int db = (rgb & 255) - (other & 255);
            long distance = (long) dr * dr + (long) dg * dg + (long) db * db;
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setTeamColor(PlayerTeam team, int rgb) {
        String colorName = nearestTeamColorName(rgb);
        try {
            Method setter;
            try {
                setter = team.getClass().getMethod("setColor", Optional.class);
                java.lang.reflect.Type generic = setter.getGenericParameterTypes()[0];
                Class<?> colorType = (Class<?>) ((ParameterizedType) generic).getActualTypeArguments()[0];
                Object color = Enum.valueOf((Class<? extends Enum>) colorType.asSubclass(Enum.class), colorName);
                setter.invoke(team, Optional.of(color));
            } catch (NoSuchMethodException ignored) {
                Class<?> formatting = Class.forName("net.minecraft.ChatFormatting");
                Object color = Enum.valueOf((Class<? extends Enum>) formatting.asSubclass(Enum.class), colorName);
                setter = team.getClass().getMethod("setColor", formatting);
                setter.invoke(team, color);
            }
        } catch (ReflectiveOperationException | ClassCastException ignored) {
            // Keep the outline functional with its default color if a future API changes again.
        }
    }

    private static void restore(UUID id) {
        AppliedGlow applied = APPLIED.remove(id);
        if (applied == null) return;

        String scoreboardName = applied.player.getScoreboardName();
        if (applied.scoreboard.getPlayersTeam(scoreboardName) == applied.visualTeam) {
            applied.scoreboard.removePlayerFromTeam(scoreboardName);
            if (applied.previousTeamName != null) {
                PlayerTeam previous = applied.scoreboard.getPlayerTeam(applied.previousTeamName);
                if (previous != null) applied.scoreboard.addPlayerToTeam(scoreboardName, previous);
            }
        }
        applied.player.setGlowingTag(applied.previousGlowing);
        if (applied.visualTeam.getPlayers().isEmpty()) {
            applied.scoreboard.removePlayerTeam(applied.visualTeam);
        }
    }

    private static void restoreAll() {
        for (UUID id : new HashSet<>(APPLIED.keySet())) restore(id);
    }
}
