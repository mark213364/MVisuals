package dev.mvisuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class MVisualsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mvisuals.json");
    public boolean nickGlowEnabled = true;
    public String defaultPlayerColor = "#FF3B30";
    public boolean defaultOutline = true;
    public boolean defaultGlow = true;
    public boolean hitParticles = true;
    public boolean hitColor = true;
    public boolean targetHud = true;
    public boolean targetEsp = false;
    public boolean playerTrails = false;
    public boolean chinaHat = false;
    public boolean fullbright = false;
    public boolean hideWeather = false;
    public boolean damageVignette = true;
    public boolean armorHud = true;
    public boolean potionHud = true;
    public boolean coordinatesHud = true;
    public boolean performanceHud = true;
    public boolean keystrokesHud = true;
    public boolean totemHud = true;
    public boolean durabilityHud = true;
    public boolean compassHud = true;
    public boolean hungerHud = true;
    public boolean clockHud = true;
    public boolean damageNumbers = true;
    public boolean nearbyPlayersHud = false;
    public boolean compactHud = false;
    public boolean totemPopNotifications = true;
    public boolean customCrosshair = false;
    public int crosshairSize = 7;
    public int crosshairGap = 3;
    public int crosshairThickness = 2;
    public String crosshairColor = "#FFFFFF";
    public boolean crosshairOutline = true;
    public boolean improvedNametags = true;
    public double hudScale = 1.0;
    public boolean hudPositionEditor = false;
    public Map<String, HudPosition> hudPositions = new LinkedHashMap<>();
    public Map<String, Map<String, Boolean>> visualProfiles = new LinkedHashMap<>();
    public String activeProfile = "Default";

    public static final class HudPosition {
        public int x;
        public int y;
        public HudPosition() {}
        public HudPosition(int x, int y) { this.x = x; this.y = y; }
    }
    public String accentColor = "#8B5CF6";
    public double renderDistance = 64.0;
    public Map<String, PlayerGlowOverride> playerOverrides = new LinkedHashMap<>();

    public static MVisualsConfig load() {
        if (Files.exists(FILE)) try {
            MVisualsConfig c = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), MVisualsConfig.class);
            if (c != null) { if (c.playerOverrides == null) c.playerOverrides = new LinkedHashMap<>();
                if (c.hudPositions == null) c.hudPositions = new LinkedHashMap<>();
                if (c.visualProfiles == null) c.visualProfiles = new LinkedHashMap<>();
                if (c.activeProfile == null) c.activeProfile = "Default";
                c.hudScale = Math.max(0.5, Math.min(1.5, c.hudScale));
                c.crosshairSize = Math.max(2, Math.min(20, c.crosshairSize));
                c.crosshairGap = Math.max(0, Math.min(12, c.crosshairGap));
                c.crosshairThickness = Math.max(1, Math.min(5, c.crosshairThickness));
                return c; }
        } catch (Exception e) { System.err.println("[MVisuals] Config load failed: " + e.getMessage()); }
        MVisualsConfig c = new MVisualsConfig(); c.save(); return c;
    }
    public void save() {
        try { Files.createDirectories(FILE.getParent()); Files.writeString(FILE, GSON.toJson(this), StandardCharsets.UTF_8); }
        catch (IOException e) { System.err.println("[MVisuals] Config save failed: " + e.getMessage()); }
    }
    public PlayerGlowOverride getOverride(String name) { return name == null ? null : playerOverrides.get(key(name)); }
    public void setOverride(String name, PlayerGlowOverride value) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Player name cannot be blank");
        playerOverrides.put(key(name), value); save();
    }
    public void removeOverride(String name) { if (name != null) { playerOverrides.remove(key(name)); save(); } }
    public String colorFor(String name) {
        PlayerGlowOverride o = getOverride(name);
        return o != null && o.enabled ? PlayerGlowOverride.normalizeColor(o.color) : PlayerGlowOverride.normalizeColor(defaultPlayerColor);
    }
    private static String key(String name) { return name.trim().toLowerCase(Locale.ROOT); }
}
