package dev.mvisuals.v26;

import dev.mvisuals.config.MVisualsConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Reflection-backed client renderer for the 26.x GUI extraction API.
 * The Fabric HUD callback changed signatures during the 26.x line; resolving
 * the interface at runtime keeps this source compatible with each supported
 * Fabric API while keeping all drawing on the client.
 */
public final class MVisualsRenderer {
    private static Object previousEspTarget;
    private static boolean previousEspGlow;
    private static Object gammaOption;
    private static Object previousGamma;
    private static final Map<UUID, Float> LAST_HEALTH = new HashMap<>();
    private static final Map<UUID, double[]> LAST_POSITIONS = new HashMap<>();
    private static final Map<UUID, DamagePopup> DAMAGE_POPUPS = new HashMap<>();
    private static int trailTick;

    private static final class DamagePopup {
        final String name;
        final float amount;
        int ticks = 35;
        DamagePopup(String name, float amount) { this.name = name; this.amount = amount; }
    }

    private MVisualsRenderer() {}

    public static void initialize() {
        registerHudElement();
        ClientTickEvents.END_CLIENT_TICK.register(MVisualsRenderer::tick);
    }

    private static void registerHudElement() {
        try {
            Class<?> elementType = Class.forName("net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement");
            Class<?> registry = Class.forName("net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry");
            Class<?> identifier = Class.forName("net.minecraft.resources.Identifier");
            Object id = createIdentifier(identifier, "mvisuals", "overlay");
            InvocationHandler handler = (proxy, method, args) -> {
                if (method.getName().equals("extractRenderState") && args != null && args.length > 0) {
                    renderHud(args[0]);
                    return null;
                }
                if (method.getName().equals("update")) return null;
                if (method.getName().equals("toString")) return "MVisualsHudElement";
                if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                if (method.getName().equals("equals")) return proxy == (args == null ? null : args[0]);
                return null;
            };
            Object element = Proxy.newProxyInstance(elementType.getClassLoader(), new Class<?>[]{elementType}, handler);
            Method addLast = registry.getMethod("addLast", identifier, elementType);
            addLast.invoke(null, id, element);
        } catch (ReflectiveOperationException error) {
            System.err.println("[MVisuals] Could not register 26.x HUD element: " + error);
        }
    }

    private static Object createIdentifier(Class<?> type, String namespace, String path) throws ReflectiveOperationException {
        try { return type.getMethod("fromNamespaceAndPath", String.class, String.class).invoke(null, namespace, path); }
        catch (NoSuchMethodException ignored) {
            try { return type.getMethod("of", String.class, String.class).invoke(null, namespace, path); }
            catch (NoSuchMethodException ignoredAgain) { return type.getMethod("parse", String.class).invoke(null, namespace + ":" + path); }
        }
    }

    private static void tick(Minecraft client) {
        MVisualsConfig config = MVisualsClient.config();
        if (client == null || config == null || client.player == null || client.level == null) {
            restoreEsp();
            restoreGamma();
            return;
        }
        updateTargetEsp(client, config);
        updateFullbright(client, config);
        tickPlayerEffects(client, config);
    }

    private static void updateTargetEsp(Minecraft client, MVisualsConfig config) {
        restoreEsp();
        if (!config.targetEsp || client.hitResult == null) return;
        Object target = invoke(client.hitResult, "getEntity");
        if (target == null || target == client.player || !Boolean.TRUE.equals(invoke(target, "isAlive"))) return;
        previousEspGlow = Boolean.TRUE.equals(invoke(target, "hasGlowingTag"));
        previousEspTarget = target;
        invoke(target, "setGlowingTag", true);
    }

    private static void restoreEsp() {
        if (previousEspTarget != null) {
            invoke(previousEspTarget, "setGlowingTag", previousEspGlow);
            previousEspTarget = null;
        }
    }

    private static void updateFullbright(Minecraft client, MVisualsConfig config) {
        try {
            Object options = field(client, "options");
            Object option = field(options, "gamma");
            if (option == null) option = invoke(options, "gamma");
            if (option == null) return;
            if (config.fullbright) {
                if (gammaOption == null) {
                    gammaOption = option;
                    previousGamma = invoke(option, "get");
                    if (previousGamma == null) previousGamma = invoke(option, "getValue");
                }
                invoke(option, "set", 1.0);
                invoke(option, "setValue", 1.0);
            } else restoreGamma();
        } catch (RuntimeException ignored) { }
    }

