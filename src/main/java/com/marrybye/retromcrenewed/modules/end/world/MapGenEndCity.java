package com.marrybye.retromcrenewed.modules.end.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderEnd;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureStart;

import com.marrybye.retromcrenewed.common.world.StructurePlaces;

/** EndCityStructure of 26.4 with the numbers of its structure set. */
public final class MapGenEndCity extends MapGenStructure {

    static final String NAME = "RMC_EndCity";
    private static final int SPACING = 20;
    private static final int SEPARATION = 11;
    private static final int SALT = 10387313;
    private static final int MIN_HEIGHT = 60;
    private static final int OFFSET = 7;
    private static final int PROBE = 5;
    private static final int CHUNK_HEIGHT = 128;

    /** Its own one, because the terrain is needed before the chunk exists. */
    private final ChunkProviderEnd terrain;

    public static class Start extends StructureStart {

        public Start() {}

        @SuppressWarnings("unchecked")
        private Start(Random random, int chunkX, int chunkZ, int y, int rotation) {
            super(chunkX, chunkZ);
            this.components
                .addAll(EndCityLayout.create(random, chunkX * 16 + OFFSET, y, chunkZ * 16 + OFFSET, rotation));
            this.updateBoundingBox();
        }
    }

    MapGenEndCity(World world) {
        this.worldObj = world;
        this.terrain = new ChunkProviderEnd(world, world.getSeed());
    }

    void generate(Random random, int chunkX, int chunkZ) {
        this.func_151539_a(null, this.worldObj, chunkX, chunkZ, null);
        this.generateStructuresInChunk(this.worldObj, random, chunkX, chunkZ);
    }

    @Override
    public String func_143025_a() {
        return NAME;
    }

    @Override
    protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ) {
        return this.isAt(chunkX, chunkZ);
    }

    boolean isAt(int chunkX, int chunkZ) {
        if (!StructurePlaces.isRegionStart(this.worldObj, chunkX, chunkZ, SPACING, SEPARATION, SALT, true))
            return false;
        BiomeGenBase biome = this.worldObj.getWorldChunkManager()
            .getBiomeGenAt(chunkX * 16 + OFFSET, chunkZ * 16 + OFFSET);
        return (biome == EndBiomes.highlands || biome == EndBiomes.midlands)
            && this.getHeight(chunkX, chunkZ, this.getRotation(chunkX, chunkZ)) >= MIN_HEIGHT;
    }

    /** The same whenever it is asked for. */
    private int getRotation(int chunkX, int chunkZ) {
        return new Random(chunkX * 341873128712L + chunkZ * 132897987541L + this.worldObj.getSeed()).nextInt(4);
    }

    /** The highest block that all corners of the first house reach. */
    private synchronized int getHeight(int chunkX, int chunkZ, int rotation) {
        Block[] blocks = new Block[16 * 16 * CHUNK_HEIGHT];
        this.terrain.func_147420_a(chunkX, chunkZ, blocks, null);
        int farX = OFFSET + (rotation == 1 || rotation == 2 ? -PROBE : PROBE);
        int farZ = OFFSET + (rotation == 2 || rotation == 3 ? -PROBE : PROBE);
        return Math.min(
            Math.min(getHeight(blocks, OFFSET, OFFSET), getHeight(blocks, OFFSET, farZ)),
            Math.min(getHeight(blocks, farX, OFFSET), getHeight(blocks, farX, farZ)));
    }

    private static int getHeight(Block[] blocks, int x, int z) {
        for (int y = CHUNK_HEIGHT - 1; y > 0; y--) if (blocks[x << 11 | z << 7 | y] != null) return y;
        return 0;
    }

    @Override
    protected StructureStart getStructureStart(int chunkX, int chunkZ) {
        int rotation = this.getRotation(chunkX, chunkZ);
        return new Start(this.rand, chunkX, chunkZ, this.getHeight(chunkX, chunkZ, rotation), rotation);
    }
}
