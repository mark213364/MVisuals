package dev.mvisuals.integration;

import dev.mvisuals.MVisualsClient;
import dev.mvisuals.config.MVisualsConfig;
import dev.mvisuals.config.PlayerGlowOverride;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Cloth Config screen exposed through Fabric Mod Menu. */
public final class MVisualsConfigScreen {
    private MVisualsConfigScreen() {}

    public static Screen create(Screen parent) {
        MVisualsConfig config = MVisualsClient.config();
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.literal("MVisuals"));
        ConfigEntryBuilder entries = builder.entryBuilder();

        ConfigCategory general = builder.getOrCreateCategory(Text.literal("Общие"));
        general.addEntry(entries.startBooleanToggle(
                        Text.literal("Подсветка ников"), config.nickGlowEnabled)
                .setDefaultValue(true)
                .setSaveConsumer(value -> config.nickGlowEnabled = value)
                .build());
        general.addEntry(entries.startStrField(
                        Text.literal("Цвет по умолчанию (HEX)"), config.defaultPlayerColor)
                .setDefaultValue("#FF3B30")
                .setSaveConsumer(value -> {
                    try { config.defaultPlayerColor = PlayerGlowOverride.normalizeColor(value); }
                    catch (IllegalArgumentException ignored) { }
                })
                .build());
        general.addEntry(entries.startBooleanToggle(
                        Text.literal("Обводка по умолчанию"), config.defaultOutline)
                .setDefaultValue(true)
                .setSaveConsumer(value -> config.defaultOutline = value)
                .build());
        general.addEntry(entries.startBooleanToggle(
                        Text.literal("Свечение по умолчанию"), config.defaultGlow)
                .setDefaultValue(true)
                .setSaveConsumer(value -> config.defaultGlow = value)
                .build());

        ConfigCategory players = builder.getOrCreateCategory(Text.literal("Игроки"));
        players.addEntry(entries.startStrField(
                        Text.literal("Добавить игрока — ник"), "")
                .setDefaultValue("")
                .setSaveConsumer(value -> {
                    if (value != null && !value.isBlank() && config.getOverride(value) == null) {
                        config.setOverride(value, new PlayerGlowOverride(config.defaultPlayerColor));
                    }
                })
                .build());
        for (var item : config.playerOverrides.entrySet()) {
            String playerName = item.getKey();
            PlayerGlowOverride override = item.getValue();
            players.addEntry(entries.startBooleanToggle(
                            Text.literal(playerName + " — включено"), override.enabled)
                    .setDefaultValue(true)
                    .setSaveConsumer(value -> override.enabled = value)
                    .build());
            players.addEntry(entries.startStrField(
                            Text.literal(playerName + " — цвет HEX"), override.color)
                    .setDefaultValue(config.defaultPlayerColor)
                    .setSaveConsumer(value -> {
                        try { override.color = PlayerGlowOverride.normalizeColor(value); }
                        catch (IllegalArgumentException ignored) { }
                    })
                    .build());
            players.addEntry(entries.startBooleanToggle(
                            Text.literal(playerName + " — обводка"), override.useOutline)
                    .setDefaultValue(true)
                    .setSaveConsumer(value -> override.useOutline = value)
                    .build());
            players.addEntry(entries.startBooleanToggle(
                            Text.literal(playerName + " — свечение"), override.useGlow)
                    .setDefaultValue(true)
                    .setSaveConsumer(value -> override.useGlow = value)
                    .build());
        }

        builder.setSavingRunnable(config::save);
        return builder.build();
    }
}
