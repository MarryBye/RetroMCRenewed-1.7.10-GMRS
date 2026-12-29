package com.marrybye.retromcrenewed.modules.ocean.entity;

import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.world.WorldEvent;

import com.marrybye.retromcrenewed.api.info.MobKinds;
import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.common.spawn.PreparedSpawn;
import com.marrybye.retromcrenewed.common.spawn.SpawnRules;
import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;
import com.marrybye.retromcrenewed.modules.ocean.world.AquaBiomes;
import com.marrybye.retromcrenewed.modules.ocean.world.OceanBlockPlacer;
import com.marrybye.retromcrenewed.modules.ocean.world.OceanMonumentPieces;
import com.marrybye.retromcrenewed.modules.ocean.world.WorldGenMonument;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;

/** Lists and rules of the water mobs of 26.4: drowned, guardians, turtles and fish. */
public final class OceanSpawns {

    private static final int DROWNED_IN_OCEANS = 5;
    private static final int DROWNED_IN_RIVERS = 100;
    private static final int DROWNED_IN_FROZEN_RIVERS = 1;
    /** #reduce_water_ambient_spawns. */
    private static final float SKIPPED_IN_RIVERS = 0.98F;
    private static final double MONUMENT_RANGE = 96;

    private static final PreparedSpawn[] RIVER = { fish(EntityAquaFish.TYPE_SALMON, 5, 1, 5) };
    private static final PreparedSpawn[] SWAMP = { fish(EntityAquaFish.TYPE_TROPICAL, 25, 8, 8) };
    private static final PreparedSpawn[] WARM = { fish(EntityAquaFish.TYPE_PUFFERFISH, 15, 1, 3),
        fish(EntityAquaFish.TYPE_TROPICAL, 25, 8, 8) };
    private static final PreparedSpawn[] LUKEWARM = { fish(EntityAquaFish.TYPE_COD, 15, 3, 6),
        fish(EntityAquaFish.TYPE_PUFFERFISH, 5, 1, 3), fish(EntityAquaFish.TYPE_TROPICAL, 25, 8, 8) };
    private static final PreparedSpawn[] DEEP_LUKEWARM = { fish(EntityAquaFish.TYPE_COD, 8, 3, 6),
        fish(EntityAquaFish.TYPE_PUFFERFISH, 5, 1, 3), fish(EntityAquaFish.TYPE_TROPICAL, 25, 8, 8) };
    private static final PreparedSpawn[] FROZEN = { fish(EntityAquaFish.TYPE_SALMON, 15, 1, 5) };
    private static final PreparedSpawn[] COLD = { fish(EntityAquaFish.TYPE_COD, 15, 3, 6),
        fish(EntityAquaFish.TYPE_SALMON, 15, 1, 5) };
    private static final PreparedSpawn[] NORMAL = { fish(EntityAquaFish.TYPE_COD, 10, 3, 6) };

    private static PreparedSpawn fish(int type, int weight, int min, int max) {
        return new PreparedSpawn(EntityAquaFish.class, weight, min, max, mob -> ((EntityAquaFish) mob).setType(type));
    }

    public static void init() {
        SpawnRules.add(EntityDrowned.class, SpawnRules.Place.WATER, OceanSpawns::canDrownedSpawn);
        SpawnRules.add(EntityGuardian.class, SpawnRules.Place.WATER, OceanSpawns::canGuardianSpawn);
        SpawnRules.add(EntityTurtle.class, SpawnRules.Place.GROUND, OceanSpawns::canTurtleSpawn);
        SpawnRules.add(
            EntityAquaFish.class,
            SpawnRules.Place.WATER,
            (world, x, y, z, random) -> isSurfaceWater(world, x, y, z));
        SpawnRules.addCategory(new Fish());
        describe();
    }

