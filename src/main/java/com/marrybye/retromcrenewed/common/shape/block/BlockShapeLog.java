package com.marrybye.retromcrenewed.common.shape.block;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;

/** A log without its bark. The metadata is the axis, as in logs. */
public class BlockShapeLog extends Block implements IShapeBlock {

    public static final int AXIS = 12;
    private static final int AXIS_X = 4;
    private static final int AXIS_Z = 8;
    private static final int LOG_RENDER_TYPE = 31;

    private final ShapeKind kind;

    public BlockShapeLog(ShapeKind kind) {
        super(kind.material);
        this.kind = kind;
    }

    @Override
    public ShapeKind getKind() {
        return this.kind;
    }

    @Override
    public Shape getShape() {
        return Shape.STRIPPED_LOG;
    }

    /** Whether the side shows the rings. */
    public static boolean isEnd(int side, int meta) {
        return switch (meta & AXIS) {
            case AXIS_X -> side > 3;
            case AXIS_Z -> side == 2 || side == 3;
            default -> side < 2;
        };
    }

    @Override
    public int getRenderType() {
        return LOG_RENDER_TYPE;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return side < 2 ? 0 : side < 4 ? AXIS_Z : AXIS_X;
    }

    @Override
    public boolean isWood(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public boolean canSustainLeaves(IBlockAccess world, int x, int y, int z) {
        return true;
    }
}
