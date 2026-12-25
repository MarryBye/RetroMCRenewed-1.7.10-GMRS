package com.marrybye.retromcrenewed.common.shape.block;

import net.minecraft.block.BlockFenceGate;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

public class BlockShapeFenceGate extends BlockFenceGate implements IShapeBlock {

    private final ShapeKind kind;

    public BlockShapeFenceGate(ShapeKind kind) {
        this.kind = kind;
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return Shape.FENCE_GATE;
    }
}
