package com.marrybye.retromcrenewed.modules.pale.block;

import java.util.ArrayList;
import java.util.function.ObjIntConsumer;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.common.block.BrokenTiles;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

/** Resin on up to six sides of a place: MultifaceBlock of 26.4. */
public class BlockResinClump extends BlockPlacedModel implements ITileEntityProvider {

    private static final float PIXEL = 1 / 16F;
    /** Turns of the model, which is on the north side, by side. */
    private static final int[] ROTATIONS = { 1, 3, 0, 2 << 2, 3 << 2, 1 << 2 };

    public BlockResinClump() {
        super(Material.circuits, "resin_clump", "resin_clump");
        this.setStepSound(new ModernSound("resin"));
        ModernBlocks.setup(this, "resin_clump", CreativeTabs.tabMaterials);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityResinClump();
    }

    private static int getFaces(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityResinClump resin ? resin.getFaces() : 0;
    }

    /** Puts resin on a side of a place that is free or has some already. @return whether there was room */
    public boolean addFace(World world, int x, int y, int z, ForgeDirection side) {
        if (!BlockPaleCarpet.isSupport(world, x, y, z, side)) return false;
        Block there = world.getBlock(x, y, z);
        if (there != this) {
            if (!there.isReplaceable(world, x, y, z) || there.getMaterial()
                .isLiquid()) return false;
            world.setBlock(x, y, z, this, 0, 3);
        }
        if (!(world.getTileEntity(x, y, z) instanceof TileEntityResinClump resin) || resin.has(side)) return false;
        resin.setFaces(resin.getFaces() | 1 << side.ordinal());
        return true;
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return "resin_clump";
    }

    @Override
    public void forEachModel(IBlockAccess world, int x, int y, int z, int meta, ObjIntConsumer<String> models) {
        int faces = getFaces(world, x, y, z);
        for (int side = 0; side < ROTATIONS.length; side++)
            if ((faces >> side & 1) != 0) models.accept("resin_clump", ROTATIONS[side]);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int faces = getFaces(world, x, y, z);
        float[] from = new float[3];
        float[] to = new float[3];
        // By axis: Y, Z, X as the sides are numbered. Resin on another axis fills the whole length.
        for (int axis = 0; axis < 3; axis++) {
            boolean isOther = (faces & ~(3 << 2 * axis)) != 0;
            from[axis] = isOther || (faces >> 2 * axis & 1) != 0 ? 0 : 1 - PIXEL;
            to[axis] = isOther || (faces >> 2 * axis & 2) != 0 ? 1 : PIXEL;
        }
        if (faces == 0) this.setBlockBounds(0, 0, 0, 1, 1, 1);
        else this.setBlockBounds(from[2], from[0], from[1], to[2], to[0], to[1]);
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (world.isRemote || !(world.getTileEntity(x, y, z) instanceof TileEntityResinClump resin)) return;
        int faces = resin.getFaces();
        // The block is set before its first side.
        if (faces == 0) return;
        int left = 0;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS)
            if (resin.has(side) && BlockPaleCarpet.isSupport(world, x, y, z, side)) left |= 1 << side.ordinal();
        if (left == faces) return;
        if (left != 0) resin.setFaces(left);
        else {
            this.dropBlockAsItem(world, x, y, z, 0, 0);
            world.setBlockToAir(x, y, z);
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BrokenTiles.remember(world, x, y, z);
        super.breakBlock(world, x, y, z, block, meta);
        world.removeTileEntity(x, y, z);
    }

    /** One for each side. */
    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        int count = BrokenTiles.find(world, x, y, z) instanceof TileEntityResinClump resin
            ? Integer.bitCount(resin.getFaces())
            : 0;
        if (count > 0) drops.add(new ItemStack(this, count));
        return drops;
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }
}
