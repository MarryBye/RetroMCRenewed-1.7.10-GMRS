package com.marrybye.retromcrenewed.api.info;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.biome.BiomeGenBase;

/** One kind of places where a mob appears that the spawn lists of the biomes do not tell. */
public final class MobSpawn {

    private final Class<? extends EntityLivingBase> mob;
    private Predicate<EntityLivingBase> mobs = mob -> true;
    private int dimension;
    private Predicate<BiomeGenBase> biomes;
    private int minGroup = 1;
    private int maxGroup = 1;
    private int minY = -1;
    private int maxY = -1;
    private String place;
    private BooleanSupplier isEnabled = () -> true;

    private MobSpawn(Class<? extends EntityLivingBase> mob) {
        this.mob = mob;
    }

    public static MobSpawn of(Class<? extends EntityLivingBase> mob) {
        return new MobSpawn(mob);
    }

    /** Only some mobs of the class live there, such as one kind of fish. */
    public MobSpawn only(Predicate<EntityLivingBase> mobs) {
        this.mobs = mobs;
        return this;
    }

    /** The overworld without this. */
    public MobSpawn dimension(int id) {
        this.dimension = id;
        return this;
    }

    /** All biomes without this. */
    public MobSpawn biomes(Predicate<BiomeGenBase> biomes) {
        this.biomes = biomes;
        return this;
    }

    public MobSpawn group(int min, int max) {
        this.minGroup = min;
        this.maxGroup = max;
        return this;
    }

    public MobSpawn heights(int min, int max) {
        this.minY = min;
        this.maxY = max;
        return this;
    }

    /** @param key key of a text in the language files: a structure, or what has to be there */
    public MobSpawn place(String key) {
        this.place = key;
        return this;
    }

    /** For mobs that an option turns off. */
    public MobSpawn onlyIf(BooleanSupplier isEnabled) {
        this.isEnabled = isEnabled;
        return this;
    }

    public Class<? extends EntityLivingBase> getMob() {
        return this.mob;
    }

    public boolean isFor(EntityLivingBase mob) {
        return mob.getClass() == this.mob && this.mobs.test(mob);
    }

    public int getDimension() {
        return this.dimension;
    }

    /** Null for all biomes. */
    public Predicate<BiomeGenBase> getBiomes() {
        return this.biomes;
    }

    public int getMinGroup() {
        return this.minGroup;
    }

    public int getMaxGroup() {
        return this.maxGroup;
    }

    /** -1 if the height does not matter. */
    public int getMinY() {
        return this.minY;
    }

    /** -1 if the height does not matter. */
    public int getMaxY() {
        return this.maxY;
    }

    /** Null without one. */
    public String getPlace() {
        return this.place;
    }

    boolean isEnabled() {
        return this.isEnabled.getAsBoolean();
    }
}
