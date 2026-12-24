package com.marrybye.retromcrenewed.modules.ocean.item;

import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;

public class ItemDriedKelp extends ItemFood {

    public ItemDriedKelp() {
        super(1, 0.3F, false);
        setTextureName("retromcrenewed:dried_kelp");
        setUnlocalizedName("retromcrenewed.dried_kelp");
    }

    /** 26.4 dried kelp eats in 16 ticks (0.8 s) instead of the vanilla 32-tick food duration. */
    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 16;
    }
}
