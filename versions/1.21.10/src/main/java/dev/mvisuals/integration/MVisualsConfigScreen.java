package dev.mvisuals.integration;

import dev.mvisuals.MVisualsClient;
import dev.mvisuals.config.MVisualsConfig;
import dev.mvisuals.config.PlayerGlowOverride;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/** Pulse-inspired compact category ClickGUI, opened from Mod Menu. */
public final class MVisualsConfigScreen extends Screen {
    private static final String[] PALETTE = {"#FF3B30", "#35D07F", "#38BDF8", "#F59E0B", "#D946EF", "#FFFFFF"};
    private final Screen parent;
    private final MVisualsConfig config;
    private final List<Toggle> toggles = new ArrayList<>();
    private int panelX, panelY, panelW = 330, panelH = 310, selected = 0, scroll = 0;
    private TextFieldWidget searchField;
    private static final String[] CATEGORIES = {"Combat", "Render", "HUD", "Players", "Theme", "Advanced", "Crosshair"};
    private record Toggle(String name, java.util.function.BooleanSupplier get, java.util.function.Consumer<Boolean> set) {}
    private MVisualsConfigScreen(Screen parent) { super(Text.literal("MVisuals")); this.parent = parent; this.config = MVisualsClient.config(); }
    public static Screen create(Screen parent) { return new MVisualsConfigScreen(parent); }

    private void buildToggles() {
        toggles.clear();
        switch (selected) {
            case 0 -> {
                add("Hit Particles", () -> config.hitParticles, v -> config.hitParticles = v);
                add("Hit Color", () -> config.hitColor, v -> config.hitColor = v);
                add("Target HUD", () -> config.targetHud, v -> config.targetHud = v);
                add("Target ESP", () -> config.targetEsp, v -> config.targetEsp = v);
                add("Damage Numbers", () -> config.damageNumbers, v -> config.damageNumbers = v);
            }
            case 1 -> {
                add("Nick Glow", () -> config.nickGlowEnabled, v -> config.nickGlowEnabled = v);
                add("Player Trails", () -> config.playerTrails, v -> config.playerTrails = v);
                add("China Hat", () -> config.chinaHat, v -> config.chinaHat = v);
                add("Fullbright", () -> config.fullbright, v -> config.fullbright = v);
                add("Hide Weather", () -> config.hideWeather, v -> config.hideWeather = v);
                add("Damage Vignette", () -> config.damageVignette, v -> config.damageVignette = v);
            }
            case 2 -> {
                add("Armor HUD", () -> config.armorHud, v -> config.armorHud = v);
                add("Potion HUD", () -> config.potionHud, v -> config.potionHud = v);
                add("Coordinates HUD", () -> config.coordinatesHud, v -> config.coordinatesHud = v);
                add("FPS / Ping HUD", () -> config.performanceHud, v -> config.performanceHud = v);
                add("Keystrokes HUD", () -> config.keystrokesHud, v -> config.keystrokesHud = v);
                add("Totem Counter", () -> config.totemHud, v -> config.totemHud = v);
                add("Durability HUD", () -> config.durabilityHud, v -> config.durabilityHud = v);
                add("Compass HUD", () -> config.compassHud, v -> config.compassHud = v);
                add("Hunger HUD", () -> config.hungerHud, v -> config.hungerHud = v);
                add("Clock HUD", () -> config.clockHud, v -> config.clockHud = v);
                add("Nearby Players HUD", () -> config.nearbyPlayersHud, v -> config.nearbyPlayersHud = v);
            }
            case 3 -> {
                add("Default Outline", () -> config.defaultOutline, v -> config.defaultOutline = v);
                add("Default Glow", () -> config.defaultGlow, v -> config.defaultGlow = v);
            }
            case 4 -> {
                add("Default Nick Glow", () -> config.nickGlowEnabled, v -> config.nickGlowEnabled = v);
                add("Compact HUD Scale", () -> config.compactHud, v -> config.compactHud = v);
            }
            case 5 -> {
                add("Totem Pop Notifications", () -> config.totemPopNotifications, v -> config.totemPopNotifications = v);
                add("Enhanced Nametags", () -> config.improvedNametags, v -> config.improvedNametags = v);
            }
            case 6 -> {
                add("Custom Crosshair", () -> config.customCrosshair, v -> config.customCrosshair = v);
                add("Crosshair Outline", () -> config.crosshairOutline, v -> config.crosshairOutline = v);
            }
        }
    }
    private void add(String n, java.util.function.BooleanSupplier g, java.util.function.Consumer<Boolean> s) { toggles.add(new Toggle(n,g,s)); }

