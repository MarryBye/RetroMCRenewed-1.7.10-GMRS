package com.marrybye.retromcrenewed.modules.ocean.entity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

import com.marrybye.retromcrenewed.api.info.MobKinds;
import com.marrybye.retromcrenewed.api.info.MobSpawn;
import com.marrybye.retromcrenewed.api.info.MobSpawns;
import com.marrybye.retromcrenewed.common.entity.PlayerAreaSpawner;
import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;
import com.marrybye.retromcrenewed.modules.ocean.world.AquaBiomes;
import com.marrybye.retromcrenewed.modules.ocean.world.OceanBlockPlacer;
import com.marrybye.retromcrenewed.modules.ocean.world.OceanMonumentPieces;
import com.marrybye.retromcrenewed.modules.ocean.world.WorldGenMonument;

/**
 * Lightweight 26.4-faithful underwater spawner for Drowned, Fish, and Monument Guardians.
 *
 * <p>
 * In 1.7.10, {@code EnumCreatureType.monster} only spawns in {@code Material.air}, and fish have no creature type of
 * their
 * own. Bounded attempts around each player restore the 26.4 populations of drowned (oceans and rivers), fish (schools
 * by
 * ocean climate) and guardians (ocean monuments) while respecting Peaceful difficulty, config flags, light level,
 * loaded
 * chunks, per-player caps and the Forge spawn event.
 */
public final class OceanSpawnHandler extends PlayerAreaSpawner {

    private static final double MONSTER_CAP_RANGE = 128.0D;
    private static final int MAX_DROWNED_NEAR_PLAYER = 10;
    private static final int FISH_INTERVAL_TICKS = 20;
    /** Columns tried per player and pass, enough to hit a river that covers a few percent of the area. */
    private static final int FISH_ATTEMPTS = 48;
    private static final int MAX_GUARDIANS_PER_MONUMENT = 12;
    /** Guardians that may live in open deep water outside a monument (deviation from 26.4, which is monument only). */
    private static final int MAX_WILD_GUARDIANS_NEAR_PLAYER = 6;
    private static final int WILD_GUARDIANS = 0;
    private static final int MONUMENT_GUARDIANS = 1;
    private static final int DROWNED = 2;

    /** Players that wait for a free place under the monster cap, one set for each kind of water monster. */
    private final List<Set<EntityPlayer>> waitingPlayers = Arrays
        .asList(newWaitingSet(), newWaitingSet(), newWaitingSet());

    /** Where the water mobs live, for those who show it. */
    public static void describe() {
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
                .biomes(AquaBiomes::isOpenWater)
                .place("spawn.retromcrenewed.dark_water")
                .onlyIf(() -> OceanConfig.spawnDrowned));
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
        MobSpawns.add(
            MobSpawn.of(EntityGuardian.class)
                .only(mob -> !((EntityGuardian) mob).isElder())
                .biomes(AquaBiomes::isDeep)
                .place(water)
                .onlyIf(() -> OceanConfig.spawnGuardians));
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
        MobSpawns.add(
            MobSpawn.of(EntityTurtle.class)
                .biomes(AquaBiomes::isBeach)
                .group(2, 5)
                .place("spawn.retromcrenewed.sand")
                .onlyIf(() -> OceanConfig.spawnTurtles));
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

    private static Set<EntityPlayer> newWaitingSet() {
        return Collections.newSetFromMap(new WeakHashMap<>());
    }

    /**
     * Effective block light for spawn checks, recomputing sky light attenuation from the current block opacities
     * when {@code brighterWater} changes water opacity to 1 per block, so old chunk skylight caches cannot make the
     * decision disagree with the configured water brightness.
     */
    public static int getSpawnLight(World world, int x, int y, int z) {
        if (world == null || y < 0 || y > 255 || !world.blockExists(x, y, z)) return 15;
        Chunk chunk = world.getChunkFromChunkCoords(x >> 4, z >> 4);
        int blockLight = chunk.getSavedLightValue(EnumSkyBlock.Block, x & 15, y, z & 15);
        int skyLight;
        if (!OceanConfig.brighterWater) {
            skyLight = chunk.getSavedLightValue(EnumSkyBlock.Sky, x & 15, y, z & 15);
        } else {
            int light = 15;
            for (int cy = y + 1; cy < 256 && light > 0; cy++) {
                Block block = world.getBlock(x, cy, z);
                if (block.getMaterial() == Material.air) continue;
                int opacity = block.getLightOpacity(world, x, cy, z);
                if (opacity >= 15) {
                    light = 0;
                    break;
                }
                light = Math.max(0, light - opacity);
            }
            skyLight = light;
        }
        skyLight = Math.max(0, skyLight - world.skylightSubtracted);
        return Math.max(skyLight, blockLight);
    }

