package com.marrybye.retromcrenewed.modules.waterlogging;

/**
 * Marks a block that occupies a water cell without being a liquid block. The translucent chunk mesh draws a water
 * volume for it through {@code WaterCellRenderer}.
 */
public interface IWaterCellBlock {

    /** Whether the cell counts as water itself, like a bubble column. Plants only stand in the water around them. */
    default boolean isRealWater() {
        return false;
    }
}
