package dev.mvisuals.render;

import dev.mvisuals.MVisualsClient;
import dev.mvisuals.config.MVisualsConfig;
import dev.mvisuals.render.HudMatrices;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** Client-side visual modules and HUD renderers. */
public final class MVisualsRenderer {
    private static final Map<UUID, Float> LAST_HEALTH = new HashMap<>();
    private static final List<TotemPopup> TOTEM_POPUPS = new ArrayList<>();
    private static final class TotemPopup { final String name; int ticks = 60; TotemPopup(String name) { this.name = name; } }
    public static void onTotemPop(PlayerEntity player) {
        if (!MVisualsClient.config().totemPopNotifications || player == null) return;
        TOTEM_POPUPS.add(new TotemPopup(player.getName().getString()));
        while (TOTEM_POPUPS.size() > 4) TOTEM_POPUPS.remove(0);
    }

    private static final Map<UUID, Vec3d> LAST_TRAIL_POSITIONS = new HashMap<>();
    private static final Map<UUID, DamagePopup> DAMAGE_POPUPS = new HashMap<>();
    private static final Map<UUID, Float> DAMAGE_HEALTH = new HashMap<>();
    private static final class DamagePopup {
        final Vec3d position;
        final float amount;
        int ticks = 30;
        DamagePopup(Vec3d position, float amount) { this.position = position; this.amount = amount; }
    }
    private static double savedGamma = -1.0;
    private static int trailTick;
    private static float hudAnimationProgress = 0.0f;
    private static LivingEntity espTarget;
    private static boolean espTargetWasGlowing;
    private MVisualsRenderer() {}

