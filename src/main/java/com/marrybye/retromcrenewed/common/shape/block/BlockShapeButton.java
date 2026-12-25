package com.marrybye.retromcrenewed.common.shape.block;

import net.minecraft.block.BlockButton;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

public class BlockShapeButton extends BlockButton implements IShapeBlock {

    private final ShapeKind kind;

    public BlockShapeButton(ShapeKind kind) {
        super(kind.isWooden());
        this.kind = kind;
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return Shape.BUTTON;
    }
}
