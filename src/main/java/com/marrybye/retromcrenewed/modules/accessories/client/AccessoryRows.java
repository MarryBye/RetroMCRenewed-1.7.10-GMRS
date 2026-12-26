package com.marrybye.retromcrenewed.modules.accessories.client;

import com.marrybye.retromcrenewed.modules.accessories.AccessoriesConfig.Side;

/**
 * Places of the slots around a slot for armour, in columns from there: negative ones are on its left. Cosmetic armour
 * is
 * on the left, or on the right if the accessories are on the left.
 */
final class AccessoryRows {

    private static final int COLUMNS = 5;

    private final Side side;
    private final boolean hasCosmetic;
    private final int leftColumns;
    private final int rightColumns;

    /**
     * @param leftRoom  how many columns fit on the screen on the left
     * @param rightRoom the same on the right
     */
    AccessoryRows(Side side, boolean hasCosmetic, int accessories, int leftRoom, int rightRoom) {
        this.side = side;
        this.hasCosmetic = hasCosmetic;
        int left = Math.min(COLUMNS, leftRoom - (hasCosmetic && side != Side.LEFT ? 1 : 0));
        int right = Math.min(COLUMNS, rightRoom - (hasCosmetic && side == Side.LEFT ? 1 : 0));
        if (side == Side.BOTH) {
            // Cosmetic armour counts, so that both sides are equally long.
            int half = (accessories + (hasCosmetic ? 1 : 0)) / 2 - (hasCosmetic ? 1 : 0);
            left = Math.max(0, Math.min(left, half));
            right = Math.max(1, Math.min(right, accessories - left));
        } else if (side == Side.LEFT) {
            right = 0;
            left = Math.max(1, left);
        } else {
            left = 0;
            right = Math.max(1, right);
        }
        this.leftColumns = left;
        this.rightColumns = right;
    }

    int getCosmeticColumn() {
        return this.side == Side.LEFT ? 1 : -1;
    }

    /** First to the right, then to the left, then the next row. */
    int getColumn(int accessory) {
        int place = accessory % (this.leftColumns + this.rightColumns);
        if (place < this.rightColumns) return 1 + place;
        return -1 - (place - this.rightColumns) - (this.hasCosmetic && this.side != Side.LEFT ? 1 : 0);
    }

    int getRow(int accessory) {
        return accessory / (this.leftColumns + this.rightColumns);
    }
}
