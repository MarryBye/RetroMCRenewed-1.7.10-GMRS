package com.marrybye.retromcrenewed.modules.nature.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.nature.block.BlockBamboo;

public class ItemBamboo extends ItemBlock {

    public ItemBamboo(Block block) {
        super(block);
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        BlockBamboo.place(world, x, y, z);
        return true;
    }
}
