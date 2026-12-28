package com.marrybye.retromcrenewed.common.client.input.gamepad;

/** A screen of buttons and slots with sections that LB and RB switch. */
public interface IGamepadSections {

    /** @param direction -1 for LB, 1 for RB */
    void gamepadSwitchSection(int direction);

    /** The key of the text for LB and RB. */
    default String getGamepadSectionsPrompt() {
        return "gamepad.prompt.tab";
    }
}
