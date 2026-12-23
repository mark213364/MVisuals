package dev.mvisuals.render;

import net.minecraft.client.gui.DrawContext;

/** Matrix operations for the legacy 3D HUD matrix API (Minecraft 1.21.1-1.21.5). */
public final class HudMatrices {
    private HudMatrices() {}
    public static void push(DrawContext context) { context.getMatrices().push(); }
    public static void pop(DrawContext context) { context.getMatrices().pop(); }
    public static void translate(DrawContext context, float x, float y) { context.getMatrices().translate(x, y, 0.0f); }
    public static void scale(DrawContext context, float x, float y) { context.getMatrices().scale(x, y, 1.0f); }
}
