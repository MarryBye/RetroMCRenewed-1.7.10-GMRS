package com.marrybye.retromcrenewed.common.shape;

/** What can be made of a {@link ShapeMaterial}. The names are the endings of 26.4. */
public enum Shape {

    /** Only for materials with a {@link ShapePattern}; the others have a full block already. */
    CUBE("", 0),
    STAIRS("_stairs", 0),
    SLAB("_slab", 0),
    DOUBLE_SLAB("_double_slab", 0),
    WALL("_wall", 0),
    FENCE("_fence", 0),
    FENCE_GATE("_fence_gate", 0),
    DOOR("_door", 3),
    TRAPDOOR("_trapdoor", 3),
    BUTTON("_button", 0.5F),
    PRESSURE_PLATE("_pressure_plate", 0.5F),
    SIGN("_sign", 1),
    WALL_SIGN("_wall_sign", 1),
    /** Under a block or on a wall. */
    HANGING_SIGN("_hanging_sign", 1);

    public final String suffix;
    /** 0 for that of the full block. */
    final float hardness;

    Shape(String suffix, float hardness) {
        this.suffix = suffix;
        this.hardness = hardness;
    }

    boolean fits(ShapeKind kind) {
        return switch (this) {
            case WALL -> kind == ShapeKind.STONE;
            case FENCE, FENCE_GATE, DOOR, TRAPDOOR, SIGN, WALL_SIGN, HANGING_SIGN -> kind.isWooden();
            case STAIRS, SLAB, DOUBLE_SLAB -> true;
            default -> kind != ShapeKind.WOOL;
        };
    }

    /** The shape whose item places this one. */
    public Shape getItemShape() {
        return this == DOUBLE_SLAB ? SLAB : this == WALL_SIGN ? SIGN : this;
    }

    /** Doors and signs are items without a block, as in 1.7.10. */
    boolean hasBlockItem() {
        return this == getItemShape() && this != DOOR && this != SIGN && this != HANGING_SIGN;
    }

    boolean burns() {
        return switch (this) {
            case CUBE, STAIRS, SLAB, DOUBLE_SLAB, FENCE, FENCE_GATE -> true;
            default -> false;
        };
    }
}
