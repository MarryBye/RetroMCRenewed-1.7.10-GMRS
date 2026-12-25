package com.marrybye.retromcrenewed.modules.nether.world.structure;

import java.util.Random;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.world.StructurePlaces;
import com.marrybye.retromcrenewed.modules.nether.NetherConfig;
import com.marrybye.retromcrenewed.modules.nether.world.NetherBiomes;

/** The structure set nether_complexes: fortresses and bastions share one grid. */
public final class NetherComplexes {

    private static final int SPACING = 27;
    private static final int SEPARATION = 4;
    private static final int SALT = 30084232;
    private static final int FORTRESS_WEIGHT = 2;
    private static final int TOTAL_WEIGHT = 5;

    private NetherComplexes() {}

    public static boolean isBastion(World world, int chunkX, int chunkZ) {
        return isStart(world, chunkX, chunkZ) && !choosesFortress(world, chunkX, chunkZ);
    }

    public static boolean isFortress(World world, int chunkX, int chunkZ) {
        return isStart(world, chunkX, chunkZ) && choosesFortress(world, chunkX, chunkZ);
    }

    private static boolean isStart(World world, int chunkX, int chunkZ) {
        return NetherConfig.generateBastions
            && StructurePlaces.isRegionStart(world, chunkX, chunkZ, SPACING, SEPARATION, SALT, false);
    }

    private static boolean choosesFortress(World world, int chunkX, int chunkZ) {
        Random random = new Random(chunkX * 341873128712L ^ chunkZ * 132897987541L ^ world.getSeed());
        random.nextInt();
        // There are no bastions in the basalt deltas, so the other structure takes the place.
        return random.nextInt(TOTAL_WEIGHT) < FORTRESS_WEIGHT || world.getWorldChunkManager()
            .getBiomeGenAt(chunkX * 16 + 8, chunkZ * 16 + 8) == NetherBiomes.basaltDeltas;
    }
}
