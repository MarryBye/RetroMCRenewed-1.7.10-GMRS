package com.marrybye.retromcrenewed.common.shape;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.block.BlockCubes;

/** A stone or wood that shapes are made of: a full block of the game, or such a block with a pattern. */
public final class ShapeMaterial {

    private static final int PATTERN_SHIFT = 11;
    static final int MAX_MATERIALS = 1 << PATTERN_SHIFT;

    /** Own materials: the beginning of the names of 26.4. Others: {@code modid:block/metadata}. */
    public final String name;
    public final ShapeKind kind;
    /** The full block. That of a pattern is {@link Shape#CUBE}. */
    private final Block block;
    private final int meta;
    /** The material without the pattern, or this one. */
    public final ShapeMaterial origin;
    /** Null for the material as it is. */
    public final ShapePattern pattern;
    private final Set<Shape> shapes = EnumSet.noneOf(Shape.class);
    private final Map<ShapePattern, ShapeMaterial> patterns = new EnumMap<>(ShapePattern.class);
    /** What the mod of the block has itself. The value can be null. */
    private final Map<Shape, ItemStack> originals = new EnumMap<>(Shape.class);
    private int number;

    ShapeMaterial(String name, Block block, int meta, int number) {
        this.name = name;
        this.kind = ShapeKind.of(block);
        this.block = block;
        this.meta = meta;
        this.origin = this;
        this.pattern = null;
        this.number = number;
    }

    private ShapeMaterial(ShapeMaterial origin, ShapePattern pattern) {
        this.name = origin.name;
        this.kind = origin.kind;
        this.block = origin.block;
        this.meta = origin.meta;
        this.origin = origin;
        this.pattern = pattern;
    }

    /** The damage of items made of this. */
    public int getNumber() {
        return this.pattern == null ? this.number : this.pattern.getNumber() << PATTERN_SHIFT | this.origin.number;
    }

    void setNumber(int number) {
        this.number = number;
    }

    /** Whether it is a block of another mod that nobody has listed. */
    public boolean isForeign() {
        return this.number >= ShapeMaterials.FIRST_FOREIGN || this.origin != this && this.origin.isForeign();
    }

    /** The name in saved tile entities. */
    public String getId() {
        return this.pattern == null ? this.name : this.name + "#" + this.pattern.id;
    }

    /** The name of 26.4 for a shape of an own material. */
    public String getName(Shape shape) {
        return (this.pattern == null ? this.name : this.pattern.nameOf(this.name, shape != Shape.CUBE)) + shape.suffix;
    }

    public ShapeMaterial with(ShapePattern pattern) {
        ShapeMaterial result = this.origin.patterns.get(pattern);
        if (result == null) {
            result = new ShapeMaterial(this.origin, pattern);
            this.origin.patterns.put(pattern, result);
        }
        return result;
    }

    /** Which patterns were made with {@link #with}. */
    public Iterable<ShapeMaterial> getPatterns() {
        return this.patterns.values();
    }

    public ShapeMaterial add(Shape... added) {
        for (Shape shape : added) {
            if (!shape.fits(this.kind)) throw new IllegalArgumentException(this.name + shape.suffix);
            this.shapes.add(shape);
        }
        return this;
    }

    /** Another mod has this shape itself. Ours is not made any more, but stays as it is where it was placed. */
    public void replace(Shape shape, ItemStack original) {
        this.originals.put(shape.getItemShape(), original);
    }

    /** The item of the other mod for a shape, or null. */
    public ItemStack getOriginal(Shape shape, int count) {
        ItemStack original = this.originals.get(shape.getItemShape());
        return original == null ? null : new ItemStack(original.getItem(), count, original.getItemDamage());
    }

    /** Whether this shape is made. */
    public boolean has(Shape shape) {
        return this.isDrawn(shape) && !this.originals.containsKey(shape.getItemShape());
    }

    /** Whether this shape can be in a world. */
    public boolean isDrawn(Shape shape) {
        return this.shapes.contains(shape.getItemShape());
    }

    /** The block of the game that this is made of, without the pattern. */
    public Block getBlock() {
        return this.block;
    }

    public int getMeta() {
        return this.meta;
    }

    /** The full block as an item. */
    public ItemStack getFull(int count) {
        return this.pattern == null ? new ItemStack(this.block, count, this.meta) : getStack(Shape.CUBE, count);
    }

    public ItemStack getStack(Shape shape, int count) {
        return new ItemStack(ShapeBlocks.getItem(this.kind, shape.getItemShape()), count, getNumber());
    }

    public Block.SoundType getSound() {
        return BlockCubes.getSound(this.block, this.meta);
    }

    float getHardness(Shape shape) {
        if (shape.hardness > 0) return shape.hardness;
        if (this.block instanceof BlockCubes cubes) return cubes.getHardness(this.meta);
        try {
            return this.block.getBlockHardness(null, 0, 0, 0);
        } catch (RuntimeException e) {
            // Blocks of others can ask the world.
            return this.kind.isWooden() ? 2 : 1.5F;
        }
    }

    float getResistance() {
        return this.block instanceof BlockCubes cubes ? cubes.getResistance(this.meta)
            : this.block.getExplosionResistance(null);
    }

}
