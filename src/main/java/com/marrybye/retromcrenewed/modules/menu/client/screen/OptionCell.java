package com.marrybye.retromcrenewed.modules.menu.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.settings.GameSettings;

/** One option in {@link OptionRows}. */
class OptionCell {

    final GuiButton button;
    private final Runnable action;

    OptionCell(GuiButton button, Runnable action) {
        this.button = button;
        this.action = action;
    }

    static OptionCell of(GameSettings.Options option) {
        GameSettings settings = Minecraft.getMinecraft().gameSettings;
        int id = option.returnEnumOrdinal();
        if (option.getEnumFloat()) return new OptionCell(new GuiOptionSlider(id, 0, 0, option), () -> {});
        GuiButton button = new GuiOptionButton(id, 0, 0, option, settings.getKeyBinding(option));
        return new OptionCell(button, () -> {
            settings.setOptionValue(option, 1);
            button.displayString = settings.getKeyBinding(option);
        });
    }

    String tooltip() {
        return "";
    }

    boolean press(int mouseX, int mouseY) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (!this.button.mousePressed(minecraft, mouseX, mouseY)) return false;
        this.button.func_146113_a(minecraft.getSoundHandler());
        this.action.run();
        return true;
    }

    void release(int mouseX, int mouseY) {
        this.button.mouseReleased(mouseX, mouseY);
    }
}
