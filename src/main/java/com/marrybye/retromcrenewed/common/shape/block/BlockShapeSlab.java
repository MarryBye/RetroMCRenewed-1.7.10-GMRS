package com.marrybye.retromcrenewed.common.shape.block;

import java.util.Random;

import net.minecraft.block.BlockSlab;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockShapeSlab extends BlockSlab implements IShapeBlock {

    private final ShapeKind kind;

    public BlockShapeSlab(ShapeKind kind, boolean isDouble) {
        super(isDouble, kind.material);
        this.kind = kind;
        this.useNeighborBrightness = !isDouble;
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return this.field_150004_a ? Shape.DOUBLE_SLAB : Shape.SLAB;
    }

    @Override
    public String func_150002_b(int meta) {
        return this.getUnlocalizedName();
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(ShapeBlocks.getBlock(this.kind, Shape.SLAB));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return this.getItemDropped(0, null, 0);
    }
}
