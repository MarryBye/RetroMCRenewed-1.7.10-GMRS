package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;

public class GuiOverlayButton {

    /** Whether the player has what belongs into a slot. */
    public static class ItemOverlayState {

        protected PositionedStack slot;
        protected boolean isPresent;

        public ItemOverlayState(PositionedStack slot, boolean isPresent) {
            this.slot = slot;
            this.isPresent = isPresent;
        }

        public PositionedStack getSlot() {
            return this.slot;
        }

        public boolean isPresent() {
            return this.isPresent;
        }
    }
}