    private static void restoreGamma() {
        if (gammaOption != null && previousGamma != null) {
            invoke(gammaOption, "set", previousGamma);
            invoke(gammaOption, "setValue", previousGamma);
        }
        gammaOption = null;
        previousGamma = null;
    }

    private static void renderHud(Object graphics) {
        Minecraft client = Minecraft.getInstance();
        MVisualsConfig c = MVisualsClient.config();
        if (client == null || c == null || client.player == null || client.level == null) return;
        int width = number(invoke(graphics, "guiWidth"), 320);
        int height = number(invoke(graphics, "guiHeight"), 180);
        Object font = field(client, "font");
        int x = 12, y = 12;

        if (c.coordinatesHud) {
            Object pos = invoke(client.player, "blockPosition");
            String line = "XYZ  " + number(invoke(pos, "getX"), 0) + " / "
                    + number(invoke(pos, "getY"), 0) + " / " + number(invoke(pos, "getZ"), 0);
            panel(graphics, font, line, x, y, 0xFF8B5CF6);
            y += 25;
        }
        if (c.performanceHud) {
            int fps = number(invoke(client, "getFps"), 0);
            panel(graphics, font, "FPS  " + fps, x, y, 0xFF38BDF8);
            y += 25;
        }
        if (c.keystrokesHud) {
            Object options = field(client, "options");
            String[] keys = {"keyUp", "keyLeft", "keyDown", "keyRight", "keyJump"};
            String[] labels = {"W", "A", "S", "D", "SPACE"};
            int[] offsets = {0, 22, 44, 66, 88};
            for (int i = 0; i < keys.length; i++) {
                Object mapping = field(options, keys[i]);
                boolean pressed = Boolean.TRUE.equals(invoke(mapping, "isDown"));
                fill(graphics, x + offsets[i], y, x + offsets[i] + (i == 4 ? 42 : 19), y + 19,
                        pressed ? 0xFF8B5CF6 : 0xB91A1B27);
                drawText(graphics, font, labels[i], x + offsets[i] + 4, y + 5, 0xFFFFFFFF);
            }
            y += 27;
        }
        if (c.armorHud || c.durabilityHud) {
            Object inventory = invoke(client.player, "getInventory");
            for (int slot = 0; slot < 4; slot++) {
                Object stack = invoke(inventory, "getArmor", slot);
                if (stack == null || Boolean.TRUE.equals(invoke(stack, "isEmpty"))) continue;
                int itemX = 12 + slot * 42;
                if (c.armorHud) invoke(graphics, "item", stack, itemX, height - 58);
                int damage = number(invoke(stack, "getDamageValue"), 0);
                int max = number(invoke(stack, "getMaxDamage"), 0);
                if (c.durabilityHud && max > 0) drawText(graphics, font,
                        (slot == 0 ? "H " : slot == 1 ? "C " : slot == 2 ? "L " : "B ")
                                + Math.max(0, max - damage), itemX, height - 38, 0xFFE5E7EB);
            }
        }
        if (c.hungerHud) {
            Object food = invoke(client.player, "getFoodData");
            panel(graphics, font, "FOOD  " + number(invoke(food, "getFoodLevel"), 20), 12, height - 68, 0xFFF59E0B);
        }
        if (c.clockHud) {
            long time = ((Number) invokeOr(client.level, "getDayTime", 0L)).longValue() % 24000L;
            long dayTicks = (time + 6000L) % 24000L;
            int hour = (int) (dayTicks / 1000L);
            int minute = (int) ((dayTicks % 1000L) * 60L / 1000L);
            panel(graphics, font, String.format(Locale.ROOT, "%02d:%02d", hour, minute), width - 78, 12, 0xFF38BDF8);
        }
        if (c.compassHud) {
            Object direction = invoke(client.player, "getDirection");
            String facing = String.valueOf(invoke(direction, "getName")).toUpperCase(Locale.ROOT);
            panel(graphics, font, "FACING  " + facing, width - 130, height - 30, 0xFF8B5CF6);
        }
        if (c.nearbyPlayersHud) renderNearby(graphics, font, client, width);
        if (c.targetHud) renderTarget(graphics, font, client, height);
        if (c.damageVignette) renderVignette(graphics, width, height, client.player);
        if (c.customCrosshair) renderCrosshair(graphics, width, height, c);
        if (c.totemHud) renderTotem(graphics, font, client, width, height);
        if (c.potionHud) renderEffects(graphics, font, client, width);
        if (c.damageNumbers) renderDamagePopups(graphics, font, width);
    }

