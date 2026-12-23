package dev.mvisuals.config;

/**
 * A local Nick Glow override for one player name.
 * Color is stored as a six-digit RGB hex string, e.g. "#35D07F".
 */
public final class PlayerGlowOverride {
    public boolean enabled = true;
    public String color = "#35D07F";
    public boolean useOutline = true;
    public boolean useGlow = true;

    public PlayerGlowOverride() {
    }

    public PlayerGlowOverride(String color) {
        this.color = normalizeColor(color);
    }

    public static String normalizeColor(String value) {
        if (value == null) {
            return "#FF3B30";
        }
        String normalized = value.trim().toUpperCase();
        if (!normalized.startsWith("#")) {
            normalized = "#" + normalized;
        }
        if (!normalized.matches("#[0-9A-F]{6}")) {
            throw new IllegalArgumentException("Color must be RGB hex, e.g. #35D07F");
        }
        return normalized;
    }

    public int rgb() {
        return Integer.parseInt(normalizeColor(color).substring(1), 16);
    }
}
