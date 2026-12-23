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
    public String crosshairStyle = "CROSS";
    public boolean improvedNametags = true;
    public boolean hudAnimations = true;
    public String hitParticleStyle = "DAMAGE_INDICATOR";
    public double hudAnimationSpeed = 0.18;
    public double hudScale = 1.0;
    public boolean hudPositionEditor = false;
    public Map<String, HudPosition> hudPositions = new LinkedHashMap<>();
    public Map<String, Double> hudScales = new LinkedHashMap<>();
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
                if (c.hudScales == null) c.hudScales = new LinkedHashMap<>();
                if (c.visualProfiles == null) c.visualProfiles = new LinkedHashMap<>();
                if (c.activeProfile == null) c.activeProfile = "Default";
                c.hudScale = Math.max(0.5, Math.min(1.5, c.hudScale));
                c.crosshairSize = Math.max(2, Math.min(20, c.crosshairSize));
                c.crosshairGap = Math.max(0, Math.min(12, c.crosshairGap));
                c.crosshairThickness = Math.max(1, Math.min(5, c.crosshairThickness));
                if (c.crosshairStyle == null || !java.util.List.of("CROSS", "DOT", "CIRCLE").contains(c.crosshairStyle)) c.crosshairStyle = "CROSS";
                if (c.hitParticleStyle == null) c.hitParticleStyle = "DAMAGE_INDICATOR";
                c.hudAnimationSpeed = Math.max(0.05, Math.min(0.5, c.hudAnimationSpeed));
                return c; }
        } catch (Exception e) { System.err.println("[MVisuals] Config load failed: " + e.getMessage()); }
        MVisualsConfig c = new MVisualsConfig(); c.save(); return c;
    }
    public void save() {
        try { Files.createDirectories(FILE.getParent()); Files.writeString(FILE, GSON.toJson(this), StandardCharsets.UTF_8); }
        catch (IOException e) { System.err.println("[MVisuals] Config save failed: " + e.getMessage()); }
    }

    public void saveVisualProfile(String name) {
        if (name == null || name.isBlank()) return;
        Map<String, Boolean> values = new LinkedHashMap<>();
        values.put("nickGlowEnabled", nickGlowEnabled);
        values.put("hitParticles", hitParticles);
        values.put("targetHud", targetHud);
        values.put("targetEsp", targetEsp);
        values.put("playerTrails", playerTrails);
        values.put("fullbright", fullbright);
        values.put("damageNumbers", damageNumbers);
        values.put("customCrosshair", customCrosshair);
        values.put("improvedNametags", improvedNametags);
        values.put("totemPopNotifications", totemPopNotifications);
        values.put("armorHud", armorHud);
        values.put("potionHud", potionHud);
        values.put("coordinatesHud", coordinatesHud);
        values.put("performanceHud", performanceHud);
        values.put("keystrokesHud", keystrokesHud);
        values.put("nearbyPlayersHud", nearbyPlayersHud);
        visualProfiles.put(name, values);
        activeProfile = name;
        save();
    }

    public boolean loadVisualProfile(String name) {
        Map<String, Boolean> values = visualProfiles.get(name);
        if (values == null) return false;
        nickGlowEnabled = values.getOrDefault("nickGlowEnabled", nickGlowEnabled);
        hitParticles = values.getOrDefault("hitParticles", hitParticles);
        targetHud = values.getOrDefault("targetHud", targetHud);
        targetEsp = values.getOrDefault("targetEsp", targetEsp);
        playerTrails = values.getOrDefault("playerTrails", playerTrails);
        fullbright = values.getOrDefault("fullbright", fullbright);
        damageNumbers = values.getOrDefault("damageNumbers", damageNumbers);
        customCrosshair = values.getOrDefault("customCrosshair", customCrosshair);
        improvedNametags = values.getOrDefault("improvedNametags", improvedNametags);
        totemPopNotifications = values.getOrDefault("totemPopNotifications", totemPopNotifications);
        armorHud = values.getOrDefault("armorHud", armorHud);
        potionHud = values.getOrDefault("potionHud", potionHud);
        coordinatesHud = values.getOrDefault("coordinatesHud", coordinatesHud);
        performanceHud = values.getOrDefault("performanceHud", performanceHud);
        keystrokesHud = values.getOrDefault("keystrokesHud", keystrokesHud);
        nearbyPlayersHud = values.getOrDefault("nearbyPlayersHud", nearbyPlayersHud);
        activeProfile = name;
        save();
        return true;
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