    @Override
    protected void spawn(World world, List<EntityPlayer> players, int phase) {
        int seaLevel = OceanBlockPlacer.seaLevel(world);

        // Spread the spawners over distinct ticks of each cycle.
        if (phase % FISH_INTERVAL_TICKS == 0 && OceanConfig.spawnFish) {
            trySpawnFish(world, players, seaLevel);
        }
        if (world.difficultySetting == EnumDifficulty.PEACEFUL) return;

        if (OceanConfig.spawnGuardians) {
            trySpawnWildGuardians(world, takeTurns(world, players, WILD_GUARDIANS, phase == 25), seaLevel);
            trySpawnMonumentGuardians(world, takeTurns(world, players, MONUMENT_GUARDIANS, phase == 50));
        }

        if (OceanConfig.spawnDrowned) {
            trySpawnDrowned(world, takeTurns(world, players, DROWNED, phase == 75), seaLevel);
        }
    }

    /**
     * Players whose turn to get a water monster has come. The vanilla spawner tries on every tick and keeps the monster
     * cap full, so a turn that meets a full cap is not lost: it waits for the first free place. Without this the caves
     * below an ocean take every place and the ocean itself stays empty.
     */
    private List<EntityPlayer> takeTurns(World world, List<EntityPlayer> players, int kind, boolean nextTurn) {
        Set<EntityPlayer> waiting = waitingPlayers.get(kind);
        if (nextTurn) {
            waiting.clear();
            waiting.addAll(players);
        }
        if (waiting.isEmpty()) return Collections.emptyList();
        List<EntityPlayer> ready = new ArrayList<>();
        for (EntityPlayer player : players) {
            if (waiting.contains(player) && !isMonsterCapReached(world, player)) {
                waiting.remove(player);
                ready.add(player);
            }
        }
        return ready;
    }

    /**
     * Lowest free cell of a water column. Ocean floors lie anywhere between y 5 and 60 depending on the world type, so
     * spawn heights are picked above the real floor.
     */
    private static int lowestWaterY(World world, int x, int z) {
        return Math.max(5, OceanBlockPlacer.findFloorLoaded(world, x, z) + 2);
    }