    private static void tickPlayerEffects(Minecraft client, MVisualsConfig config) {
        Object rawPlayers = invoke(client.level, "players");
        if (!(rawPlayers instanceof Collection<?> players)) return;
        trailTick++;
        if (!config.hitParticles) LAST_HEALTH.clear();
        if (!config.playerTrails) LAST_POSITIONS.clear();

        for (Object player : players) {
            if (player == client.player || !Boolean.TRUE.equals(invoke(player, "isAlive"))) continue;
            UUID id = (UUID) invoke(player, "getUUID");
            if (id == null) continue;
            float health = (float) numberDouble(invoke(player, "getHealth"), 0.0);
            Float previousHealth = LAST_HEALTH.put(id, health);
            if (previousHealth != null && health < previousHealth - 0.01f) {
                float damage = previousHealth - health;
                if (config.damageNumbers) DAMAGE_POPUPS.put(id, new DamagePopup(componentText(invoke(player, "getName")), damage));
                if (config.hitParticles) {
                int count = config.hitColor ? 10 : 6;
                String particle = config.hitParticleStyle == null ? "DAMAGE_INDICATOR" : config.hitParticleStyle;
                if (!config.hitColor && "DAMAGE_INDICATOR".equals(particle)) particle = "CRIT";
                if (!java.util.List.of("CRIT", "END_ROD", "SOUL_FIRE", "HEART").contains(particle)) particle = "DAMAGE_INDICATOR";
                String particleField = switch (particle) {
                    case "CRIT" -> "CRIT";
                    case "END_ROD" -> "END_ROD";
                    case "SOUL_FIRE" -> "SOUL_FIRE_FLAME";
                    case "HEART" -> "HEART";
                    default -> "DAMAGE_INDICATOR";
                };
                for (int i = 0; i < count; i++) {
                    double ox = (Math.random() - 0.5) * numberDouble(invoke(player, "getBbWidth"), 0.6);
                    double oy = Math.random() * numberDouble(invoke(player, "getBbHeight"), 1.8);
                    double oz = (Math.random() - 0.5) * numberDouble(invoke(player, "getBbWidth"), 0.6);
                    spawnParticle(client.level, particleField,
                            numberDouble(invoke(player, "getX"), 0) + ox,
                            numberDouble(invoke(player, "getY"), 0) + oy,
                            numberDouble(invoke(player, "getZ"), 0) + oz,
                            ox * 0.15, 0.04 + Math.random() * 0.08, oz * 0.15);
                }
                }
            }

            double px = numberDouble(invoke(player, "getX"), 0);
            double py = numberDouble(invoke(player, "getY"), 0) + 0.12;
            double pz = numberDouble(invoke(player, "getZ"), 0);
            double[] previous = LAST_POSITIONS.put(id, new double[]{px, py, pz});
            if (config.playerTrails && previous != null && trailTick % 2 == 0) {
                double dx = px - previous[0], dy = py - previous[1], dz = pz - previous[2];
                if (dx * dx + dy * dy + dz * dz > 0.0025) {
                    spawnParticle(client.level, "END_ROD",
                            previous[0] * 0.65 + px * 0.35,
                            previous[1] * 0.65 + py * 0.35,
                            previous[2] * 0.65 + pz * 0.35,
                            0, 0.015, 0);
                }
            }
        }

        LAST_HEALTH.keySet().removeIf(id -> players.stream().noneMatch(p -> id.equals(invoke(p, "getUUID"))));
        LAST_POSITIONS.keySet().removeIf(id -> players.stream().noneMatch(p -> id.equals(invoke(p, "getUUID"))));
        DAMAGE_POPUPS.values().removeIf(popup -> --popup.ticks <= 0);
    }

    private static void spawnParticle(Object level, String fieldName, double x, double y, double z,
                                       double vx, double vy, double vz) {
        try {
            Class<?> types = Class.forName("net.minecraft.core.particles.ParticleTypes");
            Object particle = types.getField(fieldName).get(null);
            invoke(level, "addParticle", particle, x, y, z, vx, vy, vz);
        } catch (ReflectiveOperationException ignored) { }
    }

    private static void renderDamagePopups(Object graphics, Object font, int width) {
        int row = 0;
        for (DamagePopup popup : DAMAGE_POPUPS.values()) {
            int alpha = Math.min(255, popup.ticks * 7);
            int color = (alpha << 24) | 0x00FF6677;
            String text = "-" + String.format(Locale.ROOT, "%.1f", popup.amount) + "  " + popup.name;
            drawText(graphics, font, text, width / 2 - text.length() * 3, 62 + row * 16, color);
            row++;
            if (row >= 5) break;
        }
    }

