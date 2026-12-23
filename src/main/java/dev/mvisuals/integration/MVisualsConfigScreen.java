package dev.mvisuals.integration;

import dev.mvisuals.MVisualsClient;
import dev.mvisuals.config.MVisualsConfig;
import dev.mvisuals.config.PlayerGlowOverride;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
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
    private int panelX, panelY, panelW = 330, panelH = 270, selected = 0, scroll = 0;
    private static final String[] CATEGORIES = {"Combat", "Render", "HUD", "Players", "Theme", "Advanced"};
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
                add("Custom Crosshair", () -> config.customCrosshair, v -> config.customCrosshair = v);
                add("Enhanced Nametags", () -> config.improvedNametags, v -> config.improvedNametags = v);
                add("HUD Position Editor", () -> config.hudPositionEditor, v -> config.hudPositionEditor = v);
                add("Crosshair Outline", () -> config.crosshairOutline, v -> config.crosshairOutline = v);
            }
        }
    }
    private void add(String n, java.util.function.BooleanSupplier g, java.util.function.Consumer<Boolean> s) { toggles.add(new Toggle(n,g,s)); }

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
        if (selected == 3) renderPlayerOverrides(ctx);
        ctx.drawText(textRenderer,"Open menu: " + MVisualsClient.menuKeyName(),panelX+12,panelY+panelH-17,0xFF777E91,false);
        super.render(ctx,mouseX,mouseY,delta);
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
            PlayerGlowOverride override = config.getOverride(player.getGameProfile().getName());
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
    @Override public boolean mouseClicked(double mx,double my,int button) {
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
        if(button==0) {
            buildToggles();
            for(int i=0;i<toggles.size();i++) {
                int y=panelY+52-scroll+i*thirty();
                if(mx>=panelX+100&&mx<=panelX+panelW-10&&my>=y-6&&my<=y+22) {
                    Toggle t=toggles.get(i); t.set().accept(!t.get().getAsBoolean()); config.save(); return true;
                }
            }
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical) {
        scroll=Math.max(0,Math.min(Math.max(0,toggles.size()*thirty()-panelH+90),scroll-(int)(vertical*thirty())));
        return true;
    }
    @Override public void close() { config.save(); if(client!=null) client.setScreen(parent); }
}
