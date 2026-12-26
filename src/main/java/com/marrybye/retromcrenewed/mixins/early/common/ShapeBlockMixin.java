package com.marrybye.retromcrenewed.mixins.early.common;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;

import com.marrybye.retromcrenewed.common.block.BrokenTiles;
import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeButton;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeCube;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeDoor;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeFence;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeFenceGate;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeLog;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapePressurePlate;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeSign;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeSlab;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeStairs;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeTrapdoor;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeWall;

/** What our blocks with a material in the tile entity share, although they extend different blocks of 1.7.10. */
@Mixin({ BlockShapeButton.class, BlockShapeCube.class, BlockShapeDoor.class, BlockShapeFence.class,
    BlockShapeFenceGate.class, BlockShapeLog.class, BlockShapePressurePlate.class, BlockShapeSign.class,
    BlockShapeSlab.class, BlockShapeStairs.class, BlockShapeTrapdoor.class, BlockShapeWall.class })
public abstract class ShapeBlockMixin extends Block implements IShapeBlock {

    private ShapeBlockMixin() {
        super(null);
    }

    /** Buttons have a material of their own, which pistons break. */
    @Override
    public Material getMaterial() {
        return getShape() == Shape.BUTTON ? super.getMaterial() : getKind().material;
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return ShapeBlocks.createTile(getShape());
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BrokenTiles.remember(world, x, y, z);
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        return ShapeBlocks.getDrops(getShape(), world, x, y, z, meta);
    }

    @Override
    public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int meta) {
        return false;
    }

    @Override
    @Deprecated
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        return ShapeBlocks.getPicked(getShape(), world, x, y, z);
    }

    @Override
    public float getBlockHardness(World world, int x, int y, int z) {
        // Items ask without a world.
        return world == null ? super.getBlockHardness(null, x, y, z)
            : ShapeBlocks.getHardness(getShape(), world, x, y, z);
    }

    @Override
    public float getExplosionResistance(Entity entity, World world, int x, int y, int z, double explosionX,
        double explosionY, double explosionZ) {
        return ShapeBlocks.getResistance(world, x, y, z);
    }

    @Override
    public int getFlammability(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        return ShapeBlocks.getFlammability(getKind(), getShape());
    }

    @Override
    public int getFireSpreadSpeed(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        return ShapeBlocks.getFireSpread(getKind(), getShape());
    }
}
