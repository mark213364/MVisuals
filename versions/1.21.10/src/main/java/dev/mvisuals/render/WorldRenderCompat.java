package dev.mvisuals.render;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
public final class WorldRenderCompat {
 private WorldRenderCompat() {}
 public static void register() {
  WorldRenderEvents.AFTER_ENTITIES.register(context -> {
   if (context.matrixStack() == null || context.consumers() == null) return;
   MVisualsRenderer.renderPlayerLabels(context.matrixStack(), context.consumers());
   MVisualsRenderer.renderDamageNumbers(context.matrixStack(), context.consumers());
  });
 }
}