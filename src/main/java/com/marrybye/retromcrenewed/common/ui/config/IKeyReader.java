package com.marrybye.retromcrenewed.common.ui.config;

/** Turns what the player presses into what an option for a key holds. */
public interface IKeyReader<T> {

    int CONTROL = 1;
    int ALT = 2;
    int SHIFT = 4;

    /** @param held {@link #CONTROL}, {@link #ALT} and {@link #SHIFT} besides the key itself */
    T readKey(int keyCode, int held);

    T readMouse(int button, int held);

    /** No key at all. */
    T readNothing();
}
