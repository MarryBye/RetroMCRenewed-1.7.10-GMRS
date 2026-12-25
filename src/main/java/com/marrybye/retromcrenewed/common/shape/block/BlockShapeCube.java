package com.marrybye.retromcrenewed.common.shape.block;

import net.minecraft.block.Block;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

public class BlockShapeCube extends Block implements IShapeBlock {

    private final ShapeKind kind;

    public BlockShapeCube(ShapeKind kind) {
        super(kind.material);
        this.kind = kind;
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return Shape.CUBE;
    }
}
