package com.marrybye.retromcrenewed.modules.end.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IProjectile;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.end.EndBlocks;

/** ChorusFlowerBlock of 26.4 with the age in the metadata. */
public class BlockChorusFlower extends BlockPlacedModel {

    private static final int DEAD_AGE = 5;
    private static final int HEIGHT = 256;

    public BlockChorusFlower() {
        super(Material.plants, "chorus_flower", null);
        this.setHardness(0.4F);
        this.setHarvestLevel("axe", 0);
        this.setStepSound(soundTypeWood);
        this.setTickRandomly(true);
        ModernBlocks.setup(this, "chorus_flower", CreativeTabs.tabDecorations);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return meta == DEAD_AGE ? "chorus_flower_dead" : "chorus_flower";
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote) return;
        if (!this.canBlockStay(world, x, y, z)) {
            // Only a flower that somebody breaks drops itself.
            world.func_147480_a(x, y, z, false);
            return;
        }
        int age = world.getBlockMetadata(x, y, z);
        if (age >= DEAD_AGE || y + 1 >= HEIGHT || !world.isAirBlock(x, y + 1, z)) return;
        Block plant = EndBlocks.chorusPlant;
        Block below = world.getBlock(x, y - 1, z);
        boolean up = below == Blocks.end_stone || world.isAirBlock(x, y - 1, z);
        boolean onGround = false;
        if (below == plant) {
            int height = 1;
            while (height < DEAD_AGE && world.getBlock(x, y - height - 1, z) == plant) height++;
            onGround = height < DEAD_AGE && world.getBlock(x, y - height - 1, z) == Blocks.end_stone;
            up = height < 2 || height <= random.nextInt(onGround ? 5 : 4);
        }
        if (up && areSidesFree(world, x, y + 1, z, null) && world.isAirBlock(x, y + 2, z)) {
            world.setBlock(x, y, z, plant, 0, 2);
            this.grow(world, x, y + 1, z, age);
            return;
        }
        boolean grown = age < DEAD_AGE - 1 && this.branch(world, x, y, z, age + 1, random, onGround);
        if (grown) world.setBlock(x, y, z, plant, 0, 2);
        else {
            world.setBlockMetadataWithNotify(x, y, z, DEAD_AGE, 2);
            play(world, x, y, z, "death");
        }
    }

    private boolean branch(World world, int x, int y, int z, int age, Random random, boolean onGround) {
        boolean grown = false;
        for (int i = random.nextInt(4) + (onGround ? 1 : 0); i > 0; i--) {
            ForgeDirection side = ForgeDirection.getOrientation(2 + random.nextInt(4));
            int nextX = x + side.offsetX;
            int nextZ = z + side.offsetZ;
            if (!isFree(world, nextX, y, nextZ, side)) continue;
            this.grow(world, nextX, y, nextZ, age);
            grown = true;
        }
        return grown;
    }

    private void grow(World world, int x, int y, int z, int age) {
        world.setBlock(x, y, z, this, age, 2);
        play(world, x, y, z, "grow");
    }

    private static void play(World world, int x, int y, int z, String event) {
        String sound = RetroMCRenewed.MODID + ":block.chorus_flower." + event;
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, sound, 1, 1);
    }

    /** Whether a branch that comes from the given direction has room. */
    private static boolean isFree(World world, int x, int y, int z, ForgeDirection from) {
        return world.isAirBlock(x, y, z) && world.isAirBlock(x, y - 1, z)
            && areSidesFree(world, x, y, z, from.getOpposite());
    }

    private static boolean areSidesFree(World world, int x, int y, int z, ForgeDirection ignored) {
        for (int i = 2; i < 6; i++) {
            ForgeDirection side = ForgeDirection.getOrientation(i);
            if (side != ignored && !world.isAirBlock(x + side.offsetX, y, z + side.offsetZ)) return false;
        }
        return true;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        Block below = world.getBlock(x, y - 1, z);
        if (below == EndBlocks.chorusPlant || below == Blocks.end_stone) return true;
        if (!world.isAirBlock(x, y - 1, z)) return false;
        boolean held = false;
        for (int i = 2; i < 6; i++) {
            ForgeDirection side = ForgeDirection.getOrientation(i);
            if (world.getBlock(x + side.offsetX, y, z + side.offsetZ) == EndBlocks.chorusPlant) {
                if (held) return false;
                held = true;
            } else if (!world.isAirBlock(x + side.offsetX, y, z + side.offsetZ)) return false;
        }
        return held;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!this.canBlockStay(world, x, y, z)) world.scheduleBlockUpdate(x, y, z, this, 1);
    }

    /** Arrows come here by themselves, thrown things through a mixin. */
    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && entity instanceof IProjectile) world.func_147480_a(x, y, z, true);
    }

    /** A whole plant of the outer islands, ChorusFlowerBlock.generatePlant. */
    public static void generatePlant(World world, int x, int y, int z, Random random, int spread) {
        world.setBlock(x, y, z, EndBlocks.chorusPlant, 0, 2);
        generateStem(world, x, y, z, random, x, z, spread, 0);
    }

    private static void generateStem(World world, int x, int y, int z, Random random, int startX, int startZ,
        int spread, int depth) {
        int height = random.nextInt(4) + (depth == 0 ? 2 : 1);
        for (int i = 1; i <= height; i++) {
            if (!areSidesFree(world, x, y + i, z, null)) return;
            world.setBlock(x, y + i, z, EndBlocks.chorusPlant, 0, 2);
        }
        int top = y + height;
        boolean branched = false;
        int stems = depth < 4 ? random.nextInt(4) + (depth == 0 ? 1 : 0) : 0;
        for (int i = 0; i < stems; i++) {
            ForgeDirection side = ForgeDirection.getOrientation(2 + random.nextInt(4));
            int nextX = x + side.offsetX;
            int nextZ = z + side.offsetZ;
            if (Math.abs(nextX - startX) >= spread || Math.abs(nextZ - startZ) >= spread
                || !isFree(world, nextX, top, nextZ, side)) continue;
            branched = true;
            world.setBlock(nextX, top, nextZ, EndBlocks.chorusPlant, 0, 2);
            generateStem(world, nextX, top, nextZ, random, startX, startZ, spread, depth + 1);
        }
        if (!branched) world.setBlock(x, top, z, EndBlocks.chorusFlower, DEAD_AGE, 2);
    }
}
