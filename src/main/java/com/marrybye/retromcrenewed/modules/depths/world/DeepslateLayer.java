package com.marrybye.retromcrenewed.modules.depths.world;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.MapGenBase;

import com.marrybye.retromcrenewed.modules.depths.DepthsBlocks;
import com.marrybye.retromcrenewed.modules.depths.DepthsConfig;

/** The last rule of 26.4 {@code overworld/underground}: a vertical gradient from deepslate to stone. */
public class DeepslateLayer extends MapGenBase {

    static final int GRADIENT = 8;

    private final MapGenBase original;

    public DeepslateLayer(MapGenBase original) {
        this.original = original;
    }

    @Override
    public void func_151539_a(IChunkProvider provider, World world, int chunkX, int chunkZ, Block[] blocks) {
        this.original.func_151539_a(provider, world, chunkX, chunkZ, blocks);
        if (!DepthsConfig.generateDeepslate || world.provider.dimensionId != 0 || blocks == null) return;
        int height = blocks.length / 256;
        int top = Math.min(height, DepthsConfig.deepslateHeight + GRADIENT);
        for (int column = 0; column < 256; column++) {
            for (int y = 0; y < top; y++) {
                int index = column * height + y;
                if (blocks[index] == Blocks.stone
                    && isDeep(world, chunkX * 16 + (column >> 4), y, chunkZ * 16 + (column & 15)))
                    blocks[index] = DepthsBlocks.deepslate;
            }
        }
    }

    /** Whether the stone here is deepslate; the same answer every time. */
    static boolean isDeep(World world, int x, int y, int z) {
        int above = y - DepthsConfig.deepslateHeight;
        return above <= 0 || above < GRADIENT && random(world.getSeed(), x, y, z) >= (float) above / GRADIENT;
    }

    /** From 0 to 1, for a place and not for a turn. */
    static float random(long seed, int x, int y, int z) {
        long hash = seed ^ x * 3129871L ^ z * 116129781L ^ y * 42317861L;
        hash = (hash ^ hash >>> 33) * 0xFF51AFD7ED558CCDL;
        hash = (hash ^ hash >>> 33) * 0xC4CEB9FE1A85EC53L;
        return (hash >>> 40) / (float) (1 << 24);
    }
}
