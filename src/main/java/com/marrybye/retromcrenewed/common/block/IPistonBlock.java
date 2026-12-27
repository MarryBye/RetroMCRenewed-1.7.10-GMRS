package com.marrybye.retromcrenewed.common.block;

/** A block that pistons move in a way of its own. */
public interface IPistonBlock {

    enum Kind {
        /** Moves what is beside it, but nothing sticks to another kind of glue. */
        STICKY,
        /** Sticky, and carries what stands on it. */
        CARRYING,
        /** Is pushed, but never pulled. */
        ONLY_PUSHED
    }

    Kind getPistonKind();
}
