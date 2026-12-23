package dev.mvisuals.v26;

import dev.mvisuals.config.MVisualsConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Compact in-game settings page for the 26.x port. */
public final class MVisualsSettingsScreen extends Screen {
    private final Screen parent;
    private final MVisualsConfig config;
    private final List<Button> toggleButtons = new ArrayList<>();

    public MVisualsSettingsScreen(Screen parent) {
        super(Component.literal("MVisuals"));
        this.parent = parent;
        this.config = MVisualsClient.config();
    }

    @Override
    protected void init() {
        toggleButtons.clear();
        int columnWidth = Math.min(250, (this.width - 80) / 2);
        int left = (this.width - columnWidth * 2 - 12) / 2;
        int right = left + columnWidth + 12;
        int row = 0;

        row = addToggle("Nick Glow", () -> config.nickGlowEnabled, v -> config.nickGlowEnabled = v, left, row, columnWidth);
        row = addToggle("Hit Particles", () -> config.hitParticles, v -> config.hitParticles = v, left, row, columnWidth);
        row = addToggle("Target HUD", () -> config.targetHud, v -> config.targetHud = v, left, row, columnWidth);
        row = addToggle("Target ESP", () -> config.targetEsp, v -> config.targetEsp = v, left, row, columnWidth);
        row = addToggle("Player Trails", () -> config.playerTrails, v -> config.playerTrails = v, left, row, columnWidth);
        row = addToggle("Fullbright", () -> config.fullbright, v -> config.fullbright = v, left, row, columnWidth);
        row = addToggle("Damage Vignette", () -> config.damageVignette, v -> config.damageVignette = v, left, row, columnWidth);
        row = addToggle("Damage Numbers", () -> config.damageNumbers, v -> config.damageNumbers = v, left, row, columnWidth);
        row = addToggle("Totem Pop Notifications", () -> config.totemPopNotifications, v -> config.totemPopNotifications = v, left, row, columnWidth);
        row = addToggle("Armor HUD", () -> config.armorHud, v -> config.armorHud = v, left, row, columnWidth);
        row = addToggle("Potion HUD", () -> config.potionHud, v -> config.potionHud = v, left, row, columnWidth);
        row = addToggle("Coordinates HUD", () -> config.coordinatesHud, v -> config.coordinatesHud = v, left, row, columnWidth);
        row = addToggle("Performance HUD", () -> config.performanceHud, v -> config.performanceHud = v, right, 0, columnWidth);
        row = addToggle("Keystrokes HUD", () -> config.keystrokesHud, v -> config.keystrokesHud = v, right, row - 1, columnWidth);
        row = addToggle("Totem Counter", () -> config.totemHud, v -> config.totemHud = v, right, row - 1, columnWidth);
        row = addToggle("Durability HUD", () -> config.durabilityHud, v -> config.durabilityHud = v, right, row - 1, columnWidth);
        row = addToggle("Compass HUD", () -> config.compassHud, v -> config.compassHud = v, right, row - 1, columnWidth);
        row = addToggle("Hunger HUD", () -> config.hungerHud, v -> config.hungerHud = v, right, row - 1, columnWidth);
        row = addToggle("Clock HUD", () -> config.clockHud, v -> config.clockHud = v, right, row - 1, columnWidth);
        row = addToggle("Nearby Players HUD", () -> config.nearbyPlayersHud, v -> config.nearbyPlayersHud = v, right, row - 1, columnWidth);
        row = addToggle("Custom Crosshair", () -> config.customCrosshair, v -> config.customCrosshair = v, right, row - 1, columnWidth);
        row = addToggle("Improved Nametags", () -> config.improvedNametags, v -> config.improvedNametags = v, right, row - 1, columnWidth);
        row = addToggle("Hide Weather", () -> config.hideWeather, v -> config.hideWeather = v, right, row - 1, columnWidth);
        row = addToggle("China Hat", () -> config.chinaHat, v -> config.chinaHat = v, right, row - 1, columnWidth);

        int buttonY = this.height - 34;
        this.addRenderableWidget(Button.builder(Component.literal("Save & Close"), button -> {
            config.save();
            this.onClose();
        }).bounds(this.width / 2 - 102, buttonY, 204, 20).build());
    }

    private int addToggle(String label, Supplier<Boolean> getter, Consumer<Boolean> setter,
                          int x, int row, int width) {
        int y = 42 + row * 23;
        Button button = Button.builder(toggleLabel(label, getter.get()), widget -> {
            boolean next = !getter.get();
            setter.accept(next);
            config.save();
            widget.setMessage(toggleLabel(label, next));
        }).bounds(x, y, width, 20).build();
        this.addRenderableWidget(button);
        toggleButtons.add(button);
        return row + 1;
    }

    private static Component toggleLabel(String label, boolean enabled) {
        return Component.literal(label + "  " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void onClose() {
        config.save();
        this.minecraft.setScreen(parent);
    }
}
