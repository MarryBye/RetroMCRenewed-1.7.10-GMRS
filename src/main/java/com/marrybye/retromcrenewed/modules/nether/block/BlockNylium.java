package com.marrybye.retromcrenewed.modules.nether.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.nether.world.NetherVegetation;

/** NyliumBlock of 26.4. */
public class BlockNylium extends BlockNether implements IGrowable {

    public BlockNylium(String name) {
        super(name, Material.rock, 0.4F, 0.4F);
        this.sound("nylium");
        this.textures("minecraft:netherrack", name + "_side", name);
        this.setTickRandomly(true);
    }

    public static boolean is(Block block) {
        return block instanceof BlockNylium;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (!world.isRemote && world.getBlock(x, y + 1, z)
            .isOpaqueCube()) world.setBlock(x, y, z, Blocks.netherrack);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(Blocks.netherrack);
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this);
    }

    @Override
    public boolean func_149851_a(World world, int x, int y, int z, boolean isRemote) {
        return world.isAirBlock(x, y + 1, z);
    }

    @Override
    public boolean func_149852_a(World world, Random random, int x, int y, int z) {
        return true;
    }

    @Override
    public void func_149853_b(World world, Random random, int x, int y, int z) {
        NetherVegetation.growOnNylium(world, random, x, y + 1, z);
    }
}
