package dev.mvisuals.render;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
public final class WorldRenderCompat {
 private WorldRenderCompat() {}
 public static void register() {
  WorldRenderEvents.AFTER_ENTITIES.register(context -> {
   if (context.matrices() == null || context.consumers() == null) return;
   MVisualsRenderer.renderPlayerLabels(context.matrices(), context.consumers());
   MVisualsRenderer.renderDamageNumbers(context.matrices(), context.consumers());
  });
 }
}