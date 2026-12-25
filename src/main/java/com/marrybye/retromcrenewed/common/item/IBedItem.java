package com.marrybye.retromcrenewed.common.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** An {@code ItemBed} that places another bed than that of 1.7.10. */
public interface IBedItem {

    Block getBed();

    /** Called for each half on the server. */
    void onPlaced(ItemStack stack, World world, int x, int y, int z);
}
