package com.marrybye.retromcrenewed.common.client.gui.slots;

import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;

import com.marrybye.retromcrenewed.common.client.input.KeyBindingExt;
import com.marrybye.retromcrenewed.common.client.input.KeyConflictContext;

/** The key that sends an item into a worn storage, or out of one, while it is clicked or dragged over. */
public final class StowKey {

    public static final KeyBinding KEY = new KeyBinding(
        "key.retromcrenewed.stow",
        Keyboard.KEY_LMENU,
        "key.categories.inventory");
    static {
        KeyBindingExt.setContext(KEY.getKeyDescription(), KeyConflictContext.GUI);
    }

    private StowKey() {}

    public static boolean isHeld() {
        return KeyBindingExt.isHeld(KEY);
    }
}
