package com.marrybye.retromcrenewed.modules.end.block;

import java.util.List;
import java.util.Random;
import java.util.function.ObjIntConsumer;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.common.block.IPlacedModel;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.end.EndBlocks;

/** ChorusPlantBlock of 26.4. The connections are looked up, they are not saved. */
public class BlockChorusPlant extends BlockPlacedModel {

    private static final float FROM = 3F / 16;
    private static final float TO = 13F / 16;
    /** The closed sides by their weights in the blockstate file. */
    private static final String[] CLOSED = { "chorus_plant_noside", "chorus_plant_noside", "chorus_plant_noside1",
        "chorus_plant_noside2", "chorus_plant_noside3" };
    /** Rotations of the blockstate file for the sides of ForgeDirection. */
    private static final int[] ROTATIONS = { 1, 3, 0, 8, 12, 4 };

    public BlockChorusPlant() {
        super(Material.plants, "chorus_plant", null);
        this.setHardness(0.4F);
        this.setHarvestLevel("axe", 0);
        this.setStepSound(soundTypeWood);
        ModernBlocks.setup(this, "chorus_plant", CreativeTabs.tabDecorations);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return "chorus_plant";
    }

    @Override
    public void forEachModel(IBlockAccess world, int x, int y, int z, int meta, ObjIntConsumer<String> models) {
        long seed = IPlacedModel.offsetSeed(x + y * 31, z);
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            int index = side.ordinal();
            boolean open = this.connects(world, x, y, z, side);
            String model = open ? "chorus_plant_side" : CLOSED[(int) ((seed >> index * 4 & 255) % CLOSED.length)];
            models.accept(model, ROTATIONS[index]);
        }
    }

    private boolean connects(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        Block block = world.getBlock(x + side.offsetX, y + side.offsetY, z + side.offsetZ);
        return block == this || block == EndBlocks.chorusFlower
            || side == ForgeDirection.DOWN && block == Blocks.end_stone;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        this.setBlockBounds(
            this.connects(world, x, y, z, ForgeDirection.WEST) ? 0 : FROM,
            this.connects(world, x, y, z, ForgeDirection.DOWN) ? 0 : FROM,
            this.connects(world, x, y, z, ForgeDirection.NORTH) ? 0 : FROM,
            this.connects(world, x, y, z, ForgeDirection.EAST) ? 1 : TO,
            this.connects(world, x, y, z, ForgeDirection.UP) ? 1 : TO,
            this.connects(world, x, y, z, ForgeDirection.SOUTH) ? 1 : TO);
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list,
        Entity entity) {
        add(world, x, y, z, mask, list, FROM, FROM, FROM, TO, TO, TO);
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (this.connects(world, x, y, z, side)) add(
                world,
                x,
                y,
                z,
                mask,
                list,
                from(side.offsetX),
                from(side.offsetY),
                from(side.offsetZ),
                to(side.offsetX),
                to(side.offsetY),
                to(side.offsetZ));
        }
    }

    private static double from(int offset) {
        return offset == 0 ? FROM : offset < 0 ? 0 : TO;
    }

    private static double to(int offset) {
        return offset == 0 ? TO : offset < 0 ? FROM : 1;
    }

    private static void add(World world, int x, int y, int z, AxisAlignedBB mask, List<AxisAlignedBB> list,
        double fromX, double fromY, double fromZ, double toX, double toY, double toZ) {
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x + fromX, y + fromY, z + fromZ, x + toX, y + toY, z + toZ);
        if (mask.intersectsWith(box)) list.add(box);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return AxisAlignedBB
            .getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        boolean between = !world.isAirBlock(x, y + 1, z) && !world.isAirBlock(x, y - 1, z);
        for (int i = 2; i < 6; i++) {
            ForgeDirection side = ForgeDirection.getOrientation(i);
            if (world.getBlock(x + side.offsetX, y, z + side.offsetZ) != this) continue;
            if (between) return false;
            if (this.supports(world.getBlock(x + side.offsetX, y - 1, z + side.offsetZ))) return true;
        }
        return this.supports(world.getBlock(x, y - 1, z));
    }

    private boolean supports(Block below) {
        return below == this || below == Blocks.end_stone;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!this.canBlockStay(world, x, y, z)) world.scheduleBlockUpdate(x, y, z, this, 1);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (!this.canBlockStay(world, x, y, z)) world.func_147480_a(x, y, z, true);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return EndBlocks.chorusFruit;
    }

    @Override
    public int quantityDropped(Random random) {
        return random.nextInt(2);
    }
}
