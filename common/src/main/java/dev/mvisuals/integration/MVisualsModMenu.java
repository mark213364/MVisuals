package dev.mvisuals.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Makes MVisuals configurable from the Fabric Mod Menu screen. */
public final class MVisualsModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return MVisualsConfigScreen::create;
    }
}
