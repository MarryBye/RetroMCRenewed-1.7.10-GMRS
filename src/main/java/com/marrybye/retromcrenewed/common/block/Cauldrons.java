package com.marrybye.retromcrenewed.common.block;

import net.minecraft.block.BlockCauldron;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * What a cauldron holds. 26.4 has a block for each content; here all of them are the one of 1.7.10, whose metadata has
 * the level in its lower two bits, as always, and the content in the upper two.
 */
public final class Cauldrons {

    public static final int WATER = 0;
    public static final int LAVA = 1;
    public static final int POWDER_SNOW = 2;
    public static final int POTION = 3;
    public static final int FULL = 3;

    private Cauldrons() {}

    public static int getLevel(int meta) {
        return meta & 3;
    }

    public static int getContent(int meta) {
        return meta >> 2 & 3;
    }

    /** @return the level of the water, 0 if the block is no cauldron or holds something else */
    public static int getWater(IBlockAccess world, int x, int y, int z) {
        if (!(world.getBlock(x, y, z) instanceof BlockCauldron)) return 0;
        int meta = world.getBlockMetadata(x, y, z);
        return getContent(meta) == WATER ? getLevel(meta) : 0;
    }

    /** Whether something can be added to a cauldron, which has to be empty or hold the same. */
    public static boolean canAdd(int meta, int content) {
        return getLevel(meta) == 0 || getContent(meta) == content && getLevel(meta) < FULL;
    }

    /** Sets the block again and not only the metadata, so that the light of lava is updated. */
    public static void set(World world, int x, int y, int z, int content, int level) {
        int clamped = Math.max(0, Math.min(level, FULL));
        world.setBlock(x, y, z, world.getBlock(x, y, z), clamped == 0 ? 0 : content << 2 | clamped, 2);
        world.func_147453_f(x, y, z, world.getBlock(x, y, z));
    }
}