    public static void initialize() {
        WorldRenderCompat.register();
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MVisualsConfig config = MVisualsClient.config();
            HudMatrices.push(drawContext);
            float animationScale = config.hudAnimations ? 0.94f + 0.06f * hudAnimationProgress : 1.0f;
            float hudScale = (float) Math.max(0.5, Math.min(1.5, config.hudScale)) * (config.compactHud ? 0.85f : 1.0f) * animationScale;
            HudMatrices.scale(drawContext, hudScale, hudScale);
            renderTargetHud(drawContext);
            renderDamageVignette(drawContext);
            renderArmorHud(drawContext);
            renderPotionHud(drawContext);
            renderScaledWidget(drawContext, "coordinates", 12, 12, () -> renderCoordinatesHud(drawContext));
            renderScaledWidget(drawContext, "performance", 12, 36, () -> renderPerformanceHud(drawContext));
            renderScaledWidget(drawContext, "keystrokes", 12, 64, () -> renderKeystrokesHud(drawContext));
            renderTotemHud(drawContext);
            renderDurabilityHud(drawContext);
            renderCompassHud(drawContext);
            renderHungerHud(drawContext);
            renderClockHud(drawContext);
            renderScaledWidget(drawContext, "nearby", clientWidthMinus126(), clientHeightMinus138(), () -> renderNearbyPlayersHud(drawContext));
            renderTotemPopNotifications(drawContext);
            HudMatrices.pop(drawContext);
            renderCustomCrosshair(drawContext);
        });
        ClientTickEvents.END_CLIENT_TICK.register(MVisualsRenderer::tickHitParticles);
        ClientTickEvents.END_CLIENT_TICK.register(MVisualsRenderer::tickDamageNumbers);
        ClientTickEvents.END_CLIENT_TICK.register(MVisualsRenderer::tickVisualEffects);
    }

    /** Applies reversible client-only effects and emits lightweight player trail particles. */
    private static void tickVisualEffects(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            LAST_TRAIL_POSITIONS.clear();
            restoreGamma(client);
            return;
        }
        MVisualsConfig config = MVisualsClient.config();
        if (config.hudAnimations) hudAnimationProgress = Math.min(1.0f, hudAnimationProgress + (float) config.hudAnimationSpeed);
        else hudAnimationProgress = 1.0f;
        updateTargetEsp(client, config);
        if (config.fullbright) {
            if (savedGamma < 0.0) savedGamma = client.options.getGamma().getValue();
            client.options.getGamma().setValue(1.0);
        } else { restoreGamma(client); }
        trailTick++;
        if (!config.playerTrails) { LAST_TRAIL_POSITIONS.clear(); return; }
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || !player.isAlive() || player.isRemoved()) continue;
            UUID id = player.getUuid();
            Vec3d current = new Vec3d(player.getX(), player.getY() + 0.12, player.getZ());
            Vec3d previous = LAST_TRAIL_POSITIONS.put(id, current);
            if (previous != null && trailTick % 2 == 0 && previous.squaredDistanceTo(current) > 0.0025) {
                double x = previous.x * 0.65 + current.x * 0.35;
                double y = previous.y * 0.65 + current.y * 0.35;
                double z = previous.z * 0.65 + current.z * 0.35;
                client.particleManager.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.015, 0.0);
            }
        }
        LAST_TRAIL_POSITIONS.keySet().removeIf(id -> client.world.getPlayers().stream().noneMatch(player -> player.getUuid().equals(id)));
    }

    private static void updateTargetEsp(MinecraftClient client, MVisualsConfig config) {
        if (espTarget != null && espTarget.isGlowing()) espTarget.setGlowing(espTargetWasGlowing);
        espTarget = null;
        if (!config.targetEsp || !(client.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target) || target == client.player || !target.isAlive()) return;
        espTarget = target;
        espTargetWasGlowing = target.isGlowing();
        target.setGlowing(true);
    }

    private static void renderArmorHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !MVisualsClient.config().armorHud) return;
        int center = client.getWindow().getScaledWidth() / 2;
        int y = client.getWindow().getScaledHeight() - 58;
        int slot = 0;
        for (net.minecraft.entity.EquipmentSlot equipmentSlot : new net.minecraft.entity.EquipmentSlot[] { net.minecraft.entity.EquipmentSlot.HEAD, net.minecraft.entity.EquipmentSlot.CHEST, net.minecraft.entity.EquipmentSlot.LEGS, net.minecraft.entity.EquipmentSlot.FEET }) {
            net.minecraft.item.ItemStack stack = client.player.getEquippedStack(equipmentSlot);
            int x = center - 42 + slot * 22;
            context.fill(x - 2, y - 2, x + 20, y + 20, 0xA91A1B27);
            if (!stack.isEmpty()) context.drawItem(stack, x, y);
            slot++;
        }
    }

    private static void renderPotionHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !MVisualsClient.config().potionHud) return;
        int x = client.getWindow().getScaledWidth() - 132;
        int y = 12;
        int shown = 0;
        for (StatusEffectInstance effect : client.player.getStatusEffects()) {
            if (shown >= 6) break;
            String name = effect.getEffectType().value().getName().getString();
            int seconds = Math.max(0, effect.getDuration() / 20);
            String duration = String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            context.fill(x - 5, y - 3, x + 125, y + 15, 0xA91A1B27);
            context.drawText(client.textRenderer, Text.literal(name), x, y, 0xFFE5E7EB, false);
            int durationWidth = client.textRenderer.getWidth(duration);
            context.drawText(client.textRenderer, Text.literal(duration), x + 120 - durationWidth, y, 0xFFC4B5FD, false);
            y += 21;
            shown++;
        }
    }
    private static void restoreGamma(MinecraftClient client) {
        if (savedGamma >= 0.0 && client.options != null) {
            client.options.getGamma().setValue(savedGamma);
            savedGamma = -1.0;
        }
    }

    private static void renderDamageVignette(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || !MVisualsClient.config().damageVignette) return;
        float strength = Math.min(1.0f, client.player.hurtTime / 10.0f);
        if (strength <= 0.0f) return;
        int alpha = Math.min(150, Math.round(115.0f * strength));
        int color = (alpha << 24) | 0x00F04455;
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        int edge = Math.max(12, Math.min(width, height) / 9);
        context.fill(0, 0, width, edge, color);
        context.fill(0, height-edge, width, height, color);
        context.fill(0, edge, edge, height-edge, color);
        context.fill(width-edge, edge, width, height-edge, color);
    }
    private static void tickHitParticles(MinecraftClient client) {
        if (client.world == null || client.player == null) { LAST_HEALTH.clear(); return; }
        MVisualsConfig config = MVisualsClient.config();
        if (!config.hitParticles) { LAST_HEALTH.clear(); return; }
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || !player.isAlive()) continue;
            UUID id = player.getUuid();
            float health = player.getHealth();
            Float previous = LAST_HEALTH.put(id, health);
            if (previous != null && health < previous - 0.01f) {
                int count = config.hitColor ? 10 : 6;
                for (int i = 0; i < count; i++) {
                    double ox = (client.world.random.nextDouble() - 0.5) * player.getWidth();
                    double oy = client.world.random.nextDouble() * player.getHeight();
                    double oz = (client.world.random.nextDouble() - 0.5) * player.getWidth();
                    client.particleManager.addParticle(hitParticle(config),
                            player.getX() + ox, player.getY() + oy, player.getZ() + oz,
                            ox * 0.15, 0.04 + client.world.random.nextDouble() * 0.08, oz * 0.15);
                }
            }
        }
        Iterator<UUID> iterator = LAST_HEALTH.keySet().iterator();
        while (iterator.hasNext()) {
            UUID id = iterator.next();
            boolean present = client.world.getPlayers().stream().anyMatch(p -> p.getUuid().equals(id));
            if (!present) iterator.remove();
        }
    }

    private static net.minecraft.particle.ParticleEffect hitParticle(MVisualsConfig config) {
        return switch (config.hitParticleStyle == null ? "DAMAGE_INDICATOR" : config.hitParticleStyle) {
            case "CRIT" -> ParticleTypes.CRIT;
            case "END_ROD" -> ParticleTypes.END_ROD;
            case "SOUL_FIRE" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "HEART" -> ParticleTypes.HEART;
            default -> config.hitColor ? ParticleTypes.DAMAGE_INDICATOR : ParticleTypes.CRIT;
        };
    }

    private static void renderTargetHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || !MVisualsClient.config().targetHud) return;
        if (!(client.crosshairTarget instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity target)
                || target == client.player || !target.isAlive()) return;

        int x = 12, y = client.getWindow().getScaledHeight() - 104, w = 166, h = 76;
        context.fill(x, y, x + w, y + h, 0xD91A1B27);
        context.fill(x, y, x + 3, y + h, 0xFF8B5CF6);
        String name = target.getName().getString();
        if (name.length() > 18) name = name.substring(0, 18);
        context.drawText(client.textRenderer, Text.literal(name), x + 10, y + 8, 0xFFFFFFFF, true);
        float max = Math.max(1.0f, target.getMaxHealth());
        float health = Math.max(0.0f, Math.min(1.0f, target.getHealth() / max));
        context.drawText(client.textRenderer, Text.literal(String.format(java.util.Locale.ROOT, "%.1f / %.1f HP", target.getHealth(), max)),
                x + 10, y + 23, 0xFFD1D5DB, false);
        String details = String.format(java.util.Locale.ROOT, "DIST %.1fm  ARMOR %d", client.player.distanceTo(target), target.getArmor());
        context.drawText(client.textRenderer, Text.literal(details), x + 10, y + 40, 0xFFB8C0D4, false);
        int barX = x + 10, barY = y + 57, barW = w - 20;
        context.fill(barX, barY, barX + barW, barY + 6, 0xFF414354);
        context.fill(barX, barY, barX + Math.round(barW * health), barY + 6, health > 0.5f ? 0xFF55D68B : 0xFFFF626E);
    }

    private static int FiftyEight() { return 58; }



    private static int clientWidthMinus126() { return MinecraftClient.getInstance().getWindow().getScaledWidth() - 126; }
    private static int clientHeightMinus138() { return MinecraftClient.getInstance().getWindow().getScaledHeight() - 138; }

    private static void renderScaledWidget(net.minecraft.client.gui.DrawContext context, String id, int fallbackX, int fallbackY, Runnable renderer) {
        double scale = MVisualsClient.config().hudScales.getOrDefault(id, 1.0);
        if (Math.abs(scale - 1.0) < 0.001) { renderer.run(); return; }
        int x = hudPositionX(id, fallbackX);
        int y = hudPositionY(id, fallbackY);
        HudMatrices.push(context);
        HudMatrices.translate(context, x, y);
        HudMatrices.scale(context, (float) scale, (float) scale);
        HudMatrices.translate(context, -x, -y);
        renderer.run();
        HudMatrices.pop(context);
    }

    private static int hudPositionX(String id, int fallback) {
        var position = MVisualsClient.config().hudPositions.get(id);
        return position == null ? fallback : position.x;
    }

    private static int hudPositionY(String id, int fallback) {
        var position = MVisualsClient.config().hudPositions.get(id);
        return position == null ? fallback : position.y;
    }

    private static void renderCoordinatesHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !MVisualsClient.config().coordinatesHud) return;
        var pos = client.player.getBlockPos();
        String line = String.format(java.util.Locale.ROOT, "XYZ  %d  /  %d  /  %d", pos.getX(), pos.getY(), pos.getZ());
        int x = hudPositionX("coordinates", 12), y = hudPositionY("coordinates", 12), w = client.textRenderer.getWidth(line) + 14;
        context.fill(x, y, x + w, y + 20, 0xB91A1B27);
        context.fill(x, y, x + 2, y + 20, 0xFF8B5CF6);
        context.drawText(client.textRenderer, Text.literal(line), x + 8, y + 6, 0xFFE5E7EB, false);
    }

    private static void renderPerformanceHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !MVisualsClient.config().performanceHud) return;
        int ping = -1;
        if (client.getNetworkHandler() != null) {
            var entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        String line = "FPS " + client.getCurrentFps() + "  •  " + (ping < 0 ? "Ping --" : "Ping " + ping + "ms");
        int x = hudPositionX("performance", 12), y = hudPositionY("performance", 36), w = client.textRenderer.getWidth(line) + 14;
        context.fill(x, y, x + w, y + 20, 0xB91A1B27);
        context.fill(x, y, x + 2, y + 20, 0xFF38BDF8);
        context.drawText(client.textRenderer, Text.literal(line), x + 8, y + 6, 0xFFE5E7EB, false);
    }

    private static void renderKeystrokesHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !MVisualsClient.config().keystrokesHud) return;
        var options = client.options;
        int x = hudPositionX("keystrokes", 12), y = hudPositionY("keystrokes", 64), s = 19, gap = 3;
        drawKey(context, client, x + s + gap, y, s, "W", options.forwardKey.isPressed());
        drawKey(context, client, x, y + s + gap, s, "A", options.leftKey.isPressed());
        drawKey(context, client, x + s + gap, y + s + gap, s, "S", options.backKey.isPressed());
        drawKey(context, client, x + (s + gap) * 2, y + s + gap, s, "D", options.rightKey.isPressed());
        drawKey(context, client, x, y + (s + gap) * 2, s * 3 + gap * 2, "SPACE", options.jumpKey.isPressed());
    }

    private static void drawKey(net.minecraft.client.gui.DrawContext context, MinecraftClient client,
                                int x, int y, int width, String label, boolean pressed) {
        int background = pressed ? 0xFF8B5CF6 : 0xB91A1B27;
        context.fill(x, y, x + width, y + 19, background);
        int textWidth = client.textRenderer.getWidth(label);
        context.drawText(client.textRenderer, Text.literal(label), x + (width - textWidth) / 2,
                y + 6, 0xFFFFFFFF, false);
    }


    private static void renderTotemHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !MVisualsClient.config().totemHud) return;
        int count = client.player.getInventory().count(net.minecraft.item.Items.TOTEM_OF_UNDYING);
        if (client.player.getOffHandStack().isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING)) count++;
        String label = "TOTEM  " + count;
        int width = client.textRenderer.getWidth(label) + 18;
        int x = client.getWindow().getScaledWidth() - width - 12;
        int y = client.getWindow().getScaledHeight() - 34;
        context.fill(x, y, x + width, y + 22, 0xC91A1B27);
        context.fill(x, y, x + 2, y + 22, 0xFFF59E0B);
        context.drawItem(new net.minecraft.item.ItemStack(net.minecraft.item.Items.TOTEM_OF_UNDYING), x + 6, y + 3);
        context.drawText(client.textRenderer, Text.literal(label), x + 28, y + 7, 0xFFE5E7EB, false);
    }

    private static void renderDurabilityHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !MVisualsClient.config().durabilityHud) return;
        int x = 12, y = client.getWindow().getScaledHeight() - 48;
        int shown = 0;
        for (net.minecraft.entity.EquipmentSlot equipmentSlot : new net.minecraft.entity.EquipmentSlot[] { net.minecraft.entity.EquipmentSlot.HEAD, net.minecraft.entity.EquipmentSlot.CHEST, net.minecraft.entity.EquipmentSlot.LEGS, net.minecraft.entity.EquipmentSlot.FEET }) {
            net.minecraft.item.ItemStack stack = client.player.getEquippedStack(equipmentSlot);
            if (stack.isEmpty() || !stack.isDamageable()) continue;
            int max = stack.getMaxDamage();
            int remaining = Math.max(0, max - stack.getDamage());
            int percent = max <= 0 ? 100 : Math.round(remaining * 100.0f / max);
            int color = percent > 60 ? 0xFF55D68B : percent > 25 ? 0xFFF59E0B : 0xFFFF626E;
            int rowY = y - shown * 19;
            context.fill(x, rowY, x + 112, rowY + 16, 0xB91A1B27);
            context.drawItem(stack, x + 3, rowY - 1);
            context.drawText(client.textRenderer, Text.literal(percent + "%"), x + 25, rowY + 4, color, false);
            context.fill(x + 54, rowY + 6, x + 105, rowY + 11, 0xFF414354);
            context.fill(x + 54, rowY + 6, x + 54 + Math.round(51 * percent / 100.0f), rowY + 11, color);
            shown++;
        }
    }

    private static void renderCompassHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !MVisualsClient.config().compassHud) return;
        String direction = client.player.getHorizontalFacing().name();
        String label = "FACING  " + direction + "  •  " + Math.round(client.player.getYaw()) + "°";
        int width = client.textRenderer.getWidth(label) + 16;
        int x = (client.getWindow().getScaledWidth() - width) / 2;
        int y = client.getWindow().getScaledHeight() - 30;
        context.fill(x, y, x + width, y + 20, 0xB91A1B27);
        context.fill(x, y, x + 2, y + 20, 0xFF8B5CF6);
        context.drawText(client.textRenderer, Text.literal(label), x + 8, y + 6, 0xFFE5E7EB, false);
    }


    private static void renderHungerHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !MVisualsClient.config().hungerHud) return;
        var hunger = client.player.getHungerManager();
        int food = hunger.getFoodLevel();
        float saturation = hunger.getSaturationLevel();
        String label = String.format(java.util.Locale.ROOT, "FOOD  %d/20   SAT  %.1f", food, saturation);
        int width = client.textRenderer.getWidth(label) + 16;
        int x = (client.getWindow().getScaledWidth() - width) / 2 - 88;
        int y = 12;
        context.fill(x, y, x + width, y + 20, 0xB91A1B27);
        context.fill(x, y, x + 2, y + 20, food <= 6 ? 0xFFFF626E : 0xFF55D68B);
        context.drawText(client.textRenderer, Text.literal(label), x + 8, y + 6, 0xFFE5E7EB, false);
    }

    private static void renderClockHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || !MVisualsClient.config().clockHud) return;
        long dayTime = Math.floorMod(client.world.getTimeOfDay(), 24000L);
        int totalMinutes = (int) ((dayTime * 1440L / 24000L + 360L) % 1440L);
        String label = String.format(java.util.Locale.ROOT, "TIME  %02d:%02d  •  DAY %d",
                totalMinutes / 60, totalMinutes % 60, client.world.getTimeOfDay() / 24000L + 1L);
        int width = client.textRenderer.getWidth(label) + 16;
        int x = (client.getWindow().getScaledWidth() - width) / 2 + 88;
        int y = 12;
        context.fill(x, y, x + width, y + 20, 0xB91A1B27);
        context.fill(x, y, x + 2, y + 20, 0xFFF59E0B);
        context.drawText(client.textRenderer, Text.literal(label), x + 8, y + 6, 0xFFE5E7EB, false);
    }


    private static void tickDamageNumbers(MinecraftClient client) {
        MVisualsConfig config = MVisualsClient.config();
        if (client.world == null || !config.damageNumbers) {
            DAMAGE_HEALTH.clear();
            DAMAGE_POPUPS.clear();
            return;
        }
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || !player.isAlive()) continue;
            UUID id = player.getUuid();
            float health = player.getHealth();
            Float previous = DAMAGE_HEALTH.put(id, health);
            if (previous != null && health < previous - 0.05f) {
                float damage = previous - health;
                DAMAGE_POPUPS.put(id, new DamagePopup(
                        new Vec3d(player.getX(), player.getY() + player.getHeight() + 0.35, player.getZ()), damage));
            }
        }
        DAMAGE_POPUPS.values().removeIf(popup -> --popup.ticks <= 0);
        DAMAGE_HEALTH.keySet().removeIf(id -> client.world.getPlayers().stream()
                .noneMatch(player -> player.getUuid().equals(id)));
    }

    public static void renderDamageNumbers(MatrixStack matrices, VertexConsumerProvider consumers) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || !MVisualsClient.config().damageNumbers) return;
        Vec3d camera = cameraPosition(client.gameRenderer.getCamera());
        var dispatcher = client.getEntityRenderDispatcher();
        for (Map.Entry<UUID, DamagePopup> entry : DAMAGE_POPUPS.entrySet()) {
            DamagePopup popup = entry.getValue();
            if (popup.ticks <= 0) continue;
            PlayerEntity player = client.world.getPlayers().stream()
                    .filter(candidate -> candidate.getUuid().equals(entry.getKey())).findFirst().orElse(null);
            if (player == null || client.player.squaredDistanceTo(player) > 48.0 * 48.0) continue;
            float rise = (30 - popup.ticks) * 0.018f;
            Text label = Text.literal(String.format(java.util.Locale.ROOT, "-%.1f", popup.amount));
            float textWidth = -client.textRenderer.getWidth(label) / 2.0f;
            int alpha = Math.min(255, popup.ticks * 9);
            int color = (alpha << 24) | 0x00FF626E;
            matrices.push();
            matrices.translate(popup.position.x - camera.x, popup.position.y + rise - camera.y,
                    popup.position.z - camera.z);
            matrices.multiply(dispatcher.getRotation());
            matrices.scale(-0.025f, -0.025f, 0.025f);
            client.textRenderer.draw(label, textWidth, 0, color, true, matrices.peek().getPositionMatrix(),
                    consumers, TextRenderer.TextLayerType.SEE_THROUGH, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
            matrices.pop();
        }
    }


    private static Vec3d cameraPosition(net.minecraft.client.render.Camera camera) {
        try {
            return (Vec3d) camera.getClass().getMethod("getCameraPos").invoke(camera);
        } catch (ReflectiveOperationException ignored) {
            try { return (Vec3d) camera.getClass().getMethod("getPos").invoke(camera); }
            catch (ReflectiveOperationException exception) { return Vec3d.ZERO; }
        }
    }

    private static void renderTotemPopNotifications(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!MVisualsClient.config().totemPopNotifications || TOTEM_POPUPS.isEmpty()) return;
        int y = 52;
        int center = client.getWindow().getScaledWidth() / 2;
        var iterator = TOTEM_POPUPS.iterator();
        while (iterator.hasNext()) {
            TotemPopup popup = iterator.next();
            if (--popup.ticks <= 0) { iterator.remove(); continue; }
            String label = popup.name + " popped a Totem";
            int width = client.textRenderer.getWidth(label) + 22;
            int x = center - width / 2;
            context.fill(x, y, x + width, y + 22, 0xD91A1B27);
            context.fill(x, y, x + 3, y + 22, 0xFFF59E0B);
            context.drawItem(new net.minecraft.item.ItemStack(net.minecraft.item.Items.TOTEM_OF_UNDYING), x + 6, y + 3);
            context.drawText(client.textRenderer, Text.literal(label), x + 25, y + 7, 0xFFFFFFFF, true);
            y += 26;
        }
    }

    private static void renderNearbyPlayersHud(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || !MVisualsClient.config().nearbyPlayersHud) return;
        var nearby = client.world.getPlayers().stream()
                .filter(player -> player != client.player && player.isAlive())
                .sorted(java.util.Comparator.comparingDouble(player -> client.player.squaredDistanceTo(player)))
                .limit(5).toList();
        if (nearby.isEmpty()) return;
        int x = hudPositionX("nearby", client.getWindow().getScaledWidth() - 126);
        int y = hudPositionY("nearby", client.getWindow().getScaledHeight() - 48 - nearby.size() * 18);
        context.fill(x, y, x + 114, y + 22 + nearby.size() * 18, 0xC91A1B27);
        context.drawText(client.textRenderer, Text.literal("NEARBY PLAYERS"), x + 7, y + 6, 0xFFC4B5FD, true);
        int row = 0;
        for (PlayerEntity player : nearby) {
            String name = player.getGameProfile().getName();
            if (name.length() > 12) name = name.substring(0, 12);
            String line = name + "  " + String.format(java.util.Locale.ROOT, "%.0fm",
                    client.player.distanceTo(player));
            context.drawText(client.textRenderer, Text.literal(line), x + 7, y + 23 + row * 18, 0xFFE5E7EB, false);
            row++;
        }
    }


    private static void renderCustomCrosshair(net.minecraft.client.gui.DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        MVisualsConfig config = MVisualsClient.config();
        if (client.player == null || !config.customCrosshair) return;
        int centerX = client.getWindow().getScaledWidth() / 2;
        int centerY = client.getWindow().getScaledHeight() / 2;
        int size = Math.max(2, Math.min(20, config.crosshairSize));
        int gap = Math.max(0, Math.min(12, config.crosshairGap));
        int thickness = Math.max(1, Math.min(5, config.crosshairThickness));
        int color = 0xFFFFFFFF;
        try { color = 0xFF000000 | Integer.parseInt(config.crosshairColor.replace("#", ""), 16); }
        catch (RuntimeException ignored) { }
        if ("DOT".equals(config.crosshairStyle)) {
            int half = Math.max(1, thickness);
            if (config.crosshairOutline) context.fill(centerX-half-1, centerY-half-1, centerX+half+2, centerY+half+2, 0xE6000000);
            context.fill(centerX-half, centerY-half, centerX+half+1, centerY+half+1, color);
            return;
        }
        if ("CIRCLE".equals(config.crosshairStyle)) {
            int radius = Math.max(3, size / 2);
            int[][] points = {{0,-radius},{-radius,0},{radius,0},{0,radius}};
            for (int[] point : points) {
                int x = centerX + point[0], y = centerY + point[1];
                if (config.crosshairOutline) context.fill(x-2, y-2, x+3, y+3, 0xE6000000);
                context.fill(x-1, y-1, x+2, y+2, color);
            }
            return;
        }
        int[][] arms = {
                {centerX-gap-size, centerY-thickness/2, centerX-gap, centerY+(thickness+1)/2},
                {centerX+gap, centerY-thickness/2, centerX+gap+size, centerY+(thickness+1)/2},
                {centerX-thickness/2, centerY-gap-size, centerX+(thickness+1)/2, centerY-gap},
                {centerX-thickness/2, centerY+gap, centerX+(thickness+1)/2, centerY+gap+size}
        };
        for (int[] arm : arms) {
            if (config.crosshairOutline) context.fill(arm[0]-1, arm[1]-1, arm[2]+1, arm[3]+1, 0xE6000000);
            context.fill(arm[0], arm[1], arm[2], arm[3], color);
        }
    }
    public static void renderPlayerLabels(MatrixStack matrices, VertexConsumerProvider consumers) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || client.textRenderer == null) return;
        MVisualsConfig config = MVisualsClient.config();
        if (!config.nickGlowEnabled) return;
        Vec3d camera = client.gameRenderer.getCamera().getPos();
        EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || player.isRemoved() || !player.isAlive()) continue;
            if (client.player.squaredDistanceTo(player) > config.renderDistance * config.renderDistance) continue;
            var override = config.getOverride(player.getGameProfile().getName());
            String hex = config.colorFor(player.getGameProfile().getName());
            int rgb;
            try { rgb = Integer.parseInt(hex.substring(1), 16); } catch (RuntimeException ignored) { rgb = 0xFF3B30; }
            int color = 0xFF000000 | rgb;
            boolean drawGlow = override != null && override.enabled ? override.useGlow : config.defaultGlow;
            boolean drawOutline = override != null && override.enabled ? override.useOutline : config.defaultOutline;
            Text label = Text.literal(player.getGameProfile().getName());
            Text details = Text.literal(String.format(java.util.Locale.ROOT, "%.0f HP  •  %d ARM  •  %.1fm", player.getHealth(), player.getArmor(), client.player.distanceTo(player)));
            float width = -client.textRenderer.getWidth(label) / 2.0f;
            float detailsWidth = -client.textRenderer.getWidth(details) / 2.0f;
            matrices.push();
            matrices.translate(player.getX() - camera.x, player.getY() + player.getHeight() + 0.45 - camera.y, player.getZ() - camera.z);
            matrices.multiply(dispatcher.getRotation());
            matrices.scale(-0.025f, -0.025f, 0.025f);
            var matrix = matrices.peek().getPositionMatrix();
            if (drawGlow) {
                int glow = (color & 0x00FFFFFF) | 0x66000000;
                for (int ox=-2; ox<=2; ox+=2) for (int oy=-2; oy<=2; oy+=2)
                    client.textRenderer.draw(label, width+ox, oy, glow, false, matrix, consumers,
                            TextRenderer.TextLayerType.SEE_THROUGH, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
            }
            if (drawOutline) {
                for (int ox=-1; ox<=1; ox++) for (int oy=-1; oy<=1; oy++) if (ox!=0 || oy!=0)
                    client.textRenderer.draw(label, width+ox, oy, 0xFF101018, false, matrix, consumers,
                            TextRenderer.TextLayerType.SEE_THROUGH, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
            }
            client.textRenderer.draw(label, width, 0, color, false, matrix, consumers,
                    TextRenderer.TextLayerType.SEE_THROUGH, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
            if (config.improvedNametags) {
                client.textRenderer.draw(details, detailsWidth, 10, 0xFFE5E7EB, false, matrix, consumers,
                        TextRenderer.TextLayerType.SEE_THROUGH, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
            }
            matrices.pop();
        }
    }
}
