package com.marrybye.retromcrenewed.common.world.structure;

/** Horizontal directions and quarter turns of structure templates. Rotations count clockwise quarter turns. */
public final class Orientation {

    public static final int SOUTH = 0;
    public static final int WEST = 1;
    public static final int NORTH = 2;
    public static final int EAST = 3;
    /** All directions in the order in which vanilla iterates them. */
    public static final int[] HORIZONTAL = { NORTH, EAST, SOUTH, WEST };

    public static final int MIRROR_NONE = 0;
    public static final int MIRROR_LEFT_RIGHT = 1;
    public static final int MIRROR_FRONT_BACK = 2;

    private static final int[] STEP_X = { 0, -1, 0, 1 };
    private static final int[] STEP_Z = { 1, 0, -1, 0 };

    private Orientation() {}

    public static int stepX(int direction) {
        return STEP_X[direction];
    }

    public static int stepZ(int direction) {
        return STEP_Z[direction];
    }

    public static int clockwise(int direction) {
        return direction + 1 & 3;
    }

    public static int counterClockwise(int direction) {
        return direction + 3 & 3;
    }

    public static int opposite(int direction) {
        return direction + 2 & 3;
    }

    /** Direction by its name in block states, or -1. */
    public static int byName(String name) {
        switch (name) {
            case "south":
                return SOUTH;
            case "west":
                return WEST;
            case "north":
                return NORTH;
            case "east":
                return EAST;
            default:
                return -1;
        }
    }

    /** Applies a mirror and then a rotation to a direction. */
    public static int transform(int direction, int mirror, int rotation) {
        boolean flip = mirror == MIRROR_LEFT_RIGHT && (direction & 1) == 0
            || mirror == MIRROR_FRONT_BACK && (direction & 1) == 1;
        return (flip ? opposite(direction) : direction) + rotation & 3;
    }

    /** X of a template position after mirroring and rotating around the template origin. */
    public static int transformX(int x, int z, int mirror, int rotation) {
        int mirroredX = mirror == MIRROR_FRONT_BACK ? -x : x;
        int mirroredZ = mirror == MIRROR_LEFT_RIGHT ? -z : z;
        switch (rotation) {
            case 1:
                return -mirroredZ;
            case 2:
                return -mirroredX;
            case 3:
                return mirroredZ;
            default:
                return mirroredX;
        }
    }

    /** Z of a template position after mirroring and rotating around the template origin. */
    public static int transformZ(int x, int z, int mirror, int rotation) {
        int mirroredX = mirror == MIRROR_FRONT_BACK ? -x : x;
        int mirroredZ = mirror == MIRROR_LEFT_RIGHT ? -z : z;
        switch (rotation) {
            case 1:
                return mirroredX;
            case 2:
                return -mirroredZ;
            case 3:
                return -mirroredX;
            default:
                return mirroredZ;
        }
    }
}
