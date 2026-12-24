package com.marrybye.retromcrenewed.common.chat;

import net.minecraft.event.ClickEvent;
import net.minecraftforge.common.util.EnumHelper;

import com.marrybye.retromcrenewed.mixins.early.common.ClickActionAccessor;

/** Adds the action copy_to_clipboard to those of 1.7.10. The commands module does the copying. */
public final class ClickActions {

    public static final ClickEvent.Action COPY_TO_CLIPBOARD = EnumHelper.addEnum(
        ClickEvent.Action.class,
        "COPY_TO_CLIPBOARD",
        new Class<?>[] { String.class, boolean.class },
        new Object[] { "copy_to_clipboard", true });

    private ClickActions() {}

    /** The game finds actions of received texts by name. */
    public static void init() {
        ClickActionAccessor.common$getNames()
            .put(COPY_TO_CLIPBOARD.getCanonicalName(), COPY_TO_CLIPBOARD);
    }
}
