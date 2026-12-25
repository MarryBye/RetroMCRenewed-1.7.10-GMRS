package com.marrybye.retromcrenewed.modules.boats;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.ItemSimple;

public class ItemModernBoat extends ItemSimple {

    private final BoatWoods.Wood wood;
    private final boolean chest;

    ItemModernBoat(String name, BoatWoods.Wood wood, boolean chest) {
        super(name, CreativeTabs.tabTransport);
        this.wood = wood;
        this.chest = chest;
        this.setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        return BoatPlacing.use(stack, world, player, this.wood, this.chest);
    }
}
