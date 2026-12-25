package com.marrybye.retromcrenewed.common.shape.block;

import net.minecraft.block.BlockWall;
import net.minecraft.init.Blocks;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

public class BlockShapeWall extends BlockWall implements IShapeBlock {

    private final ShapeKind kind;

    public BlockShapeWall(ShapeKind kind) {
        super(Blocks.stone);
        this.kind = kind;
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return Shape.WALL;
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }
}
