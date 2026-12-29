package com.marrybye.retromcrenewed.common.spawn;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * What {@link NaturalSpawner} has to know about mobs besides the lists of the biomes: SpawnPlacements and the spawn
 * costs of 26.4. Mobs without a rule, those of the game and of other mods, are asked themselves as in 1.7.10.
 */
public final class SpawnRules {

    /** SpawnPlacementTypes. */
    public enum Place {

        GROUND,
        WATER,
        LAVA;

        boolean fits(World world, int x, int y, int z) {
            return switch (this) {
                case WATER -> isWater(world, x, y, z) && !world.getBlock(x, y + 1, z)
                    .isNormalCube();
                case LAVA -> world.getBlock(x, y, z)
                    .getMaterial() == Material.lava;
                case GROUND -> true;
            };
        }
    }

    /** Whether a mob may appear at a place that fits it. */
    public interface Check {

        boolean test(World world, int x, int y, int z, Random random);
    }

    static final class Rule {

        final Place place;
        final Check check;

        Rule(Place place, Check check) {
            this.place = place;
            this.check = check;
        }
    }

    /** MobSpawnSettings.MobSpawnCost: how strongly mobs of a biome push others away. */
    static final class Cost {

        final double charge;
        final double budget;

        Cost(double charge, double budget) {
            this.charge = charge;
            this.budget = budget;
        }
    }

    private static final Map<Class<?>, Rule> RULES = new HashMap<>();
    private static final List<OwnCategory> CATEGORIES = new ArrayList<>();
    private static final Map<BiomeGenBase, Map<Class<?>, Cost>> COSTS = new HashMap<>();

    private SpawnRules() {}

    /** The mob appears where this says. Where it is listed is up to the lists of the biomes or a category. */
    public static void add(Class<? extends EntityLiving> mob, Place place, Check check) {
        RULES.put(mob, new Rule(place, check));
    }

    /** Mobs that 1.7.10 has no category for. */
    public static void addCategory(OwnCategory category) {
        CATEGORIES.add(category);
    }

    public static void addCost(BiomeGenBase biome, Class<? extends EntityLiving> mob, double charge, double budget) {
        COSTS.computeIfAbsent(biome, key -> new HashMap<>())
            .put(mob, new Cost(charge, budget));
    }

    static Rule getRule(Class<?> mob) {
        return RULES.get(mob);
    }

    static List<OwnCategory> getCategories() {
        return CATEGORIES;
    }

    static boolean hasCosts() {
        return !COSTS.isEmpty();
    }

    static Cost getCost(BiomeGenBase biome, Class<?> mob) {
        Map<Class<?>, Cost> costs = COSTS.get(biome);
        return costs == null ? null : costs.get(mob);
    }

    public static boolean isWater(World world, int x, int y, int z) {
        return world.getBlock(x, y, z)
            .getMaterial() == Material.water;
    }

    /** Monster.isDarkEnoughToSpawn in the overworld. */
    public static boolean isDark(World world, int x, int y, int z, Random random) {
        int sky = world.getSavedLightValue(EnumSkyBlock.Sky, x, y, z);
        if (sky > random.nextInt(32) || world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) > 0) return false;
        return sky - (world.isThundering() ? 10 : world.skylightSubtracted) <= random.nextInt(8);
    }

    /** Animal.isBrightEnoughToSpawn. */
    public static boolean isBright(World world, int x, int y, int z) {
        return world.getFullBlockLightValue(x, y, z) > 8;
    }

    /** A category of mobs with a list of its own, like MobCategory.WATER_AMBIENT. */
    public interface OwnCategory {

        /** Mobs of it around one player. */
        int getCap();

        boolean contains(Entity mob);

        /** Picks from the list of the place, or returns null if nothing of the category lives there. */
        BiomeGenBase.SpawnListEntry pick(World world, int x, int y, int z, Random random);
    }
}
