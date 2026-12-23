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
    private static final String[] PALETTE = {"#FF3B30", "#35D07F", "#38BDF8", "#F59E0B", "#D946EF", "#FFFFFF", "#8B5CF6", "#00D4AA"};

    public MVisualsSettingsScreen(Screen parent) {
        super(Component.literal("MVisuals"));
        this.parent = parent;
        this.config = MVisualsClient.config();
    }

    @Override
    protected void init() {
        toggleButtons.clear();
        this.addRenderableWidget(Button.builder(Component.literal("Nick Glow Color: " + config.defaultPlayerColor), button -> {
            int index = 0;
            for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i].equalsIgnoreCase(config.defaultPlayerColor)) index = i;
            config.defaultPlayerColor = PALETTE[(index + 1) % PALETTE.length];
            config.save();
            button.setMessage(Component.literal("Nick Glow Color: " + config.defaultPlayerColor));
        }).bounds(this.width / 2 - 115, 14, 230, 20).build());
        int columnWidth = Math.min(250, (this.width - 80) / 2);
        int left = (this.width - columnWidth * 2 - 12) / 2;
        int right = left + columnWidth + 12;
        int leftRow = 0;
        leftRow = addToggle("Nick Glow", () -> config.nickGlowEnabled, v -> config.nickGlowEnabled = v, left, leftRow, columnWidth);
        leftRow = addToggle("Hit Particles", () -> config.hitParticles, v -> config.hitParticles = v, left, leftRow, columnWidth);
        leftRow = addToggle("Target HUD", () -> config.targetHud, v -> config.targetHud = v, left, leftRow, columnWidth);
        leftRow = addToggle("Target ESP", () -> config.targetEsp, v -> config.targetEsp = v, left, leftRow, columnWidth);
        leftRow = addToggle("Player Trails", () -> config.playerTrails, v -> config.playerTrails = v, left, leftRow, columnWidth);
        leftRow = addToggle("Fullbright", () -> config.fullbright, v -> config.fullbright = v, left, leftRow, columnWidth);
        leftRow = addToggle("Damage Vignette", () -> config.damageVignette, v -> config.damageVignette = v, left, leftRow, columnWidth);
        leftRow = addToggle("Damage Numbers", () -> config.damageNumbers, v -> config.damageNumbers = v, left, leftRow, columnWidth);
        leftRow = addToggle("Totem Pop Notifications", () -> config.totemPopNotifications, v -> config.totemPopNotifications = v, left, leftRow, columnWidth);
        leftRow = addToggle("Armor HUD", () -> config.armorHud, v -> config.armorHud = v, left, leftRow, columnWidth);
        leftRow = addToggle("Potion HUD", () -> config.potionHud, v -> config.potionHud = v, left, leftRow, columnWidth);
        leftRow = addToggle("Coordinates HUD", () -> config.coordinatesHud, v -> config.coordinatesHud = v, left, leftRow, columnWidth);
        leftRow = addToggle("Default Outline", () -> config.defaultOutline, v -> config.defaultOutline = v, left, leftRow, columnWidth);
        leftRow = addToggle("Default Glow", () -> config.defaultGlow, v -> config.defaultGlow = v, left, leftRow, columnWidth);

        int rightRow = 0;
        rightRow = addToggle("Performance HUD", () -> config.performanceHud, v -> config.performanceHud = v, right, rightRow, columnWidth);
        rightRow = addToggle("Keystrokes HUD", () -> config.keystrokesHud, v -> config.keystrokesHud = v, right, rightRow, columnWidth);
        rightRow = addToggle("Totem Counter", () -> config.totemHud, v -> config.totemHud = v, right, rightRow, columnWidth);
        rightRow = addToggle("Durability HUD", () -> config.durabilityHud, v -> config.durabilityHud = v, right, rightRow, columnWidth);
        rightRow = addToggle("Compass HUD", () -> config.compassHud, v -> config.compassHud = v, right, rightRow, columnWidth);
        rightRow = addToggle("Hunger HUD", () -> config.hungerHud, v -> config.hungerHud = v, right, rightRow, columnWidth);
        rightRow = addToggle("Clock HUD", () -> config.clockHud, v -> config.clockHud = v, right, rightRow, columnWidth);
        rightRow = addToggle("Nearby Players HUD", () -> config.nearbyPlayersHud, v -> config.nearbyPlayersHud = v, right, rightRow, columnWidth);
        rightRow = addToggle("Custom Crosshair", () -> config.customCrosshair, v -> config.customCrosshair = v, right, rightRow, columnWidth);
        rightRow = addToggle("Improved Nametags", () -> config.improvedNametags, v -> config.improvedNametags = v, right, rightRow, columnWidth);
        rightRow = addToggle("Hide Weather", () -> config.hideWeather, v -> config.hideWeather = v, right, rightRow, columnWidth);
        rightRow = addToggle("China Hat", () -> config.chinaHat, v -> config.chinaHat = v, right, rightRow, columnWidth);
        rightRow = addToggle("HUD Animations", () -> config.hudAnimations, v -> config.hudAnimations = v, right, rightRow, columnWidth);
        rightRow = addToggle("Compact HUD", () -> config.compactHud, v -> config.compactHud = v, right, rightRow, columnWidth);

        int buttonY = this.height - 34;
        this.addRenderableWidget(Button.builder(Component.literal("Player Colors"), button ->
                this.minecraft.setScreen(new MVisualsPlayerColorsScreen(this)))
                .bounds(this.width / 2 - 210, buttonY, 100, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Save & Close"), button -> {
            config.save();
            this.onClose();
        }).bounds(this.width / 2 - 102, buttonY, 204, 20).build());
    }

    private int addToggle(String label, Supplier<Boolean> getter, Consumer<Boolean> setter,
                          int x, int row, int width) {
        int y = 42 + row * 21;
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
