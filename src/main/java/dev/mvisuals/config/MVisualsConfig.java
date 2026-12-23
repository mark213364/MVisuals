package dev.mvisuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Client-only configuration persisted under .minecraft/config. */
public final class MVisualsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mvisuals.json");

    public boolean nickGlowEnabled = true;
    public String defaultPlayerColor = "#FF3B30";
    public boolean defaultOutline = true;
    public boolean defaultGlow = true;

    /** Keys are player names, normalized case-insensitively when accessed. */
    public Map<String, PlayerGlowOverride> playerOverrides = new LinkedHashMap<>();

    public static MVisualsConfig load() {
        if (Files.exists(FILE)) {
            try {
                MVisualsConfig loaded = GSON.fromJson(
                        Files.readString(FILE, StandardCharsets.UTF_8), MVisualsConfig.class);
                if (loaded != null) {
                    if (loaded.playerOverrides == null) loaded.playerOverrides = new LinkedHashMap<>();
                    return loaded;
                }
            } catch (Exception exception) {
                System.err.println("[MVisuals] Could not read config; using defaults: " + exception.getMessage());
            }
        }
        MVisualsConfig config = new MVisualsConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[MVisuals] Could not save config: " + exception.getMessage());
        }
    }

    public PlayerGlowOverride getOverride(String playerName) {
        return playerOverrides.get(key(playerName));
    }

    public void setOverride(String playerName, PlayerGlowOverride override) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be blank");
        }
        playerOverrides.put(key(playerName), override);
        save();
    }

    public void removeOverride(String playerName) {
        if (playerName != null) {
            playerOverrides.remove(key(playerName));
            save();
        }
    }

    public String colorFor(String playerName) {
        PlayerGlowOverride override = getOverride(playerName);
        return override != null && override.enabled
                ? PlayerGlowOverride.normalizeColor(override.color)
                : PlayerGlowOverride.normalizeColor(defaultPlayerColor);
    }

    private static String key(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
