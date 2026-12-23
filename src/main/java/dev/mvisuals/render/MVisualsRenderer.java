package dev.mvisuals.render;

import dev.mvisuals.MVisualsClient;
import dev.mvisuals.config.MVisualsConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

/** Client-side name glow renderer. Other modules are enabled as their render hooks are implemented. */
public final class MVisualsRenderer {
    private MVisualsRenderer() {}
    public static void initialize() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> renderPlayerLabels(context.matrixStack(), context.consumers()));
    }

    private static void renderPlayerLabels(MatrixStack matrices, VertexConsumerProvider consumers) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || client.textRenderer == null) return;
        MVisualsConfig config = MVisualsClient.config();
        if (!config.nickGlowEnabled) return;
        Vec3d camera = client.gameRenderer.getCamera().getPos();
        EntityRenderDispatcher dispatcher = client.getEntityRenderDispatcher();
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || player.isRemoved() || !player.isAlive()) continue;
            double distance = client.player.squaredDistanceTo(player);
            if (distance > config.renderDistance * config.renderDistance) continue;
            String hex = config.colorFor(player.getGameProfile().getName());
            int rgb;
            try { rgb = Integer.parseInt(hex.substring(1), 16); } catch (RuntimeException ignored) { rgb = 0xFF3B30; }
            int color = 0xFF000000 | rgb;
            Text label = player.getGameProfile().getName().equals(client.player.getGameProfile().getName())
                    ? player.getDisplayName() : Text.literal(player.getGameProfile().getName());
            float width = -client.textRenderer.getWidth(label) / 2.0f;
            matrices.push();
            matrices.translate(player.getX() - camera.x, player.getY() + player.getHeight() + 0.45 - camera.y, player.getZ() - camera.z);
            matrices.multiply(dispatcher.getRotation());
            matrices.scale(-0.025f, -0.025f, 0.025f);
            var matrix = matrices.peek().getPositionMatrix();
            if (config.defaultGlow) {
                int glow = (color & 0x00FFFFFF) | 0x66000000;
                for (int ox=-2; ox<=2; ox+=2) for (int oy=-2; oy<=2; oy+=2)
                    client.textRenderer.draw(label, width+ox, oy, glow, false, matrix, consumers,
                            net.minecraft.client.font.TextRenderer.TextLayerType.SEE_THROUGH, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
            }
            if (config.defaultOutline) {
                for (int ox=-1; ox<=1; ox++) for (int oy=-1; oy<=1; oy++) if (ox!=0 || oy!=0)
                    client.textRenderer.draw(label, width+ox, oy, 0xFF101018, false, matrix, consumers,
                            net.minecraft.client.font.TextRenderer.TextLayerType.SEE_THROUGH, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
            }
            client.textRenderer.draw(label, width, 0, color, false, matrix, consumers,
                    net.minecraft.client.font.TextRenderer.TextLayerType.SEE_THROUGH, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
            matrices.pop();
        }
    }
}
