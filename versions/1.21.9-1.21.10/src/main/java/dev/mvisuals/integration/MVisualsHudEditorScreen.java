package dev.mvisuals.integration;

import dev.mvisuals.MVisualsClient;
import dev.mvisuals.config.MVisualsConfig;
import dev.mvisuals.render.HudMatrices;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Drag editor for the main informational HUD widgets. */
public final class MVisualsHudEditorScreen extends Screen {
    private final Screen parent;
    private final MVisualsConfig config;
    private String dragging;
    private int dragOffsetX, dragOffsetY;

    public MVisualsHudEditorScreen(Screen parent) {
        super(Text.literal("MVisuals HUD Editor"));
        this.parent = parent;
        this.config = MVisualsClient.config();
    }

    private MVisualsConfig.HudPosition position(String id, int x, int y) {
        return config.hudPositions.computeIfAbsent(id, key -> new MVisualsConfig.HudPosition(x, y));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "HUD POSITION EDITOR", width / 2, 18, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Drag widgets • ESC to save", width / 2, 32, 0xFFB8C0D4);
        drawWidget(context, "coordinates", "Coordinates HUD", 12, 12, 150, 22);
        drawWidget(context, "performance", "FPS / Ping HUD", 12, 40, 150, 22);
        drawWidget(context, "keystrokes", "Keystrokes HUD", 12, 68, 150, 58);
        drawWidget(context, "nearby", "Nearby Players HUD", width - 150, height - 130, 138, 72);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawWidget(DrawContext context, String id, String label, int defaultX, int defaultY, int w, int h) {
        MVisualsConfig.HudPosition p = position(id, defaultX, defaultY);
        float scale = (float) Math.max(0.5, Math.min(2.0, config.hudScales.getOrDefault(id, 1.0)));
        HudMatrices.push(context);
        HudMatrices.translate(context, p.x, p.y);
        HudMatrices.scale(context, scale, scale);
        context.fill(0, 0, w, h, 0xCC222535);
        context.fill(0, 0, 3, h, 0xFF8B5CF6);
        context.drawText(textRenderer, label, 9, 7, 0xFFFFFFFF, true);
        HudMatrices.pop(context);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mouseX = click.x(), mouseY = click.y(); int button = click.button();
        if (button != 0) return super.mouseClicked(click, doubleClick);
        String[] ids = {"coordinates", "performance", "keystrokes", "nearby"};
        int[][] bounds = {{12,12,150,22},{12,40,150,22},{12,68,150,58},{width-150,height-130,138,72}};
        for (int i = ids.length - 1; i >= 0; i--) {
            MVisualsConfig.HudPosition p = position(ids[i], bounds[i][0], bounds[i][1]);
            double scale = config.hudScales.getOrDefault(ids[i], 1.0);
            if (mouseX >= p.x && mouseX <= p.x + bounds[i][2] * scale && mouseY >= p.y && mouseY <= p.y + bounds[i][3] * scale) {
                dragging = ids[i];
                dragOffsetX = (int) ((mouseX - p.x) / scale);
                dragOffsetY = (int) ((mouseY - p.y) / scale);
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mouseX = click.x(), mouseY = click.y(); int button = click.button();
        if (dragging == null || button != 0) return super.mouseDragged(click, deltaX, deltaY);
        MVisualsConfig.HudPosition p = config.hudPositions.get(dragging);
        if (p != null) {
            double scale = config.hudScales.getOrDefault(dragging, 1.0);
            p.x = Math.max(0, Math.min(width - 80, (int) mouseX - (int) (dragOffsetX * scale)));
            p.y = Math.max(0, Math.min(height - 24, (int) mouseY - (int) (dragOffsetY * scale)));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        int button = click.button();
        if (button == 0) dragging = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        String[] ids = {"coordinates", "performance", "keystrokes", "nearby"};
        int[][] bounds = {{12,12,150,22},{12,40,150,22},{12,68,150,58},{width-150,height-130,138,72}};
        for (int i = ids.length - 1; i >= 0; i--) {
            MVisualsConfig.HudPosition p = position(ids[i], bounds[i][0], bounds[i][1]);
            double scale = config.hudScales.getOrDefault(ids[i], 1.0);
            if (mouseX >= p.x && mouseX <= p.x + bounds[i][2] * scale && mouseY >= p.y && mouseY <= p.y + bounds[i][3] * scale) {
                config.hudScales.put(ids[i], Math.max(0.5, Math.min(2.0, scale + (verticalAmount > 0 ? 0.05 : -0.05))));
                return true;
            }
        }
        return true;
    }

    @Override
    public void close() {
        config.save();
        if (client != null) client.setScreen(parent);
    }
}