    private static void renderNearby(Object graphics, Object font, Minecraft client, int width) {
        Object players = invoke(client.level, "players");
        if (!(players instanceof Collection<?> collection)) return;
        int y = 12;
        for (Object player : collection) {
            if (player == client.player) continue;
            String name = componentText(invoke(player, "getName"));
            double distance = numberDouble(invoke(client.player, "distanceTo", player), 0.0);
            String line = name + "  " + String.format(Locale.ROOT, "%.0fm", distance);
            drawText(graphics, font, line, Math.max(8, width - 150), y, 0xFFE5E7EB);
            y += 14;
            if (y > 100) break;
        }
    }

    private static void renderTarget(Object graphics, Object font, Minecraft client, int height) {
        Object hit = client.hitResult;
        Object target = invoke(hit, "getEntity");
        if (target == null || target == client.player || !Boolean.TRUE.equals(invoke(target, "isAlive"))) return;
        String name = componentText(invoke(target, "getName"));
        float health = (float) numberDouble(invoke(target, "getHealth"), 0.0);
        float max = (float) Math.max(1.0, numberDouble(invoke(target, "getMaxHealth"), 20.0));
        int x = 12, y = height - 92;
        fill(graphics, x, y, x + 172, y + 68, 0xD91A1B27);
        fill(graphics, x, y, x + 3, y + 68, 0xFF8B5CF6);
        drawText(graphics, font, name, x + 10, y + 8, 0xFFFFFFFF);
        drawText(graphics, font, String.format(Locale.ROOT, "%.1f / %.1f HP", health, max), x + 10, y + 25, 0xFFD1D5DB);
        fill(graphics, x + 10, y + 48, x + 160, y + 55, 0xFF414354);
        fill(graphics, x + 10, y + 48, x + 10 + Math.round(150 * Math.max(0, Math.min(1, health / max))), y + 55,
                health / max > 0.5f ? 0xFF55D68B : 0xFFFF626E);
    }

    private static void renderTotem(Object graphics, Object font, Minecraft client, int width, int height) {
        Object inventory = invoke(client.player, "getInventory");
        Object item = invokeStatic("net.minecraft.world.item.Items", "TOTEM_OF_UNDYING");
        int count = number(invoke(inventory, "countItem", item), 0);
        panel(graphics, font, "TOTEM  " + count, width - 105, height - 56, 0xFFF59E0B);
    }

    private static void renderEffects(Object graphics, Object font, Minecraft client, int width) {
        Object active = invoke(client.player, "getActiveEffects");
        if (!(active instanceof Collection<?> effects)) return;
        int y = 34, shown = 0;
        for (Object effect : effects) {
            if (shown++ >= 5) break;
            String name = String.valueOf(invoke(effect, "getDescriptionId"));
            int duration = number(invoke(effect, "getDuration"), 0) / 20;
            drawText(graphics, font, name + "  " + duration + "s", width - 150, y, 0xFFE5E7EB);
            y += 15;
        }
    }

    private static void renderVignette(Object graphics, int width, int height, Object player) {
        int hurt = number(field(player, "hurtTime"), 0);
        if (hurt <= 0) return;
        int alpha = Math.min(130, hurt * 12);
        int color = (alpha << 24) | 0x00F04455;
        int edge = Math.max(10, Math.min(width, height) / 10);
        fill(graphics, 0, 0, width, edge, color);
        fill(graphics, 0, height - edge, width, height, color);
        fill(graphics, 0, edge, edge, height - edge, color);
        fill(graphics, width - edge, edge, width, height - edge, color);
    }