    /** Runs when all biomes are there. */
    public static void addToBiomes() {
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) continue;
            if (AquaBiomes.isOpenWater(biome)) {
                int weight = !AquaBiomes.isRiver(biome) ? DROWNED_IN_OCEANS
                    : AquaBiomes.isFrozen(biome) ? DROWNED_IN_FROZEN_RIVERS : DROWNED_IN_RIVERS;
                EntityRegistry.addSpawn(EntityDrowned.class, weight, 1, 1, EnumCreatureType.monster, biome);
            }
            // The game also puts the animals of this list into new chunks and asks nobody then.
            if (OceanConfig.spawnTurtles && AquaBiomes.isBeach(biome) && !biome.getEnableSnow())
                EntityRegistry.addSpawn(EntityTurtle.class, 5, 2, 5, EnumCreatureType.creature, biome);
        }
    }

    /** Structure monument: inside of it there are only guardians. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onList(WorldEvent.PotentialSpawns event) {
        if (event.type != EnumCreatureType.monster || event.world.provider.dimensionId != 0
            || !OceanConfig.spawnGuardians
            || !AquaBiomes.isOcean(event.world.getBiomeGenForCoords(event.x, event.z))) return;
        OceanMonumentPieces.BBox box = WorldGenMonument
            .findNearbyMonument(event.world, event.x, event.z, (int) MONUMENT_RANGE);
        if (box == null || event.x < box.minX
            || event.x > box.maxX
            || event.y < box.minY
            || event.y > box.maxY
            || event.z < box.minZ
            || event.z > box.maxZ) return;
        event.list.clear();
        event.list.add(new BiomeGenBase.SpawnListEntry(EntityGuardian.class, 1, 2, 4));
    }

    /** Drowned.checkDrownedSpawnRules. */
    private static boolean canDrownedSpawn(World world, int x, int y, int z, Random random) {
        if (!OceanConfig.spawnDrowned || world.provider.dimensionId != 0
            || world.difficultySetting == EnumDifficulty.PEACEFUL
            || !SpawnRules.isWater(world, x, y - 1, z)) return false;
        boolean isRiver = AquaBiomes.isRiver(world.getBiomeGenForCoords(x, z));
        return random.nextInt(isRiver ? 15 : 40) == 0 && (isRiver || y < OceanBlockPlacer.seaLevel(world) - 5)
            && SpawnRules.isDark(world, x, y, z, random);
    }

    /** Guardian.checkGuardianSpawnRules. */
    private static boolean canGuardianSpawn(World world, int x, int y, int z, Random random) {
        return OceanConfig.spawnGuardians && world.difficultySetting != EnumDifficulty.PEACEFUL
            && SpawnRules.isWater(world, x, y - 1, z)
            && (random.nextInt(20) == 0 || !canSeeSkyFromBelowWater(world, x, y, z));
    }

    private static boolean canSeeSkyFromBelowWater(World world, int x, int y, int z) {
        while (SpawnRules.isWater(world, x, y, z)) y++;
        return world.canBlockSeeTheSky(x, y, z);
    }

    /** Turtle.checkTurtleSpawnRules. */
    private static boolean canTurtleSpawn(World world, int x, int y, int z, Random random) {
        return OceanConfig.spawnTurtles && y < OceanBlockPlacer.seaLevel(world) + 4
            && EntityTurtle.isSand(world, x, y - 1, z)
            && SpawnRules.isBright(world, x, y, z);
    }

    /** WaterAnimal.checkSurfaceWaterAnimalSpawnRules. */
    static boolean isSurfaceWater(World world, int x, int y, int z) {
        int seaLevel = OceanBlockPlacer.seaLevel(world);
        return y >= seaLevel - 13 && y <= seaLevel
            && SpawnRules.isWater(world, x, y - 1, z)
            && SpawnRules.isWater(world, x, y + 1, z);
    }

    /** MobCategory.WATER_AMBIENT. */
    private static final class Fish implements SpawnRules.OwnCategory {

        @Override
        public int getCap() {
            return OceanConfig.spawnFish ? OceanConfig.maxFish : 0;
        }

        @Override
        public boolean contains(Entity mob) {
            return mob instanceof EntityAquaFish;
        }

        @Override
        public BiomeGenBase.SpawnListEntry pick(World world, int x, int y, int z, Random random) {
            if (world.provider.dimensionId != 0) return null;
            PreparedSpawn[] list = getFish(world.getBiomeGenForCoords(x, z), world.getSeed(), x, z);
            if (list == null || list == RIVER && random.nextFloat() < SKIPPED_IN_RIVERS) return null;
            return (BiomeGenBase.SpawnListEntry) WeightedRandom.getRandomItem(random, list);
        }
    }

    private static PreparedSpawn[] getFish(BiomeGenBase biome, long seed, int x, int z) {
        if (AquaBiomes.isMangroveSwamp(biome)) return SWAMP;
        if (!AquaBiomes.isOpenWater(biome)) return null;
        if (AquaBiomes.isRiver(biome)) return RIVER;
        if (AquaBiomes.isWarmReef(biome, seed, x, z)) return WARM;
        if (AquaBiomes.isLukewarm(biome, seed, x, z)) return AquaBiomes.isDeep(biome) ? DEEP_LUKEWARM : LUKEWARM;
        if (AquaBiomes.isFrozen(biome, seed, x, z)) return FROZEN;
        return AquaBiomes.isCold(biome, seed, x, z) ? COLD : NORMAL;
    }

    /** Where the water mobs live, for those who show it. */
    private static void describe() {
        MobSpawns.setPlace(EntityDrowned.class, "spawn.retromcrenewed.dark_water");
        MobSpawns.setPlace(EntityTurtle.class, "spawn.retromcrenewed.sand");
        MobKinds.setRandom(EntityAquaFish.class);
        addFish("cod", EntityAquaFish.TYPE_COD);
        addFish("salmon", EntityAquaFish.TYPE_SALMON);
        addFish("tropical_fish", EntityAquaFish.TYPE_TROPICAL);
        addFish("pufferfish", EntityAquaFish.TYPE_PUFFERFISH);
        MobKinds.add(EntityGuardian.class, "elder", null, mob -> ((EntityGuardian) mob).setElder(true));
        String water = "spawn.retromcrenewed.water";
        String monument = "spawn.retromcrenewed.monument";
        MobSpawns.add(
            MobSpawn.of(EntityDrowned.class)
                .place("spawn.retromcrenewed.ocean_ruins"));
        MobSpawns.add(
            MobSpawn.of(EntityGuardian.class)
                .only(mob -> !((EntityGuardian) mob).isElder())
                .place(monument));
        MobSpawns.add(
            MobSpawn.of(EntityGuardian.class)
                .only(mob -> ((EntityGuardian) mob).isElder())
                .place(monument));
        int[][] schools = { { 3, 6 }, { 1, 5 }, { 8, 8 }, { 1, 3 } };
        int[] types = { EntityAquaFish.TYPE_COD, EntityAquaFish.TYPE_SALMON, EntityAquaFish.TYPE_TROPICAL,
            EntityAquaFish.TYPE_PUFFERFISH };
        for (int i = 0; i < types.length; i++) {
            int type = types[i];
            MobSpawns.add(
                MobSpawn.of(EntityAquaFish.class)
                    .only(fish -> ((EntityAquaFish) fish).getType() == type)
                    .biomes(biome -> isHomeOf(type, biome))
                    .group(schools[i][0], schools[i][1])
                    .place(water)
                    .onlyIf(() -> OceanConfig.spawnFish));
        }
    }

    /** {@link EntityAquaFish#pickSpeciesForBiome} without a place in a world. */
    private static boolean isHomeOf(int type, BiomeGenBase biome) {
        if (AquaBiomes.isMangroveSwamp(biome)) return type == EntityAquaFish.TYPE_TROPICAL;
        if (AquaBiomes.isRiver(biome)) return type == EntityAquaFish.TYPE_SALMON;
        if (!AquaBiomes.isOcean(biome)) return false;
        if (AquaBiomes.isWarmReef(biome, 0, 0, 0))
            return type == EntityAquaFish.TYPE_TROPICAL || type == EntityAquaFish.TYPE_PUFFERFISH;
        if (AquaBiomes.isLukewarm(biome, 0, 0, 0)) return type != EntityAquaFish.TYPE_SALMON;
        if (AquaBiomes.isFrozen(biome, 0, 0, 0)) return type == EntityAquaFish.TYPE_SALMON;
        return type == EntityAquaFish.TYPE_COD
            || type == EntityAquaFish.TYPE_SALMON && AquaBiomes.isCold(biome, 0, 0, 0);
    }

    private static void addFish(String name, int type) {
        MobKinds.add(EntityAquaFish.class, name, null, mob -> ((EntityAquaFish) mob).setType(type));
    }
}
