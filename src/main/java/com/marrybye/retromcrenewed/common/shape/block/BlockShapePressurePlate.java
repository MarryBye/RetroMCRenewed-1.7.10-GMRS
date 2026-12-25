package com.marrybye.retromcrenewed.common.shape.block;

import net.minecraft.block.BlockPressurePlate;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

public class BlockShapePressurePlate extends BlockPressurePlate implements IShapeBlock {

    private final ShapeKind kind;

    public BlockShapePressurePlate(ShapeKind kind) {
        super("stone", kind.material, kind.isWooden() ? Sensitivity.everything : Sensitivity.mobs);
        this.kind = kind;
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return Shape.PRESSURE_PLATE;
    }
}