    @Override protected void init() {
        panelX = (width - panelW) / 2; panelY = (height - panelH) / 2;
        searchField = new TextFieldWidget(textRenderer, panelX + 104, panelY + 10, 112, 16, Text.literal("Search settings"));
        searchField.setMaxLength(40);
        searchField.setPlaceholder(Text.literal("Search..."));
        addDrawableChild(searchField);
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        this.renderBackground(ctx, mouseX, mouseY, delta);
        panelX = (width-panelW)/2; panelY = (height-panelH)/2;
        ctx.fill(panelX, panelY, panelX+panelW, panelY+panelH, 0xF0181924);
        ctx.fill(panelX, panelY, panelX+panelW, panelY+34, 0xFF202235);
        ctx.fill(panelX, panelY+34, panelX+92, panelY+panelH-26, 0xFF171923);
        ctx.drawText(textRenderer, "MVisuals", panelX+13, panelY+12, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "VISUAL CLIENT  •  1.21.1", panelX+panelW-132, panelY+13, 0xFF9CA3AF, false);
        for (int i=0;i<CATEGORIES.length;i++) {
            int y=panelY+47+i*thirty();
            boolean active=selected==i;
            if(active) ctx.fill(panelX+7,y-4,panelX+85,y+17,0xFF393052);
            ctx.drawText(textRenderer,CATEGORIES[i],panelX+15,y,active?0xFFC4B5FD:0xFF9CA3AF,false);
        }
        buildToggles();
        String query = searchField == null ? "" : searchField.getText().trim().toLowerCase(java.util.Locale.ROOT);
        if (!query.isEmpty()) toggles.removeIf(t -> !t.name().toLowerCase(java.util.Locale.ROOT).contains(query));
        int y0=panelY+52-scroll;
        for(int i=0;i<toggles.size();i++) {
            Toggle t=toggles.get(i); int y=y0+i*thirty();
            if(y<panelY+38 || y>panelY+panelH-34) continue;
            ctx.fill(panelX+105,y-6,panelX+panelW-12,y+22,0xFF222535);
            ctx.drawText(textRenderer,t.name(),panelX+116,y+2,0xFFE5E7EB,false);
            int bx=panelX+panelW-52;
            boolean enabled=t.get().getAsBoolean();
            ctx.fill(bx,y-1,bx+35,y+15,enabled?0xFF8B5CF6:0xFF454858);
            ctx.fill(enabled?bx+19:bx+3,y+1,enabled?bx+32:bx+16,y+13,0xFFFFFFFF);
        }
        if (selected == 0) {
            int py = panelY + 224;
            ctx.drawText(textRenderer, "Particle style: " + config.hitParticleStyle, panelX + 112, py + 6, 0xFFE5E7EB, false);
            ctx.fill(panelX + 235, py, panelX + 287, py + 22, 0xFF393052);
            ctx.drawCenteredTextWithShadow(textRenderer, "Cycle", panelX + 261, py + 7, 0xFFFFFFFF);
        }
        if (selected == 3) renderPlayerOverrides(ctx);
        if (selected == 6) renderCrosshairControls(ctx);
        if (selected == 5) {
            int scaleY = panelY + 205;
            ctx.drawText(textRenderer, "HUD Scale  " + String.format(java.util.Locale.ROOT, "%.2fx", config.hudScale), panelX + 108, scaleY + 5, 0xFFE5E7EB, false);
            ctx.fill(panelX + 245, scaleY, panelX + 266, scaleY + 20, 0xFF393052);
            ctx.fill(panelX + 270, scaleY, panelX + 291, scaleY + 20, 0xFF393052);
            ctx.drawCenteredTextWithShadow(textRenderer, "-", panelX + 255, scaleY + 6, 0xFFFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, "+", panelX + 280, scaleY + 6, 0xFFFFFFFF);
            int editorY = panelY + 230;
            ctx.fill(panelX + 105, editorY, panelX + panelW - 12, editorY + 20, 0xFF393052);
            ctx.drawCenteredTextWithShadow(textRenderer, "Open HUD Position Editor", panelX + 211, editorY + 6, 0xFFFFFFFF);
            int profileY = panelY + 255;
            ctx.fill(panelX + 105, profileY, panelX + 196, profileY + 20, 0xFF393052);
            ctx.fill(panelX + 202, profileY, panelX + panelW - 12, profileY + 20, 0xFF393052);
            ctx.drawCenteredTextWithShadow(textRenderer, "Save Profile", panelX + 150, profileY + 6, 0xFFFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, "Load: " + config.activeProfile, panelX + 264, profileY + 6, 0xFFFFFFFF);
        }
        ctx.drawText(textRenderer,"Open menu: " + MVisualsClient.menuKeyName(),panelX+12,panelY+panelH-17,0xFF777E91,false);
        super.render(ctx,mouseX,mouseY,delta);
    }

