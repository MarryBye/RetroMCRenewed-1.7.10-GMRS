package com.marrybye.retromcrenewed.common.registry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;

/**
 * Names of blocks and items that had an id of their own and are now a metadata or a material of another one. Worlds
 * from
 * that time are converted with this table and commands understand the names. Every block that is merged has to be
 * added.
 */
public final class MergedBlocks {

    /** Where a block went, by its old metadata. */
    public static final class Target {

        public final Block block;
        /** Null if the block has no item. */
        public final Item item;
        private final IntUnaryOperator meta;
        private final IntUnaryOperator damage;
        private final ShapeMaterial[] materials;
        /** The tile entity that knows what the block was, or null. */
        private String tile;
        private int color;

        Target(Block block, Item item, IntUnaryOperator meta, IntUnaryOperator damage, ShapeMaterial... materials) {
            this.block = block;
            this.item = item;
            this.meta = meta;
            this.damage = damage;
            this.materials = materials;
        }

        public int getMeta(int old) {
            return this.meta.applyAsInt(old);
        }

        public int getDamage(int old) {
            return this.damage.applyAsInt(old);
        }

        /** Id of the tile entity that the block needs now, or null. */
        public String getTile() {
            return this.materials.length > 0 ? RetroMCRenewed.MODID + ":" + ShapeBlocks.TILE : this.tile;
        }

        /** Tells the tile entity what the block was. */
        public void write(NBTTagCompound tile, int old) {
            if (this.materials.length > 0) tile.setString(
                "Material",
                this.getMaterial(old)
                    .getId());
            else tile.setByte("Color", (byte) this.color);
        }

        /** Null if the block is no shape. */
        public ShapeMaterial getMaterial(int old) {
            return this.materials.length == 0 ? null
                : this.materials[this.materials.length == 1 ? 0 : (old & 7) % this.materials.length];
        }
    }

    private static final Map<String, Target> BLOCKS = new HashMap<>();
    private static final Map<String, Target> ITEMS = new HashMap<>();

    private MergedBlocks() {}

    /** The place of a block, by its name without the domain, or null. */
    public static Target findBlock(String name) {
        return BLOCKS.get(name);
    }

    /** The same for an item. */
    public static Target findItem(String name) {
        return ITEMS.get(name);
    }

    /** All names with the domain, for the suggestions of commands. */
    public static List<String> getNames(boolean ofBlocks) {
        List<String> names = new ArrayList<>();
        for (String name : (ofBlocks ? BLOCKS : ITEMS).keySet()) names.add(RetroMCRenewed.MODID + ":" + name);
        return names;
    }

    /** One of the blocks that share an id; {@code bits} are the lower bits of the metadata that it keeps. */
    public static void add(String name, Block block, int meta, int bits) {
        put(name, name, new Target(block, Item.getItemFromBlock(block), old -> meta | old & bits, old -> meta));
    }

    /** A block whose colour is now in a tile entity and in the damage of the item. */
    public static void addColored(String name, String itemName, Block block, Item item, String tile, int color) {
        Target target = new Target(block, item, IntUnaryOperator.identity(), old -> color);
        target.tile = tile;
        target.color = color;
        put(name, itemName, target);
    }

    /** A shape that had a block of its own. */
    public static void add(ShapeMaterial material, Shape shape) {
        String name = material.getName(shape);
        // Doors and signs were placed by items with another name.
        String item = shape == Shape.DOOR || shape == Shape.SIGN ? "item_" + name : name;
        add(name, item, shape, material);
    }

    /** Slabs and walls of several materials, with the material in the lower three bits. */
    public static void add(String name, String item, Shape shape, ShapeMaterial... materials) {
        boolean isMixed = materials.length > 1;
        int kept = !isMixed ? 15 : shape == Shape.SLAB ? 8 : 0;
        put(
            name,
            item,
            new Target(
                ShapeBlocks.getBlock(materials[0].kind, shape),
                ShapeBlocks.getItem(materials[0].kind, shape.getItemShape()),
                old -> old & kept,
                old -> materials[isMixed ? (old & 7) % materials.length : 0].getNumber(),
                materials));
    }

    /** An item without a block that shares its id now. */
    public static void addItem(String name, Item item, int damage) {
        ITEMS.put(name, new Target(null, item, IntUnaryOperator.identity(), old -> damage));
    }

    private static void put(String name, String item, Target target) {
        BLOCKS.put(name, target);
        if (target.item == null) return;
        ITEMS.put(item, target);
        ITEMS.putIfAbsent(name, target);
    }
}
