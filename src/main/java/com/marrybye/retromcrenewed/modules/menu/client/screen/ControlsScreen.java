package com.marrybye.retromcrenewed.modules.menu.client.screen;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiScreen;

/** ControlsScreen of 26.4. Mods that replace the list of keys still replace it when it is opened from here. */
class ControlsScreen extends OptionListScreen {

    private static final int MOUSE = 1;
    private static final int KEYS = 2;

    ControlsScreen(GuiScreen parent) {
        super(parent, "controls.title");
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        super.initGui();
        int left = this.width / 2 - 155;
        this.buttonList
            .add(new GuiButton(MOUSE, left, HEADER + 4, 150, 20, ScreenAddon.text("options.mouse_settings")));
        this.buttonList
            .add(new GuiButton(KEYS, left + 160, HEADER + 4, 150, 20, ScreenAddon.text("controls.keybinds")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == MOUSE) this.mc.displayGuiScreen(new MouseSettingsScreen(this));
        else if (button.id == KEYS) this.mc.displayGuiScreen(new GuiControls(this, this.mc.gameSettings));
        else super.actionPerformed(button);
    }
}