    private void renderCrosshairControls(DrawContext ctx) {
        String[] labels = {"Size", "Gap", "Thickness"};
        int[] values = {config.crosshairSize, config.crosshairGap, config.crosshairThickness};
        int[] ys = {panelY + 125, panelY + 158, panelY + 191};
        for (int i = 0; i < labels.length; i++) {
            ctx.drawText(textRenderer, labels[i] + "  " + values[i], panelX + 112, ys[i] + 6, 0xFFE5E7EB, false);
            ctx.fill(panelX + 235, ys[i], panelX + 258, ys[i] + 22, 0xFF393052);
            ctx.fill(panelX + 264, ys[i], panelX + 287, ys[i] + 22, 0xFF393052);
            ctx.drawCenteredTextWithShadow(textRenderer, "-", panelX + 246, ys[i] + 7, 0xFFFFFFFF);
            ctx.drawCenteredTextWithShadow(textRenderer, "+", panelX + 275, ys[i] + 7, 0xFFFFFFFF);
        }
        int colorY = panelY + 224;
        ctx.drawText(textRenderer, "Color", panelX + 112, colorY + 6, 0xFFE5E7EB, false);
        int color = 0xFFFFFFFF;
        try { color = 0xFF000000 | Integer.parseInt(config.crosshairColor.replace("#", ""), 16); } catch (RuntimeException ignored) { }
        ctx.fill(panelX + 235, colorY, panelX + 287, colorY + 22, color);
        ctx.drawText(textRenderer, config.crosshairColor, panelX + 112, colorY + 34, 0xFF9CA3AF, false);
        ctx.fill(panelX + 105, panelY + 264, panelX + panelW - 12, panelY + 286, 0xFF393052);
        ctx.drawCenteredTextWithShadow(textRenderer, "Style: " + config.crosshairStyle + "  (click to cycle)", panelX + 211, panelY + 271, 0xFFFFFFFF);
    }

