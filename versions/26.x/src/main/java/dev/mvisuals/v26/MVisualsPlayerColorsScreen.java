package dev.mvisuals.v26;

import dev.mvisuals.config.MVisualsConfig;
import dev.mvisuals.config.PlayerGlowOverride;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Per-player Nick Glow color overrides for players currently in the client world. */
public final class MVisualsPlayerColorsScreen extends Screen {
    private static final String[] COLORS = {
            "#FF3B30", "#35D07F", "#38BDF8", "#F59E0B",
            "#D946EF", "#FFFFFF", "#8B5CF6", "#00D4AA"
    };
    private final Screen parent;
    private final MVisualsConfig config;

    public MVisualsPlayerColorsScreen(Screen parent) {
        super(Component.literal("MVisuals - Player Colors"));
        this.parent = parent;
        this.config = MVisualsClient.config();
    }

    @Override
    protected void init() {
        int row = 0;
        var level = Minecraft.getInstance().level;
        if (level != null) {
            for (var player : level.players()) {
                if (player == Minecraft.getInstance().player) continue;
                String name = player.getName().getString();
                int y = 42 + row * 24;
                Button button = Button.builder(label(name), widget -> {
                    PlayerGlowOverride current = config.getOverride(name);
                    String currentColor = current == null || !current.enabled
                            ? null : PlayerGlowOverride.normalizeColor(current.color);
                    int index = -1;
                    for (int i = 0; i < COLORS.length; i++) if (COLORS[i].equals(currentColor)) index = i;
                    if (index >= COLORS.length - 1) {
                        config.removeOverride(name);
                    } else {
                        config.setOverride(name, new PlayerGlowOverride(COLORS[index + 1]));
                    }
                    widget.setMessage(label(name));
                }).bounds(this.width / 2 - 115, y, 230, 20).build();
                this.addRenderableWidget(button);
                row++;
                if (row >= 10) break;
            }
        }
        this.addRenderableWidget(Button.builder(Component.literal("Back"), button -> this.onClose())
                .bounds(this.width / 2 - 70, this.height - 32, 140, 20).build());
    }

    private Component label(String name) {
        PlayerGlowOverride override = config.getOverride(name);
        String color = override == null || !override.enabled ? "DEFAULT" : PlayerGlowOverride.normalizeColor(override.color);
        return Component.literal(name + "  " + color);
    }

    @Override
    public void onClose() {
        config.save();
        this.minecraft.setScreen(parent);
    }
}
