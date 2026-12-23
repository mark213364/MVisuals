package dev.mvisuals.render;

import net.minecraft.client.gui.DrawContext;

/** Matrix operations for the 2D HUD matrix API (Minecraft 1.21.6+). */
public final class HudMatrices {
    private HudMatrices() {}
    public static void push(DrawContext context) { context.getMatrices().pushMatrix(); }
    public static void pop(DrawContext context) { context.getMatrices().popMatrix(); }
    public static void translate(DrawContext context, float x, float y) { context.getMatrices().translate(x, y); }
    public static void scale(DrawContext context, float x, float y) { context.getMatrices().scale(x, y); }
}
