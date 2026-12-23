package dev.mvisuals.command;

import dev.mvisuals.MVisualsClient;
import dev.mvisuals.config.MVisualsConfig;
import dev.mvisuals.config.PlayerGlowOverride;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
import static com.mojang.brigadier.arguments.StringArgumentType.word;
import static com.mojang.brigadier.arguments.StringArgumentType.getString;

/** Local client commands for configuring Nick Glow without server-side support. */
public final class MVisualsCommands {
    private MVisualsCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("mvisuals")
                .then(literal("color")
                    .then(argument("player", word())
                        .then(argument("hex", word()).executes(context -> {
                            String player = getString(context, "player");
                            String color = getString(context, "hex");
                            try {
                                MVisualsConfig config = MVisualsClient.config();
                                PlayerGlowOverride override = config.getOverride(player);
                                if (override == null) override = new PlayerGlowOverride(color);
                                override.color = PlayerGlowOverride.normalizeColor(color);
                                config.setOverride(player, override);
                                context.getSource().sendFeedback(Text.literal(
                                    "MVisuals: " + player + " -> " + override.color));
                                return 1;
                            } catch (IllegalArgumentException exception) {
                                context.getSource().sendError(Text.literal(exception.getMessage()));
                                return 0;
                            }
                        }))))
                .then(literal("enable").then(argument("player", word()).executes(context ->
                    setEnabled(context.getSource(), getString(context, "player"), true))))
                .then(literal("disable").then(argument("player", word()).executes(context ->
                    setEnabled(context.getSource(), getString(context, "player"), false))))
                .then(literal("reset").then(argument("player", word()).executes(context -> {
                    String player = getString(context, "player");
                    MVisualsClient.config().removeOverride(player);
                    context.getSource().sendFeedback(Text.literal(
                        "MVisuals: removed custom Nick Glow settings for " + player));
                    return 1;
                })))
                .then(literal("default").then(argument("hex", word()).executes(context -> {
                    try {
                        MVisualsConfig config = MVisualsClient.config();
                        config.defaultPlayerColor = PlayerGlowOverride.normalizeColor(
                            getString(context, "hex"));
                        config.save();
                        context.getSource().sendFeedback(Text.literal(
                            "MVisuals: default player color -> " + config.defaultPlayerColor));
                        return 1;
                    } catch (IllegalArgumentException exception) {
                        context.getSource().sendError(Text.literal(exception.getMessage()));
                        return 0;
                    }
                })))
                .then(literal("outline")
                    .then(argument("player", word())
                        .then(argument("enabled", word()).executes(context ->
                            setFlag(context.getSource(), getString(context, "player"),
                                getString(context, "enabled"), true)))))
                .then(literal("glow")
                    .then(argument("player", word())
                        .then(argument("enabled", word()).executes(context ->
                            setFlag(context.getSource(), getString(context, "player"),
                                getString(context, "enabled"), false)))))
                .then(literal("list").executes(context -> {
                    MVisualsConfig config = MVisualsClient.config();
                    context.getSource().sendFeedback(Text.literal(
                        "MVisuals Nick Glow: " + config.playerOverrides.size()
                        + " player overrides; default " + config.defaultPlayerColor));
                    config.playerOverrides.forEach((name, value) ->
                        context.getSource().sendFeedback(Text.literal(
                            name + " = " + value.color + (value.enabled ? " (on)" : " (off)"))));
                    return 1;
                }))
            )
        );
    }

    private static int setFlag(FabricClientCommandSource source, String player, String value, boolean outline) {
        if (!value.equalsIgnoreCase("on") && !value.equalsIgnoreCase("off")) {
            source.sendError(Text.literal("Use on or off."));
            return 0;
        }
        MVisualsConfig config = MVisualsClient.config();
        PlayerGlowOverride override = config.getOverride(player);
        if (override == null) override = new PlayerGlowOverride(config.defaultPlayerColor);
        boolean enabled = value.equalsIgnoreCase("on");
        if (outline) override.useOutline = enabled;
        else override.useGlow = enabled;
        config.setOverride(player, override);
        source.sendFeedback(Text.literal("MVisuals: " + (outline ? "outline" : "glow")
            + " for " + player + " -> " + value.toLowerCase()));
        return 1;
    }

    private static int setEnabled(FabricClientCommandSource source, String player, boolean enabled) {
        MVisualsConfig config = MVisualsClient.config();
        PlayerGlowOverride override = config.getOverride(player);
        if (override == null) override = new PlayerGlowOverride(config.defaultPlayerColor);
        override.enabled = enabled;
        config.setOverride(player, override);
        source.sendFeedback(Text.literal("MVisuals: Nick Glow for " + player
            + (enabled ? " enabled" : " disabled")));
        return 1;
    }
}
