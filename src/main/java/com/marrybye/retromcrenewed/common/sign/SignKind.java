package com.marrybye.retromcrenewed.common.sign;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;

/** Where a sign is attached, and the space that its text has: SignBlockEntity and HangingSignBlockEntity of 26.4. */
public enum SignKind {

    STANDING(90, 10),
    WALL(90, 10),
    HANGING(60, 9);

    /** Of wall signs by their metadata, like Direction.toYRot. */
    private static final int[] WALL_ANGLES = { 0, 0, 180, 0, 90, 270, 0, 0 };
    /** Between the middle of the block and that of the board of a wall sign. */
    private static final float WALL_OFFSET = 7.0F / 16;

    public final int lineWidth;
    public final int lineHeight;

    SignKind(int lineWidth, int lineHeight) {
        this.lineWidth = lineWidth;
        this.lineHeight = lineHeight;
    }

    public static SignKind of(Block block) {
        if (block instanceof IShapeBlock shape) {
            return shape.getShape() == Shape.HANGING_SIGN ? HANGING : shape.getShape() == Shape.SIGN ? STANDING : WALL;
        }
        return block == Blocks.standing_sign ? STANDING : WALL;
    }

    /** The direction that the front looks to. */
    public float getAngle(int meta) {
        return this == WALL ? WALL_ANGLES[meta & 7] : meta * 22.5F;
    }

    /** SignBlockEntity.getSlotPlayerIsFacing; the position is relative to the lower corner of the block. */
    public int getSide(int meta, double x, double z) {
        float angle = this.getAngle(meta);
        double middleX = 0.5D;
        double middleZ = 0.5D;
        if (this == WALL) {
            double radians = Math.toRadians(angle);
            middleX += Math.sin(radians) * WALL_OFFSET;
            middleZ -= Math.cos(radians) * WALL_OFFSET;
        }
        float player = (float) Math.toDegrees(Math.atan2(z - middleZ, x - middleX)) - 90.0F;
        return Math.abs(MathHelper.wrapAngleTo180_float(angle - player)) <= 90.0F ? SignData.FRONT : SignData.BACK;
    }
}