    private static void trySpawnDrowned(World world, List<EntityPlayer> players, int seaLevel) {
        Random rand = world.rand;
        for (EntityPlayer player : players) {
            int px = MathHelper.floor_double(player.posX);
            int pz = MathHelper.floor_double(player.posZ);
            // Pick a candidate underwater position 24..38 blocks from the player so drowned don't immediately despawn.
            double angle = rand.nextDouble() * Math.PI * 2.0D;
            double dist = 24.0D + rand.nextDouble() * 14.0D;
            int sx = px + MathHelper.floor_double(Math.cos(angle) * dist);
            int sz = pz + MathHelper.floor_double(Math.sin(angle) * dist);
            if (!world.blockExists(sx, 48, sz)) continue;

            BiomeGenBase biome = world.getBiomeGenForCoords(sx, sz);
            if (!AquaBiomes.isOpenWater(biome)) continue;
            boolean isRiver = AquaBiomes.isRiver(biome);

            AxisAlignedBB capBox = player.boundingBox.expand(80.0D, 32.0D, 80.0D);
            if (world.getEntitiesWithinAABB(EntityDrowned.class, capBox)
                .size() >= MAX_DROWNED_NEAR_PLAYER) {
                continue;
            }

            // 26.4 Drowned: one mob per pack, only in water at least five blocks below sea level in oceans. Rivers
            // use a much higher spawn weight (100 vs 5) and have no minimum depth requirement.
            if (!isRiver && rand.nextInt(4) != 0) continue;

            int maxY = isRiver ? seaLevel - 1 : seaLevel - 6;
            int minY = lowestWaterY(world, sx, sz);
            if (maxY <= minY) continue;
            int sy = minY + rand.nextInt(maxY - minY);
            if (world.getBlock(sx, sy, sz)
                .getMaterial() != Material.water) continue;
            if (world.getBlock(sx, sy - 1, sz)
                .getMaterial() != Material.water) continue;
            if (world.getBlock(sx, sy + 1, sz)
                .getMaterial() != Material.water) continue;
            if (getSpawnLight(world, sx, sy, sz) > 7) continue;
            if (world.getClosestPlayer(sx + 0.5D, sy, sz + 0.5D, 24.0D) != null) continue;

            EntityDrowned drowned = new EntityDrowned(world);
            drowned.setLocationAndAngles(sx + 0.5D, sy, sz + 0.5D, rand.nextFloat() * 360.0F, 0.0F);
            if (canPlace(world, drowned)) {
                drowned.onSpawnWithEgg(null);
                world.spawnEntityInWorld(drowned);
            }
        }
    }

    /**
     * Spawns guardians in the lower water column of deep oceans. 26.4 spawns guardians only from ocean monuments; this
     * is a deliberate deviation so deep water keeps some guardians where no monument generated.
     */
    private static void trySpawnWildGuardians(World world, List<EntityPlayer> players, int seaLevel) {
        Random rand = world.rand;
        for (EntityPlayer player : players) {
            int px = MathHelper.floor_double(player.posX);
            int pz = MathHelper.floor_double(player.posZ);
            double angle = rand.nextDouble() * Math.PI * 2.0D;
            double dist = 24.0D + rand.nextDouble() * 16.0D;
            int sx = px + MathHelper.floor_double(Math.cos(angle) * dist);
            int sz = pz + MathHelper.floor_double(Math.sin(angle) * dist);
            int minY = lowestWaterY(world, sx, sz);
            int maxY = seaLevel - 16;
            if (maxY <= minY || !world.blockExists(sx, maxY, sz)) continue;

            if (!AquaBiomes.isDeep(world.getBiomeGenForCoords(sx, sz))) continue;

            AxisAlignedBB capBox = player.boundingBox.expand(64.0D, 40.0D, 64.0D);
            if (world.getEntitiesWithinAABB(EntityGuardian.class, capBox)
                .size() >= MAX_WILD_GUARDIANS_NEAR_PLAYER) {
                continue;
            }

            int sy = minY + rand.nextInt(maxY - minY);
            if (world.getBlock(sx, sy, sz)
                .getMaterial() != Material.water
                || world.getBlock(sx, sy + 1, sz)
                    .getMaterial() != Material.water
                || world.getBlock(sx, sy - 1, sz)
                    .getMaterial() != Material.water) {
                continue;
            }
            if (world.getClosestPlayer(sx + 0.5D, sy + 0.5D, sz + 0.5D, 20.0D) != null) continue;

            EntityGuardian guardian = new EntityGuardian(world);
            guardian.setLocationAndAngles(sx + 0.5D, sy, sz + 0.5D, rand.nextFloat() * 360.0F, 0.0F);
            if (canPlace(world, guardian)) {
                world.spawnEntityInWorld(guardian);
            }
        }
    }

