package com.marrybye.retromcrenewed.common.block;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Direction;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;

/** The front of a block in the two lower bits of its metadata: north, south, west and east. */
public final class HorizontalFacing {

    /** Turns of a model whose front is in the north, for {@link IPlacedModel#getModelRotation}. */
    private static final int[] ROTATIONS = { 0, 2 << 2, 3 << 2, 1 << 2 };

    private HorizontalFacing() {}

    public static int getSide(int meta) {
        return (meta & 3) + 2;
    }

    public static int getRotation(int meta) {
        return ROTATIONS[meta & 3];
    }

    /** The metadata of a block that faces where the entity looks. */
    public static int getLooking(EntityLivingBase entity) {
        return Direction.directionToFacing[MathHelper.floor_double(entity.rotationYaw / 90 + 0.5D) & 3] - 2;
    }

    public static int getOpposite(int meta) {
        return Facing.oppositeSide[getSide(meta)] - 2;
    }

    /** {@code SelectableSlotContainer.getHitSlot} of 26.4, or -1 if another side than the front was hit. */
    public static int getHitSlot(int meta, int side, float hitX, float hitY, float hitZ, int columns, int rows) {
        if (side != getSide(meta)) return -1;
        float across = switch (side) {
            case 2 -> 1 - hitX;
            case 3 -> hitX;
            case 4 -> hitZ;
            default -> 1 - hitZ;
        };
        return getSection(across, columns) + getSection(1 - hitY, rows) * columns;
    }

    private static int getSection(float place, int sections) {
        return MathHelper.clamp_int((int) (place * sections), 0, sections - 1);
    }
}
