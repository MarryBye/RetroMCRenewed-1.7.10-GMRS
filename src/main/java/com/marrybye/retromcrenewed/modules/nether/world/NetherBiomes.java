package com.marrybye.retromcrenewed.modules.nether.world;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import com.marrybye.retromcrenewed.common.spawn.SpawnRules;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.common.world.BiomeIds;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.NetherConfig;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityHoglin;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglin;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityStrider;

import cpw.mods.fml.common.registry.EntityRegistry;

/** The biomes of the Nether since 1.16. The nether wastes are the biome Hell of 1.7.10. */
public final class NetherBiomes {

    private static final ModuleLogger LOG = new ModuleLogger("nether", () -> false);

    public static BiomeGenBase soulSandValley;
    public static BiomeGenBase crimsonForest;
    public static BiomeGenBase warpedForest;
    public static BiomeGenBase basaltDeltas;

    private NetherBiomes() {}

    /** Public only so that the lists of mobs can be filled. */
    public static final class Biome extends BiomeGenBase {

        Biome(int id, String name, int color, Block top) {
            super(id);
            this.setBiomeName(name);
            this.setColor(color);
            this.setDisableRain();
            this.setTemperatureRainfall(2, 0);
            this.topBlock = top;
            this.spawnableMonsterList.clear();
            this.spawnableCreatureList.clear();
            this.spawnableWaterCreatureList.clear();
            this.spawnableCaveCreatureList.clear();
        }

        @SuppressWarnings("unchecked")
        Biome monster(Class<?> type, int weight, int min, int max) {
            this.getSpawnableList(EnumCreatureType.monster)
                .add(new SpawnListEntry((Class<? extends EntityLiving>) type, weight, min, max));
            return this;
        }
    }

    public static boolean areEnabled() {
        return soulSandValley != null && NetherConfig.modernBiomes;
    }

    public static void init() {
        // The nether wastes, also without the other biomes.
        EntityRegistry.addSpawn(EntityPiglin.class, 15, 4, 4, EnumCreatureType.monster, BiomeGenBase.hell);
        EntityRegistry.addSpawn(EntityEnderman.class, 1, 4, 4, EnumCreatureType.monster, BiomeGenBase.hell);
        addStriders(BiomeGenBase.hell);
        int[] ids = BiomeIds.allocate(
            LOG,
            NetherConfig.soulSandValleyId,
            NetherConfig.crimsonForestId,
            NetherConfig.warpedForestId,
            NetherConfig.basaltDeltasId);
        if (ids == null) {
            LOG.error("No free biome ids for the biomes of the Nether; they are disabled.");
            return;
        }
        NetherConfig.soulSandValleyId = ids[0];
        NetherConfig.crimsonForestId = ids[1];
        NetherConfig.warpedForestId = ids[2];
        NetherConfig.basaltDeltasId = ids[3];
        NetherConfig.FILE.save();
        soulSandValley = new Biome(ids[0], "Soul Sand Valley", 0x5E3830, NetherBlocks.soulSoil)
            .monster(EntitySkeleton.class, 20, 5, 5)
            .monster(EntityGhast.class, 50, 4, 4)
            .monster(EntityEnderman.class, 1, 4, 4);
        crimsonForest = new Biome(ids[1], "Crimson Forest", 0xDD0808, NetherBlocks.crimsonNylium)
            .monster(EntityPigZombie.class, 1, 2, 4)
            .monster(EntityHoglin.class, 9, 3, 4)
            .monster(EntityPiglin.class, 5, 3, 4);
        warpedForest = new Biome(ids[2], "Warped Forest", 0x49907B, NetherBlocks.warpedNylium)
            .monster(EntityEnderman.class, 1, 4, 4);
        basaltDeltas = new Biome(ids[3], "Basalt Deltas", 0x403636, NetherBlocks.basalt)
            .monster(EntityGhast.class, 40, 1, 1)
            .monster(EntityMagmaCube.class, 100, 2, 5);
        SpawnRules.addCost(soulSandValley, EntitySkeleton.class, 0.7, 0.15);
        SpawnRules.addCost(soulSandValley, EntityGhast.class, 0.7, 0.15);
        SpawnRules.addCost(soulSandValley, EntityEnderman.class, 0.7, 0.15);
        SpawnRules.addCost(soulSandValley, EntityStrider.class, 0.7, 0.15);
        SpawnRules.addCost(warpedForest, EntityEnderman.class, 1, 0.12);
        for (BiomeGenBase biome : all()) {
            addStriders(biome);
            BiomeDictionary.registerBiomeType(
                biome,
                BiomeDictionary.Type.NETHER,
                BiomeDictionary.Type.HOT,
                BiomeDictionary.Type.DRY);
        }
    }

    private static void addStriders(BiomeGenBase biome) {
        EntityRegistry.addSpawn(EntityStrider.class, 60, 1, 2, EnumCreatureType.creature, biome);
    }

    private static BiomeGenBase[] all() {
        return new BiomeGenBase[] { soulSandValley, crimsonForest, warpedForest, basaltDeltas };
    }

    public static boolean isOurs(BiomeGenBase biome) {
        return biome != null
            && (biome == soulSandValley || biome == crimsonForest || biome == warpedForest || biome == basaltDeltas);
    }

    public static void checkIds() {
        if (soulSandValley == null) return;
        for (BiomeGenBase biome : all()) BiomeIds.check(LOG, biome);
    }
}
