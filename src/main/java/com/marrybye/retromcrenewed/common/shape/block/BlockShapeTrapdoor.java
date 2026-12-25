package com.marrybye.retromcrenewed.common.shape.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

/** Needs no block to hold on to, as in 26.4. */
public class BlockShapeTrapdoor extends BlockTrapDoor implements IShapeBlock {

    private final ShapeKind kind;

    public BlockShapeTrapdoor(ShapeKind kind) {
        super(kind.material);
        this.kind = kind;
        this.disableStats();
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return Shape.TRAPDOOR;
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, int x, int y, int z, int side) {
        return true;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return side > 1 ? super.onBlockPlaced(world, x, y, z, side, hitX, hitY, hitZ, meta)
            : FreeTrapdoor.getMeta(side);
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        FreeTrapdoor.turnToPlayer(world, x, y, z, placer);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        FreeTrapdoor.update(this, world, x, y, z, neighbor);
    }
}
