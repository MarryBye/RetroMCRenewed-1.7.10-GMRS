package com.marrybye.retromcrenewed.modules.menu.client.screen;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;

/** MouseSettingsScreen of 26.4 with the options of 1.7.10. */
class MouseSettingsScreen extends OptionListScreen {

    static final GameSettings.Options[] OPTIONS = { GameSettings.Options.SENSITIVITY, GameSettings.Options.INVERT_MOUSE,
        GameSettings.Options.TOUCHSCREEN };

    MouseSettingsScreen(GuiScreen parent) {
        super(parent, "options.mouse_settings.title", OPTIONS);
    }
}
