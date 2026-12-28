package com.marrybye.retromcrenewed.api.info;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.biome.BiomeGenBase;

/** Veins of one ore in one or several dimensions. */
public final class OreDeposit {

    /** How often the veins are at a height between the lowest and the highest one. */
    public enum Shape {
        /** Everywhere the same. */
        EVEN,
        /** Most of them in the middle, fewer towards both ends. */
        PEAK
    }

    private final List<ItemStack> blocks;
    private final int minY;
    private final int maxY;
    private Shape shape = Shape.EVEN;
    private double veins = 1;
    private int size = 1;
    private int[] dimensions = { 0 };
    private Predicate<BiomeGenBase> biomes;
    private String note;

    private OreDeposit(List<ItemStack> blocks, int minY, int maxY) {
        this.blocks = blocks;
        this.minY = minY;
        this.maxY = maxY;
    }

    /** @param maxY the highest place where a vein can begin */
    public static OreDeposit of(ItemStack block, int minY, int maxY) {
        return of(Collections.singletonList(block), minY, maxY);
    }

    public static OreDeposit of(Block block, int minY, int maxY) {
        return of(new ItemStack(block), minY, maxY);
    }

    /** @param blocks the same ore in different kinds of rock */
    public static OreDeposit of(List<ItemStack> blocks, int minY, int maxY) {
        return new OreDeposit(blocks, minY, maxY);
    }

    public OreDeposit shape(Shape shape) {
        this.shape = shape;
        return this;
    }

    /**
     * @param perChunk veins in each chunk on average, less than one for rare ores
     * @param size     blocks in one vein, at most
     */
    public OreDeposit veins(double perChunk, int size) {
        this.veins = perChunk;
        this.size = size;
        return this;
    }

    /** The overworld without this. */
    public OreDeposit dimensions(int... ids) {
        this.dimensions = ids;
        return this;
    }

    /** All biomes without this. */
    public OreDeposit biomes(Predicate<BiomeGenBase> biomes) {
        this.biomes = biomes;
        return this;
    }

    /** @param key key of a text about these veins in the language files */
    public OreDeposit note(String key) {
        this.note = key;
        return this;
    }

    /** The same veins of another block. */
    public OreDeposit withBlocks(List<ItemStack> blocks) {
        OreDeposit copy = new OreDeposit(blocks, this.minY, this.maxY).shape(this.shape)
            .veins(this.veins, this.size)
            .dimensions(this.dimensions)
            .biomes(this.biomes);
        copy.note = this.note;
        return copy;
    }

    public List<ItemStack> getBlocks() {
        return this.blocks;
    }

    public int getMinY() {
        return this.minY;
    }

    public int getMaxY() {
        return this.maxY;
    }

    public Shape getShape() {
        return this.shape;
    }

    public double getVeins() {
        return this.veins;
    }

    public int getSize() {
        return this.size;
    }

    public int[] getDimensions() {
        return this.dimensions;
    }

    /** Null for all biomes. */
    public Predicate<BiomeGenBase> getBiomes() {
        return this.biomes;
    }

    /** Null without one. */
    public String getNote() {
        return this.note;
    }

    /** How many veins begin at this height, as a part of those at the best one: from 0 to 1. */
    public double getShare(int y) {
        if (y < this.minY || y > this.maxY) return 0;
        if (this.shape == Shape.EVEN) return 1;
        double middle = (this.minY + this.maxY) / 2.0D;
        double reach = (this.maxY - this.minY) / 2.0D + 1;
        return 1 - Math.abs(y - middle) / reach;
    }

    @Override
    public String toString() {
        return this.blocks + " " + this.minY + ".." + this.maxY + " in " + Arrays.toString(this.dimensions);
    }
}
