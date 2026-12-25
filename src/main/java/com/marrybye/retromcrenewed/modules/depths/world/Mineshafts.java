package com.marrybye.retromcrenewed.modules.depths.world;

import java.util.Random;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenMesa;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureMineshaftPieces;
import net.minecraft.world.gen.structure.StructureStart;

import com.marrybye.retromcrenewed.mixins.early.depths.MineshaftRoomAccessor;

/** 26.4 {@code MineshaftStructure.generatePiecesAndAdjust} for what 1.7.10 leaves out. */
public final class Mineshafts {

    private static final int SEA_LEVEL = 63;
    /** The first room is planned at this height, and its doors stay there in 1.7.10. */
    private static final int PLANNED_HEIGHT = 50;
    /** Blocks above the sea for each unit of the height of a biome. */
    private static final float BLOCKS_PER_HEIGHT = 17.0F;

    private Mineshafts() {}

    public static void adjust(World world, Random random, StructureStart start, int chunkX, int chunkZ) {
        BiomeGenBase biome = world.getWorldChunkManager()
            .getBiomeGenAt(chunkX * 16 + 8, chunkZ * 16 + 8);
        if (biome instanceof BiomeGenMesa) {
            // The ground does not exist yet, so its height is that of the biome.
            int surface = SEA_LEVEL + (int) (Math.max(0.0F, biome.rootHeight) * BLOCKS_PER_HEIGHT);
            int middle = SEA_LEVEL + random.nextInt(surface - SEA_LEVEL + 1);
            StructureBoundingBox whole = start.getBoundingBox();
            int offset = middle - (whole.minY + (whole.maxY - whole.minY + 1) / 2);
            whole.offset(0, offset, 0);
            for (Object piece : start.getComponents()) {
                ((StructureComponent) piece).getBoundingBox()
                    .offset(0, offset, 0);
                if (piece instanceof IMineshaftPiece shaft) shaft.depths$setMesa();
            }
        }
        for (Object piece : start.getComponents()) {
            if (!(piece instanceof StructureMineshaftPieces.Room room)) continue;
            int offset = room.getBoundingBox().minY - PLANNED_HEIGHT;
            for (StructureBoundingBox entrance : ((MineshaftRoomAccessor) room).depths$getEntrances())
                entrance.offset(0, offset, 0);
        }
    }
}
