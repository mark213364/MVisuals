package dev.mvisuals;
import dev.mvisuals.config.MVisualsConfig;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/** Entry point for the unobfuscated Minecraft 26.x client implementation. */
public final class MVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "mvisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static MVisualsConfig config;
    @Override public void onInitializeClient() {
        config = MVisualsConfig.load();
        NickGlowController.initialize();
        LOGGER.info("MVisuals 26.x client bootstrap loaded.");
    }
    public static MVisualsConfig config() { return config; }
}
