package com.marrybye.retromcrenewed.common.shape.block;

import net.minecraft.block.BlockStairs;
import net.minecraft.init.Blocks;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

public class BlockShapeStairs extends BlockStairs implements IShapeBlock {

    private final ShapeKind kind;

    public BlockShapeStairs(ShapeKind kind) {
        super(kind == ShapeKind.WOOL ? Blocks.wool : kind.isWooden() ? Blocks.planks : Blocks.stone, 0);
        this.kind = kind;
        this.useNeighborBrightness = true;
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return Shape.STAIRS;
    }
}
