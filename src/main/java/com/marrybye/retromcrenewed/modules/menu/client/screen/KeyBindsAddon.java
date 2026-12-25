package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.settings.GameSettings;

import com.marrybye.retromcrenewed.mixins.early.menu.client.GuiControlsAccessor;

/** KeyBindsScreen of 26.4. The settings of the mouse are in a screen of their own, see ControlsScreen. */
final class KeyBindsAddon extends ScreenAddon {

    private static final int DONE = 200;
    private static final int RESET_ALL = 201;

    private final GuiControls controls;

    KeyBindsAddon(GuiControls screen, List<GuiButton> buttons) {
        super(screen, buttons);
        this.controls = screen;
        for (GameSettings.Options option : MouseSettingsScreen.OPTIONS) hide(option.returnEnumOrdinal());
        place(RESET_ALL, this.center - 154, this.height - 26, 150, null);
        place(DONE, this.center + 4, this.height - 26, 150, null);
        GuiControlsAccessor accessor = (GuiControlsAccessor) screen;
        accessor.menu$setTitle(text("controls.keybinds.title"));
        accessor.menu$getList()
            .func_148122_a(this.width, this.height, 33, this.height - 33);
    }

    /** While a key is chosen, Esc removes it. */
    @Override
    public int backButton() {
        return this.controls.buttonId == null ? DONE : -1;
    }
}
