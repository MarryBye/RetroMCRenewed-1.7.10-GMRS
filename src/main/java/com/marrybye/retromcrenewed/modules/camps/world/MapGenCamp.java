package com.marrybye.retromcrenewed.modules.camps.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureStart;

import com.marrybye.retromcrenewed.common.world.structure.TerrainProbe;
import com.marrybye.retromcrenewed.common.world.structure.VillageGround;
import com.marrybye.retromcrenewed.modules.village.world.JigsawLayout;

/** The structures abandoned_camp_* of 26.4: a tent and what lies in front of it. */
final class MapGenCamp extends MapGenStructure {

    static final String NAME = "RMC_Camp";
    private static final int MAX_DEPTH = 2;
    private static final int MAX_DISTANCE = 80;
    /** Where the plan is made before the height of the ground is known. */
    private static final int PLAN_HEIGHT = 100;

    public static class Start extends StructureStart {

        /** Topmost layer of the ground, the lowest one of the tent. */
        private int ground;

        public Start() {}

        @SuppressWarnings("unchecked")
        private Start(World world, Random random, int chunkX, int chunkZ, CampBiome biome) {
            super(chunkX, chunkZ);
            List<JigsawLayout.Part> parts = JigsawLayout.create(
                random,
                "abandoned_camp/tent/" + biome.id,
                chunkX * 16,
                PLAN_HEIGHT,
                chunkZ * 16,
                MAX_DEPTH,
                MAX_DISTANCE);
            StructureBoundingBox tent = parts.get(0).box;
            this.ground = new TerrainProbe(world).getSurface((tent.minX + tent.maxX) / 2, (tent.minZ + tent.maxZ) / 2);
            for (JigsawLayout.Part part : parts)
                this.components.add(new CampPiece(part, this.ground - PLAN_HEIGHT, biome));
            this.updateBoundingBox();
        }

        /** The slope around the camp belongs to it. */
        @Override
        protected void updateBoundingBox() {
            super.updateBoundingBox();
            this.boundingBox.minX -= VillageGround.SLOPE;
            this.boundingBox.minZ -= VillageGround.SLOPE;
            this.boundingBox.maxX += VillageGround.SLOPE;
            this.boundingBox.maxZ += VillageGround.SLOPE;
        }

        @Override
        public void generateStructure(World world, Random random, StructureBoundingBox area) {
            List<StructureBoundingBox> boxes = new ArrayList<>();
            for (Object component : this.components)
                if (component instanceof CampPiece piece && !piece.isTree()) boxes.add(piece.getBoundingBox());
            VillageGround.level(world, area, boxes, this.ground + 1);
            super.generateStructure(world, random, area);
        }

        @Override
        public void func_143022_a(NBTTagCompound tag) {
            super.func_143022_a(tag);
            tag.setInteger("Ground", this.ground);
        }

        @Override
        public void func_143017_b(NBTTagCompound tag) {
            super.func_143017_b(tag);
            this.ground = tag.getInteger("Ground");
        }
    }

    MapGenCamp(World world) {
        this.worldObj = world;
    }

    /** Plans the camps around a chunk and places the parts that lie in it. */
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
        return CampBiome.find(this.worldObj, chunkX, chunkZ) != null;
    }

    @Override
    protected StructureStart getStructureStart(int chunkX, int chunkZ) {
        return new Start(this.worldObj, this.rand, chunkX, chunkZ, CampBiome.find(this.worldObj, chunkX, chunkZ));
    }
}
