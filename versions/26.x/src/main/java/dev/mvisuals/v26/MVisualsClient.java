package dev.mvisuals.v26;

import com.mojang.blaze3d.platform.InputConstants;
import dev.mvisuals.NickGlowController;
import dev.mvisuals.config.MVisualsConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "mvisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static MVisualsConfig config;
    private static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        config = MVisualsConfig.load();
        NickGlowController.initialize();
        MVisualsRenderer.initialize();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.mvisuals.menu",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_RIGHT_SHIFT,
                category
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new MVisualsSettingsScreen(null));
            }
        });
        LOGGER.info("MVisuals 26.x initialized with {} player overrides.", config.playerOverrides.size());
    }

    public static MVisualsConfig config() {
        return config;
    }

    public static String menuKeyName() {
        return menuKey == null ? "Right Shift" : menuKey.getTranslatedKeyMessage().getString();
    }
}