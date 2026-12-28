package com.marrybye.retromcrenewed.common.client.input.gamepad;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;

/** Something that stands beside the window of every container and handles the mouse on its own. */
public interface IGamepadArea {

    void addTargets(GuiContainer gui, List<FocusTarget> targets);

    /** Returns true if the click was for this. */
    boolean press(GuiContainer gui, int x, int y, int button);

    void release(GuiContainer gui, int x, int y, int button);
}
