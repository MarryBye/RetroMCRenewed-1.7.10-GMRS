package com.marrybye.retromcrenewed.modules.village.world;

import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.world.structure.Orientation;

/** Jigsaw block of a template: the place where another template of a pool can be attached. */
public final class Jigsaw {

    private static final int UP = 4;
    private static final int DOWN = 5;
    private static final String EMPTY = "minecraft:empty";

    public final int x;
    public final int y;
    public final int z;
    /** Horizontal direction as in {@link Orientation}, or {@link #UP} or {@link #DOWN}. */
    private final int front;
    private final int top;
    public final String name;
    public final String target;
    public final String pool;
    private final boolean rollable;
    public final int placementPriority;
    public final int selectionPriority;
    /** Block that takes the place of the jigsaw block. */
    public final TemplateBlock finalState;

    Jigsaw(int x, int y, int z, TemplateBlock block, NBTTagCompound tag) {
        this.x = x;
        this.y = y;
        this.z = z;
        String orientation = block.getProperty("orientation");
        int split = orientation.indexOf('_');
        this.front = getDirection(orientation.substring(0, split));
        this.top = getDirection(orientation.substring(split + 1));
        this.name = getString(tag, "name");
        this.target = getString(tag, "target");
        this.pool = getString(tag, "pool");
        this.rollable = tag.hasKey("joint") ? "rollable".equals(tag.getString("joint")) : this.front >= UP;
        this.placementPriority = tag.getInteger("placement_priority");
        this.selectionPriority = tag.getInteger("selection_priority");
        this.finalState = TemplateBlock
            .parse(tag.hasKey("final_state") ? tag.getString("final_state") : "minecraft:air");
    }

    private Jigsaw(Jigsaw base, int x, int y, int z, int rotation) {
        this.x = x + Orientation.transformX(base.x, base.z, Orientation.MIRROR_NONE, rotation);
        this.y = y + base.y;
        this.z = z + Orientation.transformZ(base.x, base.z, Orientation.MIRROR_NONE, rotation);
        this.front = turn(base.front, rotation);
        this.top = turn(base.top, rotation);
        this.name = base.name;
        this.target = base.target;
        this.pool = base.pool;
        this.rollable = base.rollable;
        this.placementPriority = base.placementPriority;
        this.selectionPriority = base.selectionPriority;
        this.finalState = base.finalState;
    }

    /** The only connection of trees, hay piles and other features. */
    private Jigsaw() {
        this.x = 0;
        this.y = 0;
        this.z = 0;
        this.front = DOWN;
        this.top = Orientation.SOUTH;
        // Fits to every other one.
        this.name = null;
        this.target = EMPTY;
        this.pool = EMPTY;
        this.rollable = true;
        this.placementPriority = 0;
        this.selectionPriority = 0;
        this.finalState = TemplateBlock.parse("minecraft:air");
    }

    public static final Jigsaw FEATURE = new Jigsaw();

    private static String getString(NBTTagCompound tag, String key) {
        String value = tag.getString(key);
        return value.isEmpty() ? EMPTY : value;
    }

    private static int getDirection(String name) {
        return "up".equals(name) ? UP : "down".equals(name) ? DOWN : Orientation.byName(name);
    }

    private static int turn(int direction, int rotation) {
        return direction >= UP ? direction : direction + rotation & 3;
    }

    /** The jigsaw block of a template that is placed at a position. */
    public Jigsaw place(int x, int y, int z, int rotation) {
        return new Jigsaw(this, x, y, z, rotation);
    }

    public int stepX() {
        return this.front >= UP ? 0 : Orientation.stepX(this.front);
    }

    public int stepY() {
        return this.front == UP ? 1 : this.front == DOWN ? -1 : 0;
    }

    public int stepZ() {
        return this.front >= UP ? 0 : Orientation.stepZ(this.front);
    }

    /** Horizontal direction the block faces, or -1. */
    public int getHorizontalFront() {
        return this.front >= UP ? -1 : this.front;
    }

    public boolean canAttach(Jigsaw other) {
        boolean opposite = this.front >= UP ? other.front == UP + DOWN - this.front
            : other.front == Orientation.opposite(this.front);
        return opposite && (this.rollable || this.top == other.top)
            && (other.name == null || this.target.equals(other.name));
    }
}
