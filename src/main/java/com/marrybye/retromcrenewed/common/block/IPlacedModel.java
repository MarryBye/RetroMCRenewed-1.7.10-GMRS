package com.marrybye.retromcrenewed.common.block;

import java.util.function.ObjIntConsumer;

import net.minecraft.world.IBlockAccess;

/** A block drawn from a 26.4 JSON model in {@code assets/retromcrenewed/models/block}. */
public interface IPlacedModel {

    /**
     * Model name, or null to draw nothing.
     *
     * @param world null when the block is drawn as an item
     */
    String getModel(IBlockAccess world, int x, int y, int z, int meta);

    /** Quarter turns around X in the low two bits and around Y in the next two, like a blockstate variant. */
    default int getModelRotation(int meta) {
        return 0;
    }

    /** Largest horizontal shift of a randomly placed model, 26.4 {@code OffsetType.XZ}; 0 keeps it centred. */
    default double getMaxOffset() {
        return 0.0D;
    }

    /** Colour of the faces with a {@code tintindex}. Only called on the client. */
    default int getTint(IBlockAccess world, int x, int y, int z, int index) {
        return 0xFFFFFF;
    }

    /** 26.4 {@code Mth.getSeed}, the source of the model shift. */
    static long offsetSeed(int x, int z) {
        long seed = (long) (x * 3129871) ^ z * 116129781L;
        seed = seed * seed * 42317861L + seed * 11L;
        return seed >> 16;
    }

    default double getOffsetX(int x, int z) {
        double max = getMaxOffset();
        return Math.max(-max, Math.min(max, ((offsetSeed(x, z) & 15L) / 15.0D - 0.5D) * 0.5D));
    }

    default double getOffsetZ(int x, int z) {
        double max = getMaxOffset();
        return Math.max(-max, Math.min(max, ((offsetSeed(x, z) >> 8 & 15L) / 15.0D - 0.5D) * 0.5D));
    }

    /** Gives every model of this place, for blocks that consist of several like a multipart blockstate. */
    default void forEachModel(IBlockAccess world, int x, int y, int z, int meta, ObjIntConsumer<String> models) {
        models.accept(getModel(world, x, y, z, meta), getModelRotation(meta));
    }
}
