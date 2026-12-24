package com.marrybye.retromcrenewed.common.chat;

import net.minecraft.event.ClickEvent;

import com.marrybye.retromcrenewed.mixins.early.common.ClickActionAccessor;

/** Adds the action copy_to_clipboard to those of 1.7.10. The commands module does the copying. */
public final class ClickActions {

    /**
     * Not in the list of the enum, which new versions of Java do not let grow. The game only compares actions and
     * finds them by name.
     */
    public static final ClickEvent.Action COPY_TO_CLIPBOARD = ClickActionAccessor
        .common$create("COPY_TO_CLIPBOARD", ClickEvent.Action.values().length, "copy_to_clipboard", true);

    private ClickActions() {}

    /** The game finds actions of received texts by name. */
    public static void init() {
        ClickActionAccessor.common$getNames()
            .put(COPY_TO_CLIPBOARD.getCanonicalName(), COPY_TO_CLIPBOARD);
    }
}
