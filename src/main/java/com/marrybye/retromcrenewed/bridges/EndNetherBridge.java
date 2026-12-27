package com.marrybye.retromcrenewed.bridges;

import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.end.EndBlocks;
import com.marrybye.retromcrenewed.modules.end.MobHeads;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglin;
import com.marrybye.retromcrenewed.modules.nether.entity.PiglinItems;

/** Piglins lose their heads and guard shulker boxes. */
public class EndNetherBridge implements IBridge {

    @Override
    public void connect() {
        MobHeads.add(EntityPiglin.class, new ItemStack(EndBlocks.piglinHead));
        PiglinItems.addGuarded(EndBlocks.shulkerBox);
    }
}
