package com.marrybye.retromcrenewed.common.client.gui;

/** Every screen of the game: something was added to it that gets the mouse and the keys before the screen itself. */
public interface IScreenInput {

    /** @return whether the click is done */
    boolean common$handleClick(int mouseX, int mouseY, int button);

    /** @return whether the key is done */
    boolean common$handleKey(char character, int key);
}