    /**
     * Spawns regular Guardians strictly inside Ocean Monument bounding boxes when players are nearby, restoring 26.4
     * monument respawning so monuments stay guarded after players leave and return.
     */
    private static void trySpawnMonumentGuardians(World world, List<EntityPlayer> players) {
        Random rand = world.rand;
        for (EntityPlayer player : players) {
            int px = MathHelper.floor_double(player.posX);
            int pz = MathHelper.floor_double(player.posZ);
            OceanMonumentPieces.BBox box = WorldGenMonument.findNearbyMonument(world, px, pz, 96);
            if (box == null) continue;

            // The pack lives around and inside the monument: 26.4 structure spawn overrides cover the whole structure
            // bounding box, and a small margin keeps guardians circling the outer walls too.
            int pad = 8;
            AxisAlignedBB monumentAabb = AxisAlignedBB.getBoundingBox(
                box.minX - pad,
                box.minY - 4,
                box.minZ - pad,
                box.maxX + pad + 1,
                box.maxY + 5,
                box.maxZ + pad + 1);
            if (world.getEntitiesWithinAABB(EntityGuardian.class, monumentAabb)
                .size() >= MAX_GUARDIANS_PER_MONUMENT) {
                continue;
            }

            int spanX = Math.max(1, box.maxX - box.minX + 1 + pad * 2);
            int spanY = Math.max(1, box.maxY - box.minY + 1);
            int spanZ = Math.max(1, box.maxZ - box.minZ + 1 + pad * 2);
            for (int attempt = 0; attempt < 4; attempt++) {
                int gx = box.minX - pad + rand.nextInt(spanX);
                int gy = box.minY + rand.nextInt(spanY);
                int gz = box.minZ - pad + rand.nextInt(spanZ);
                if (!world.blockExists(gx, gy, gz)) continue;
                if (world.getBlock(gx, gy, gz)
                    .getMaterial() != Material.water
                    || world.getBlock(gx, gy + 1, gz)
                        .getMaterial() != Material.water) {
                    continue;
                }
                if (world.getClosestPlayer(gx + 0.5D, gy + 0.5D, gz + 0.5D, 18.0D) != null) continue;

                EntityGuardian guard = new EntityGuardian(world);
                guard.setLocationAndAngles(gx + 0.5D, gy, gz + 0.5D, rand.nextFloat() * 360.0F, 0.0F);
                if (canPlace(world, guard)) {
                    world.spawnEntityInWorld(guard);
                    break;
                }
            }
        }
    }

    /** 26.4: these mobs share one cap with every other monster within 128 blocks of the player. */
    @SuppressWarnings("unchecked")
    private static boolean isMonsterCapReached(World world, EntityPlayer player) {
        int left = EnumCreatureType.monster.getMaxNumberOfCreature();
        for (Entity entity : (List<Entity>) world.loadedEntityList) {
            if (entity.isDead || !entity.isCreatureType(EnumCreatureType.monster, true)
                || entity instanceof EntityLiving && ((EntityLiving) entity).isNoDespawnRequired()) continue;
            double dx = player.posX - entity.posX;
            double dz = player.posZ - entity.posZ;
            if (dx * dx + dz * dz < MONSTER_CAP_RANGE * MONSTER_CAP_RANGE && --left <= 0) return true;
        }
        return false;
    }

    /**
     * Keeps fish around every player. 26.4 tries every chunk on every tick, so its water refills within seconds; here
     * a pass tries many columns and stops at the first school.
     */
    private static void trySpawnFish(World world, List<EntityPlayer> players, int seaLevel) {
        Random rand = world.rand;
        for (EntityPlayer player : players) {
            int cap = OceanConfig.maxFish;
            int count = countFishAround(world, player);
            if (count >= cap) continue;
            int px = MathHelper.floor_double(player.posX);
            int pz = MathHelper.floor_double(player.posZ);
            for (int attempt = 0; attempt < FISH_ATTEMPTS; attempt++) {
                double angle = rand.nextDouble() * Math.PI * 2.0D;
                // Closer than the 24 blocks of 26.4: fish are hard to see from there through 1.7.10 water.
                double dist = 14.0D + rand.nextDouble() * 26.0D;
                int sx = px + MathHelper.floor_double(Math.cos(angle) * dist);
                int sz = pz + MathHelper.floor_double(Math.sin(angle) * dist);
                if (!world.blockExists(sx, seaLevel, sz)) continue;

                BiomeGenBase biome = world.getBiomeGenForCoords(sx, sz);
                if (!AquaBiomes.isOcean(biome) && !AquaBiomes.isRiver(biome) && !AquaBiomes.isMangroveSwamp(biome)) {
                    continue;
                }
                // 26.4 also thins out river fish (#reduce_water_ambient_spawns): narrow water looks crowded sooner.
                if (AquaBiomes.isRiver(biome) && count >= cap / 2) continue;
                int sy = pickFishY(world, sx, sz, seaLevel, rand);
                if (sy < 0 || world.getClosestPlayer(sx + 0.5D, sy, sz + 0.5D, 14.0D) != null) continue;
                if (spawnSchool(world, biome, sx, sy, sz, rand)) break;
            }
        }
    }