    private static void renderCrosshair(Object graphics, int width, int height, MVisualsConfig c) {
        int cx = width / 2, cy = height / 2, color = parseColor(c.crosshairColor);
        if ("DOT".equals(c.crosshairStyle)) {
            int radius = Math.max(1, c.crosshairThickness);
            if (c.crosshairOutline) fill(graphics, cx - radius - 1, cy - radius - 1, cx + radius + 2, cy + radius + 2, 0xCC000000);
            fill(graphics, cx - radius, cy - radius, cx + radius + 1, cy + radius + 1, color);
            return;
        }
        if ("CIRCLE".equals(c.crosshairStyle)) {
            int radius = Math.max(3, c.crosshairSize);
            for (int angle = 0; angle < 360; angle += 8) {
                double radians = Math.toRadians(angle);
                int px = cx + (int) Math.round(Math.cos(radians) * radius);
                int py = cy + (int) Math.round(Math.sin(radians) * radius);
                if (c.crosshairOutline) fill(graphics, px - 2, py - 2, px + 3, py + 3, 0xCC000000);
                fill(graphics, px - 1, py - 1, px + 2, py + 2, color);
            }
            return;
        }
        int thickness = Math.max(1, c.crosshairThickness);
        int gap = Math.max(0, c.crosshairGap);
        if (c.crosshairOutline) {
            fill(graphics, cx - gap - thickness - 1, cy - thickness - 1,
                    cx + gap + thickness + 2, cy + thickness + 2, 0xCC000000);
        }
        fill(graphics, cx - gap - thickness, cy - thickness, cx - gap, cy + thickness + 1, color);
        fill(graphics, cx + gap, cy - thickness, cx + gap + thickness, cy + thickness + 1, color);
        fill(graphics, cx - thickness, cy - gap - thickness, cx + thickness + 1, cy - gap, color);
        fill(graphics, cx - thickness, cy + gap, cx + thickness + 1, cy + gap + thickness, color);
    }

    private static void panel(Object graphics, Object font, String text, int x, int y, int accent) {
        int width = text.length() * 6 + 16;
        fill(graphics, x, y, x + width, y + 20, 0xB91A1B27);
        fill(graphics, x, y, x + 2, y + 20, accent);
        drawText(graphics, font, text, x + 8, y + 6, 0xFFE5E7EB);
    }

    private static void fill(Object graphics, int x1, int y1, int x2, int y2, int color) {
        invoke(graphics, "fill", x1, y1, x2, y2, color);
    }

    private static void drawText(Object graphics, Object font, String text, int x, int y, int color) {
        if (font == null) return;
        invoke(graphics, "text", font, text, x, y, color, false);
    }

    private static int parseColor(String hex) {
        try { return (int) (0xFF000000L | Long.parseLong(hex.replace("#", ""), 16)); }
        catch (RuntimeException ignored) { return 0xFFFFFFFF; }
    }

    private static String componentText(Object component) {
        Object value = invoke(component, "getString");
        return value == null ? String.valueOf(component) : String.valueOf(value);
    }

    private static Object invokeStatic(String className, String method) {
        try { return Class.forName(className).getField(method).get(null); }
        catch (ReflectiveOperationException ignored) { return null; }
    }

    private static Object field(Object target, String name) {
        if (target == null) return null;
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                Field f = type.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (ReflectiveOperationException ignored) {
                type = type.getSuperclass();
            }
        }
        return null;
    }

    private static Object invokeOr(Object target, String method, Object fallback) {
        Object value = invoke(target, method);
        return value == null ? fallback : value;
    }

    private static Object invoke(Object target, String method, Object... args) {
        if (target == null) return null;
        for (Method candidate : target.getClass().getMethods()) {
            if (!candidate.getName().equals(method) || candidate.getParameterCount() != args.length) continue;
            try {
                Object[] converted = convertArguments(candidate.getParameterTypes(), args);
                if (converted != null) return candidate.invoke(target, converted);
            } catch (ReflectiveOperationException | IllegalArgumentException ignored) { }
        }
        return null;
    }

    private static Object[] convertArguments(Class<?>[] types, Object[] args) {
        Object[] converted = args.clone();
        for (int i = 0; i < types.length; i++) {
            if (args[i] == null) { if (types[i].isPrimitive()) return null; continue; }
            if (types[i].isInstance(args[i])) continue;
            if (args[i] instanceof Number n && (types[i] == int.class || types[i] == Integer.class)) converted[i] = n.intValue();
            else if (args[i] instanceof Number n && (types[i] == long.class || types[i] == Long.class)) converted[i] = n.longValue();
            else if (args[i] instanceof Number n && (types[i] == double.class || types[i] == Double.class)) converted[i] = n.doubleValue();
            else if (args[i] instanceof Boolean && (types[i] == boolean.class || types[i] == Boolean.class)) continue;
            else return null;
        }
        return converted;
    }

    private static int number(Object value, int fallback) { return value instanceof Number n ? n.intValue() : fallback; }
    private static double numberDouble(Object value, double fallback, Object... args) {
        if (value instanceof Number n) return n.doubleValue();
        return fallback;
    }
}
