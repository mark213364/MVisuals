package dev.mvisuals.integration;

import dev.mvisuals.MVisualsClient;
import dev.mvisuals.config.MVisualsConfig;
import net.minecraft.client.gui.DrawContext;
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
        context.fill(p.x, p.y, p.x + w, p.y + h, 0xCC222535);
        context.fill(p.x, p.y, p.x + 3, p.y + h, 0xFF8B5CF6);
        context.drawText(textRenderer, label, p.x + 9, p.y + 7, 0xFFFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        String[] ids = {"coordinates", "performance", "keystrokes", "nearby"};
        int[][] bounds = {{12,12,150,22},{12,40,150,22},{12,68,150,58},{width-150,height-130,138,72}};
        for (int i = ids.length - 1; i >= 0; i--) {
            MVisualsConfig.HudPosition p = position(ids[i], bounds[i][0], bounds[i][1]);
            if (mouseX >= p.x && mouseX <= p.x + bounds[i][2] && mouseY >= p.y && mouseY <= p.y + bounds[i][3]) {
                dragging = ids[i];
                dragOffsetX = (int) mouseX - p.x;
                dragOffsetY = (int) mouseY - p.y;
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging == null || button != 0) return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        MVisualsConfig.HudPosition p = config.hudPositions.get(dragging);
        if (p != null) {
            p.x = Math.max(0, Math.min(width - 80, (int) mouseX - dragOffsetX));
            p.y = Math.max(0, Math.min(height - 24, (int) mouseY - dragOffsetY));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) dragging = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        config.save();
        if (client != null) client.setScreen(parent);
    }
}
