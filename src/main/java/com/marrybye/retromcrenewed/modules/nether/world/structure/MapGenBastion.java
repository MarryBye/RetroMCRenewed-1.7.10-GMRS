package com.marrybye.retromcrenewed.modules.nether.world.structure;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureStart;

import com.marrybye.retromcrenewed.modules.village.world.JigsawLayout;

/** Bastion remnants. */
final class MapGenBastion extends MapGenStructure {

    static final String NAME = "RMC_Bastion";
    /** The first template replaces the layer below 33. */
    static final int START_HEIGHT = 32;
    private static final int MAX_DEPTH = 6;
    private static final int MAX_DISTANCE = 80;

    public static class Start extends StructureStart {

        public Start() {}

        @SuppressWarnings("unchecked")
        private Start(Random random, int chunkX, int chunkZ) {
            super(chunkX, chunkZ);
            for (JigsawLayout.Part part : JigsawLayout
                .create(random, "bastion/starts", chunkX * 16, START_HEIGHT, chunkZ * 16, MAX_DEPTH, MAX_DISTANCE))
                this.components.add(new BastionPiece(part));
            this.updateBoundingBox();
        }
    }

    MapGenBastion(World world) {
        this.worldObj = world;
    }

    /** Plans the bastions around a chunk and places the parts that lie in it. */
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
        return NetherComplexes.isBastion(this.worldObj, chunkX, chunkZ);
    }

    @Override
    protected StructureStart getStructureStart(int chunkX, int chunkZ) {
        return new Start(this.rand, chunkX, chunkZ);
    }
}
