package dev.mvisuals.integration;

import dev.mvisuals.MVisualsClient;
import dev.mvisuals.config.MVisualsConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

/** Pulse-inspired compact category ClickGUI, opened from Mod Menu. */
public final class MVisualsConfigScreen extends Screen {
    private final Screen parent;
    private final MVisualsConfig config;
    private final List<Toggle> toggles = new ArrayList<>();
    private int panelX, panelY, panelW = 330, panelH = 270, selected = 0, scroll = 0;
    private static final String[] CATEGORIES = {"Combat", "Render", "HUD", "Players", "Theme"};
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
            }
            case 3 -> {
                add("Default Outline", () -> config.defaultOutline, v -> config.defaultOutline = v);
                add("Default Glow", () -> config.defaultGlow, v -> config.defaultGlow = v);
            }
            case 4 -> {
                add("Default Nick Glow", () -> config.nickGlowEnabled, v -> config.nickGlowEnabled = v);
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
            int y=panelY+47+i* thirty();
            boolean active=selected==i;
            if(active) ctx.fill(panelX+7,y-4,panelX+85,y+17,0xFF393052);
            ctx.drawText(textRenderer,CATEGORIES[i],panelX+15,y,active?0xFFC4B5FD:0xFF9CA3AF,false);
        }
        buildToggles();
        int y0=panelY+52-scroll;
        for(int i=0;i<toggles.size();i++) {
            Toggle t=toggles.get(i); int y=y0+i* thirty();
            if(y<panelY+38 || y>panelY+panelH-34) continue;
            ctx.fill(panelX+105,y-6,panelX+panelW-12,y+22,0xFF222535);
            ctx.drawText(textRenderer,t.name(),panelX+116,y+2,0xFFE5E7EB,false);
            int bx=panelX+panelW-52;
            ctx.fill(bx,y-1,bx+35,y+15,t.get().getAsBoolean()?0xFF8B5CF6:0xFF454858);
            ctx.fill(t.get().getAsBoolean()?bx+19:bx+3,y+1,t.get().getAsBoolean()?bx+32:bx+16,y+13,0xFFFFFFFF);
        }
        ctx.drawText(textRenderer,"Right Shift • MVisuals",panelX+12,panelY+panelH-17,0xFF777E91,false);
        super.render(ctx,mouseX,mouseY,delta);
    }
    private int thirty(){ return 29; }
    @Override public boolean mouseClicked(double mx,double my,int button) {
        if(button==0) {
            for(int i=0;i<CATEGORIES.length;i++) {
                int y=panelY+47+i*thirty();
                if(mx>=panelX+5&&mx<=panelX+90&&my>=y-5&&my<=y+18){selected=i;scroll=0;return true;}
            }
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
