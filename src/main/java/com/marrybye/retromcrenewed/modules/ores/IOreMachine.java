package com.marrybye.retromcrenewed.modules.ores;

import net.minecraft.item.ItemStack;

/** One tech mod's grinding machine, reached reflectively so that mod stays a soft dependency. */
public interface IOreMachine {

    /** Name for the log line. */
    String name();

    /**
     * Registers {@code input -> output}.
     *
     * @return true when the recipe was added, false when the machine already had one for this input.
     */
    boolean add(ItemStack input, ItemStack output) throws Exception;
}
