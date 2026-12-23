package dev.mvisuals;

import dev.mvisuals.config.MVisualsConfig;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "mvisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static MVisualsConfig config;

    @Override
    public void onInitializeClient() {
        config = MVisualsConfig.load();
        dev.mvisuals.command.MVisualsCommands.register();
        LOGGER.info("MVisuals initialized. Nick Glow config loaded with {} player overrides.",
                config.playerOverrides.size());
    }

    public static MVisualsConfig config() {
        return config;
    }
}
