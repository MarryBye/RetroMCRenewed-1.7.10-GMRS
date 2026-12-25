package com.marrybye.retromcrenewed.common.shape.block;

import java.util.Random;

import net.minecraft.block.BlockSign;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;
import com.marrybye.retromcrenewed.common.shape.TileEntityShapeSign;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The renderer of the tile entity draws the board and the text. */
public class BlockShapeSign extends BlockSign implements IShapeBlock {

    private final ShapeKind kind;
    private final boolean standing;

    public BlockShapeSign(ShapeKind kind, boolean standing) {
        super(TileEntityShapeSign.class, standing);
        this.kind = kind;
        this.standing = standing;
        this.disableStats();
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return this.standing ? Shape.SIGN : Shape.WALL_SIGN;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return ShapeBlocks.getItem(this.kind, Shape.SIGN);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return ShapeBlocks.getItem(this.kind, Shape.SIGN);
    }
}
