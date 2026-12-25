package com.marrybye.retromcrenewed.modules.nether.block;

import java.util.ArrayList;

import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Sometimes gives gold nuggets, more often with fortune. */
public class BlockGildedBlackstone extends BlockNether {

    private static final float[] CHANCES = { 0.1F, 0.14285715F, 0.25F, 1 };

    public BlockGildedBlackstone() {
        super("gilded_blackstone", Material.rock, 1.5F, 6);
        this.sound("gilded_blackstone");
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        boolean gold = world.rand.nextFloat() < CHANCES[Math.min(fortune, 3)];
        drops.add(gold ? new ItemStack(Items.gold_nugget, 2 + world.rand.nextInt(4)) : new ItemStack(this));
        return drops;
    }
}