    private void renderPlayerOverrides(DrawContext ctx) {
        if (client == null || client.world == null) {
            ctx.drawText(textRenderer, "Join a world to edit players", panelX+108, panelY+125, 0xFF9CA3AF, false);
            return;
        }
        ctx.drawText(textRenderer, "ONLINE PLAYERS", panelX+108, panelY+116, 0xFF9CA3AF, false);
        int row = 0;
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player == client.player) continue;
            if (row >= 4) break;
            int y = panelY + 135 + row * 27;
            PlayerGlowOverride override = config.getOverride(player.getName().getString());
            boolean enabled = override != null && override.enabled;
            String color = override == null ? config.defaultPlayerColor : override.color;
            ctx.fill(panelX+105, y-5, panelX+panelW-12, y+19, 0xFF222535);
            String name = player.getGameProfile().getName();
            if (name.length() > 13) name = name.substring(0, 13);
            ctx.drawText(textRenderer, name, panelX+113, y+2, enabled ? 0xFFFFFFFF : 0xFF85899A, false);
            int rgb = 0xFF35D07F;
            try { rgb = 0xFF000000 | Integer.parseInt(PlayerGlowOverride.normalizeColor(color).substring(1), 16); }
            catch (RuntimeException ignored) { }
            ctx.fill(panelX+panelW-47, y, panelX+panelW-27, y+13, rgb);
            ctx.drawText(textRenderer, enabled ? "ON" : "OFF", panelX+panelW-24, y+2, enabled ? 0xFF55D68B : 0xFF85899A, false);
            row++;
        }
        if (row == 0) ctx.drawText(textRenderer, "No other players nearby", panelX+108, panelY+139, 0xFF9CA3AF, false);
        ctx.drawText(textRenderer, "Left click: toggle  •  Right click: color", panelX+108, panelY+panelH-42, 0xFF777E91, false);
    }

    private int thirty(){ return 29; }
    @Override public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x(), my = click.y(); int button = click.button();
        if(button==0) {
            for(int i=0;i<CATEGORIES.length;i++) {
                int y=panelY+47+i*thirty();
                if(mx>=panelX+5&&mx<=panelX+90&&my>=y-5&&my<=y+18){selected=i;scroll=0;return true;}
            }
        }
        if (selected == 3 && client != null && client.world != null && (button == 0 || button == 1)
                && mx >= panelX+105 && mx <= panelX+panelW-12) {
            int row = 0;
            for (PlayerEntity player : client.world.getPlayers()) {
                if (player == client.player) continue;
                if (row >= 4) break;
                int y = panelY + 135 + row * 27;
                if (my >= y-5 && my <= y+19) {
                    String name = player.getGameProfile().getName();
                    PlayerGlowOverride override = config.getOverride(name);
                    if (override == null) override = new PlayerGlowOverride(config.defaultPlayerColor);
                    if (button == 0) override.enabled = !override.enabled;
                    else {
                        String current = PlayerGlowOverride.normalizeColor(override.color);
                        int index = 0;
                        for (int i=0;i<PALETTE.length;i++) if (PALETTE[i].equals(current)) { index=i; break; }
                        override.color = PALETTE[(index+1)%PALETTE.length];
                        override.enabled = true;
                    }
                    config.setOverride(name, override);
                    return true;
                }
                row++;
            }
        }
        if (selected == 0 && button == 0 && my >= panelY + 224 && my <= panelY + 246 && mx >= panelX + 235 && mx <= panelX + 287) {
            String[] styles = {"DAMAGE_INDICATOR", "CRIT", "END_ROD", "SOUL_FIRE", "HEART"};
            int index = 0; for (int i = 0; i < styles.length; i++) if (styles[i].equals(config.hitParticleStyle)) index = i;
            config.hitParticleStyle = styles[(index + 1) % styles.length]; config.save(); return true;
        }
        if (selected == 6 && button == 0) {
            int[] ys = {panelY + 125, panelY + 158, panelY + 191};
            for (int i = 0; i < ys.length; i++) {
                if (my < ys[i] || my > ys[i] + 22 || mx < panelX + 235 || mx > panelX + 287) continue;
                int delta = mx < panelX + 260 ? -1 : 1;
                if (i == 0) config.crosshairSize = Math.max(2, Math.min(20, config.crosshairSize + delta));
                if (i == 1) config.crosshairGap = Math.max(0, Math.min(12, config.crosshairGap + delta));
                if (i == 2) config.crosshairThickness = Math.max(1, Math.min(5, config.crosshairThickness + delta));
                config.save();
                return true;
            }
            if (my >= panelY + 224 && my <= panelY + 246 && mx >= panelX + 235 && mx <= panelX + 287) {
                String[] colors = {"#FFFFFF", "#FF3B30", "#35D07F", "#38BDF8", "#F59E0B", "#D946EF"};
                int index = 0;
                for (int i = 0; i < colors.length; i++) if (colors[i].equalsIgnoreCase(config.crosshairColor)) index = i;
                config.crosshairColor = colors[(index + 1) % colors.length];
                config.save();
                return true;
            }
            if (my >= panelY + 264 && my <= panelY + 286 && mx >= panelX + 105 && mx <= panelX + panelW - 12) {
                String[] styles = {"CROSS", "DOT", "CIRCLE"};
                int index = 0;
                for (int i = 0; i < styles.length; i++) if (styles[i].equals(config.crosshairStyle)) index = i;
                config.crosshairStyle = styles[(index + 1) % styles.length];
                config.save();
                return true;
            }
        }
        if (selected == 5 && (button == 0 || button == 1)) {
            int scaleY = panelY + 205;
            if (my >= scaleY && my <= scaleY + 20 && mx >= panelX + 245 && mx <= panelX + 291) {
                config.hudScale = Math.max(0.5, Math.min(1.5, config.hudScale + (mx < panelX + 268 ? -0.05 : 0.05)));
                config.save();
                return true;
            }
            int editorY = panelY + 230;
            if (button == 0 && my >= editorY && my <= editorY + 20 && mx >= panelX + 105 && mx <= panelX + panelW - 12) {
                client.setScreen(new MVisualsHudEditorScreen(this));
                return true;
            }
            int profileY = panelY + 255;
            if (my >= profileY && my <= profileY + 20) {
                if (mx >= panelX + 105 && mx <= panelX + 196 && button == 0) {
                    config.saveVisualProfile(config.activeProfile);
                    return true;
                }
                if (mx >= panelX + 202 && mx <= panelX + panelW - 12) {
                    String[] profiles = {"Default", "PvP", "Minimal", "Stream"};
                    int index = 0;
                    for (int i = 0; i < profiles.length; i++) if (profiles[i].equals(config.activeProfile)) index = i;
                    if (button == 1) {
                        config.activeProfile = profiles[(index + 1) % profiles.length];
                        config.save();
                    } else {
                        config.loadVisualProfile(config.activeProfile);
                    }
                    return true;
                }
            }
        }
        if(button==0) {
            buildToggles();
            String query = searchField == null ? "" : searchField.getText().trim().toLowerCase(java.util.Locale.ROOT);
            if (!query.isEmpty()) toggles.removeIf(t -> !t.name().toLowerCase(java.util.Locale.ROOT).contains(query));
            for(int i=0;i<toggles.size();i++) {
                int y=panelY+52-scroll+i*thirty();
                if(mx>=panelX+100&&mx<=panelX+panelW-10&&my>=y-6&&my<=y+22) {
                    Toggle t=toggles.get(i); t.set().accept(!t.get().getAsBoolean()); config.save(); return true;
                }
            }
        }
        return super.mouseClicked(click, doubleClick);
    }
    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical) {
        scroll=Math.max(0,Math.min(Math.max(0,toggles.size()*thirty()-panelH+90),scroll-(int)(vertical*thirty())));
        return true;
    }
    @Override public void close() { config.save(); if(client!=null) client.setScreen(parent); }
}
