package dev.mvisuals;

import dev.mvisuals.config.MVisualsConfig;
import dev.mvisuals.integration.MVisualsConfigScreen;
import dev.mvisuals.render.MVisualsRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "mvisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static MVisualsConfig config;
    private static KeyBinding menuKey;
    @Override public void onInitializeClient() {
        config = MVisualsConfig.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mvisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.create(Identifier.of("mvisuals", "main"))));
        MVisualsRenderer.initialize();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) if (client.currentScreen == null) client.setScreen(MVisualsConfigScreen.create(null));
        });
        LOGGER.info("MVisuals initialized with {} player overrides.", config.playerOverrides.size());
    }
    public static MVisualsConfig config() { return config; }
    public static String menuKeyName() { return menuKey == null ? "Right Shift" : menuKey.getBoundKeyLocalizedText().getString(); }
}
