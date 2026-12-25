package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;

/**
 * OptionsScreen of 26.4. The settings for broadcasts to Twitch and the "super secret" shaders are not in it any more:
 * the former have not worked for years.
 */
final class OptionsAddon extends ScreenAddon {

    private static final int CONTROLS = 100;
    private static final int VIDEO = 101;
    private static final int LANGUAGE = 102;
    private static final int CHAT = 103;
    private static final int SNOOPER = 104;
    private static final int RESOURCE_PACKS = 105;
    private static final int SOUNDS = 106;
    private static final int BROADCAST = 107;
    private static final int DONE = 200;
    private static final int SECRET = 8675309;
    private static final int[] ORDER = { SOUNDS, VIDEO, CONTROLS, LANGUAGE, CHAT, RESOURCE_PACKS, SNOOPER };

    private int cell;

    OptionsAddon(GuiScreen screen, List<GuiButton> buttons) {
        super(screen, buttons);
        place(GameSettings.Options.FOV.returnEnumOrdinal(), this.center - 154, 29, 150, null);
        place(GameSettings.Options.DIFFICULTY.returnEnumOrdinal(), this.center + 4, 29, 150, null);
        hide(BROADCAST);
        hide(SECRET);
        for (int id : ORDER) placeInGrid(button(id));
        for (GuiButton button : buttons) {
            // What other mods have added.
            if (button.visible && button.id > GameSettings.Options.values().length
                && (button.id < CONTROLS || button.id > BROADCAST)
                && button.id != DONE
                && button.width == 150) placeInGrid(button);
        }
        place(DONE, this.center - 100, this.height - 26, 200, null);
    }

    private void placeInGrid(GuiButton button) {
        if (button == null) return;
        int top = Math.min(91, this.height - 33 - 4 * 24);
        place(button, this.center - 154 + this.cell % 2 * 158, top + this.cell / 2 * 24, 150);
        this.cell++;
    }

    @Override
    public boolean press(GuiButton button) {
        if (button.id != CONTROLS) return false;
        this.minecraft.gameSettings.saveOptions();
        this.minecraft.displayGuiScreen(new ControlsScreen(this.screen));
        return true;
    }

    @Override
    public int backButton() {
        return DONE;
    }
}