    private static int countFishAround(World world, EntityPlayer player) {
        double range = EntityAquaFish.DESPAWN_DISTANCE;
        int count = 0;
        for (Object fish : world
            .getEntitiesWithinAABB(EntityAquaFish.class, player.boundingBox.expand(range, range, range))) {
            // Named fish and fish from buckets never despawn and do not count, as in 26.4.
            if (((EntityAquaFish) fish).canDespawn()) count++;
        }
        return count;
    }

    /**
     * Random height with water above, between sea level - 13 and the surface (26.4
     * {@code WaterAnimal.checkSurfaceWaterAnimalSpawnRules}), or -1. Picking among the water cells of the column keeps
     * shallow rivers and mangrove pools from losing most attempts.
     */
    private static int pickFishY(World world, int x, int z, int seaLevel, Random rand) {
        int found = 0;
        int picked = -1;
        boolean waterAbove = false;
        for (int y = seaLevel; y >= Math.max(1, seaLevel - 13); y--) {
            boolean water = world.getBlock(x, y, z)
                .getMaterial() == Material.water;
            if (water && waterAbove && rand.nextInt(++found) == 0) picked = y;
            waterAbove = water;
        }
        return picked;
    }

    private static boolean spawnSchool(World world, BiomeGenBase biome, int sx, int sy, int sz, Random rand) {
        EntityAquaFish leader = null;
        EntityAquaFish template = new EntityAquaFish(world);
        template.pickSpeciesForBiome(biome, sx, sz);
        int species = template.getType();
        float schoolYaw = rand.nextFloat() * 360.0F;
        int schoolSize = schoolSizeFor(species, rand);
        for (int i = 0; i < schoolSize; i++) {
            int x = sx + rand.nextInt(5) - 2;
            int z = sz + rand.nextInt(5) - 2;
            if (!world.blockExists(x, sy, z) || world.getBlock(x, sy, z)
                .getMaterial() != Material.water
                || world.getBlock(x, sy + 1, z)
                    .getMaterial() != Material.water) {
                continue;
            }
            EntityAquaFish fish = leader == null ? template : new EntityAquaFish(world);
            fish.setType(species);
            if (species == EntityAquaFish.TYPE_TROPICAL) {
                fish.setColour(template.getColour());
                fish.setPattern(template.getPatternByte());
            }
            float yaw = schoolYaw + (rand.nextFloat() - 0.5F) * 20.0F;
            fish.setLocationAndAngles(x + 0.5D, sy + 0.2D, z + 0.5D, yaw, 0.0F);
            if (!canPlace(world, fish) || !world.spawnEntityInWorld(fish)) continue;
            if (leader == null) {
                leader = fish;
            } else {
                fish.startFollowing(leader);
            }
        }
        return leader != null;
    }

    /** 26.4 spawn groups: cod 3-6, salmon 1-5, tropical fish 8, pufferfish 1-3. */
    private static int schoolSizeFor(int species, Random rand) {
        switch (species) {
            case EntityAquaFish.TYPE_SALMON:
                return 1 + rand.nextInt(5);
            case EntityAquaFish.TYPE_TROPICAL:
                return 8;
            case EntityAquaFish.TYPE_PUFFERFISH:
                return 1 + rand.nextInt(3);
            case EntityAquaFish.TYPE_COD:
            default:
                return 3 + rand.nextInt(4);
        }
    }

    private static void addFish(String name, int type) {
        MobKinds.add(EntityAquaFish.class, name, null, mob -> ((EntityAquaFish) mob).setType(type));
    }
}
