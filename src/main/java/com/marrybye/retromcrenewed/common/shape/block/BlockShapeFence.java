package com.marrybye.retromcrenewed.common.shape.block;

import net.minecraft.block.BlockFence;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

public class BlockShapeFence extends BlockFence implements IShapeBlock {

    private final ShapeKind kind;

    public BlockShapeFence(ShapeKind kind) {
        super("planks", kind.material);
        this.kind = kind;
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return Shape.FENCE;
    }
}
