package com.marrybye.retromcrenewed.modules.end.world;

import java.util.Random;

import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.common.world.BiomeIds;
import com.marrybye.retromcrenewed.modules.end.EndConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The biomes of the outer islands. The island of the dragon is the biome Sky of 1.7.10. */
public final class EndBiomes {

    private static final ModuleLogger LOG = new ModuleLogger("end", () -> false);

    public static BiomeGenBase highlands;
    public static BiomeGenBase midlands;
    public static BiomeGenBase smallIslands;
    public static BiomeGenBase barrens;

    private EndBiomes() {}

    private static final class Biome extends BiomeGenBase {

        private Biome(int id, String name) {
            super(id);
            this.setBiomeName(name);
            this.setColor(0x8080FF);
            this.setDisableRain();
            this.topBlock = this.fillerBlock = Blocks.end_stone;
            this.spawnableMonsterList.clear();
            this.spawnableCreatureList.clear();
            this.spawnableWaterCreatureList.clear();
            this.spawnableCaveCreatureList.clear();
            this.spawnableMonsterList.add(new SpawnListEntry(EntityEnderman.class, 10, 4, 4));
        }

        /** Everything comes from {@link EndFeatures}. */
        @Override
        public void decorate(World world, Random random, int x, int z) {}

        @Override
        @SideOnly(Side.CLIENT)
        public int getSkyColorByTemp(float temperature) {
            return 0;
        }
    }

    public static boolean areEnabled() {
        return highlands != null && EndConfig.generateOuterIslands;
    }

    public static void init() {
        int[] ids = BiomeIds.allocate(
            LOG,
            EndConfig.endHighlandsId,
            EndConfig.endMidlandsId,
            EndConfig.smallEndIslandsId,
            EndConfig.endBarrensId);
        if (ids == null) {
            LOG.error("No free biome ids for the outer islands of the End; they are disabled.");
            return;
        }
        EndConfig.endHighlandsId = ids[0];
        EndConfig.endMidlandsId = ids[1];
        EndConfig.smallEndIslandsId = ids[2];
        EndConfig.endBarrensId = ids[3];
        EndConfig.FILE.save();
        highlands = new Biome(ids[0], "End Highlands");
        midlands = new Biome(ids[1], "End Midlands");
        smallIslands = new Biome(ids[2], "Small End Islands");
        barrens = new Biome(ids[3], "End Barrens");
        for (BiomeGenBase biome : all()) BiomeDictionary.registerBiomeType(biome, BiomeDictionary.Type.END);
    }

    private static BiomeGenBase[] all() {
        return new BiomeGenBase[] { highlands, midlands, smallIslands, barrens };
    }

    public static void checkIds() {
        if (highlands == null) return;
        for (BiomeGenBase biome : all()) BiomeIds.check(LOG, biome);
    }
}
