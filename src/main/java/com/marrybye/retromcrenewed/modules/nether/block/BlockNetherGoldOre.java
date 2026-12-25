package com.marrybye.retromcrenewed.modules.nether.block;

import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;

public class BlockNetherGoldOre extends BlockNether {

    private final Random random = new Random();

    public BlockNetherGoldOre() {
        super("nether_gold_ore", Material.rock, 3, 3);
        this.sound("nether_gold_ore");
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Items.gold_nugget;
    }

    @Override
    public int quantityDroppedWithBonus(int fortune, Random random) {
        int count = 2 + random.nextInt(5);
        return fortune > 0 ? count * Math.max(random.nextInt(fortune + 2), 1) : count;
    }

    @Override
    public int getExpDrop(IBlockAccess world, int meta, int fortune) {
        return this.random.nextInt(2);
    }
}
