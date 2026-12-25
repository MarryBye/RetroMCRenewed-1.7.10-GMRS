package com.marrybye.retromcrenewed.modules.village.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureStart;

import com.marrybye.retromcrenewed.common.world.StructurePlaces;

/** Structure that vanilla spreads over a grid of regions with one attempt each. */
public abstract class MapGenIllagerStructure extends MapGenStructure {

    private final int salt;
    private final int separation;
    private final boolean triangular;

    protected MapGenIllagerStructure(World world, int salt, int separation, boolean triangular) {
        this.worldObj = world;
        this.salt = salt;
        this.separation = separation;
        this.triangular = triangular;
    }

    protected abstract int getSpacing();

    protected abstract boolean isEnabled();

    protected abstract boolean isValidLocation(int chunkX, int chunkZ);

    @Override
    protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ) {
        return this.isEnabled() && StructurePlaces.isRegionStart(
            this.worldObj,
            chunkX,
            chunkZ,
            Math.max(this.getSpacing(), this.separation + 1),
            this.separation,
            this.salt,
            this.triangular) && this.isValidLocation(chunkX, chunkZ);
    }

    /** The box around the whole structure of this kind at a position, or null. */
    public StructureBoundingBox getBoxAt(int x, int y, int z) {
        // Also loads the structures saved with the world.
        this.func_142038_b(x, y, z);
        for (Object value : this.structureMap.values()) {
            StructureStart start = (StructureStart) value;
            if (start.isSizeableStructure() && start.getBoundingBox()
                .isVecInside(x, y, z)) {
                return start.getBoundingBox();
            }
        }
        return null;
    }

    /** The boxes of all structures of this kind that are known so far. */
    List<StructureBoundingBox> getBoxes() {
        // Also loads the structures saved with the world.
        this.func_142038_b(0, 0, 0);
        List<StructureBoundingBox> boxes = new ArrayList<StructureBoundingBox>();
        for (Object value : this.structureMap.values()) {
            StructureStart start = (StructureStart) value;
            if (start.isSizeableStructure()) {
                boxes.add(start.getBoundingBox());
            }
        }
        return boxes;
    }

    /** Plans the structures around a chunk and places the parts that lie in it. */
    public void generate(int chunkX, int chunkZ) {
        this.func_151539_a(null, this.worldObj, chunkX, chunkZ, null);
        Random random = new Random(this.worldObj.getSeed() + this.salt);
        long factorX = random.nextLong() / 2L * 2L + 1L;
        long factorZ = random.nextLong() / 2L * 2L + 1L;
        random.setSeed(chunkX * factorX + chunkZ * factorZ ^ this.worldObj.getSeed());
        this.generateStructuresInChunk(this.worldObj, random, chunkX, chunkZ);
    }
}
