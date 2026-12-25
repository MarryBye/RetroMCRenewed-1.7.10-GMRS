package com.marrybye.retromcrenewed.modules.nether.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeGenBase;

import com.marrybye.retromcrenewed.common.world.NormalNoise;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;

/** The ground of the new biomes: NetherMaterialRules of 26.4. That of the nether wastes stays as 1.7.10 makes it. */
public final class NetherSurface {

    private static final int HEIGHT = 128;
    /** Above it there is only netherrack. */
    private static final int CEILING = HEIGHT - 1 - 5;
    private static final int LAVA_LEVEL = 31;

    private final NormalNoise surface;
    private final NormalNoise patch;
    private final NormalNoise netherrack;
    private final NormalNoise wart;
    private final NormalNoise selector;

    public NetherSurface(long seed) {
        this.surface = new NormalNoise(seed, "surface", -6, 0.9381732587751008D, 1, 1, 1);
        this.patch = new NormalNoise(seed, "patch", -5, 1.637127519350388D, 1, 0, 0, 0, 0, 0.013333333333333334D);
        this.netherrack = new NormalNoise(seed, "netherrack", -3, 1.4659491761370222D, 1, 0, 0, 0.35D);
        this.wart = new NormalNoise(seed, "nether_wart", -3, 1.3827102115748344D, 1, 0, 0, 0.9D);
        this.selector = new NormalNoise(seed, "nether_state_selector", -4, 0.955388882960065D, 1);
    }

    /**
     * @param raw    the chunk before the generator of 1.7.10 changed its surface
     * @param blocks the chunk after it; only the bedrock is kept
     */
    public void replace(int chunkX, int chunkZ, Block[] raw, Block[] blocks, BiomeGenBase[] biomes, Random random) {
        for (int x = 0; x < 16; ++x) {
            for (int z = 0; z < 16; ++z) {
                BiomeGenBase biome = biomes[x + z * 16];
                if (NetherBiomes.isOurs(biome))
                    this.replaceColumn(chunkX * 16 + x, chunkZ * 16 + z, x << 11 | z << 7, biome, raw, blocks, random);
            }
        }
    }

    private void replaceColumn(int x, int z, int column, BiomeGenBase biome, Block[] raw, Block[] blocks,
        Random random) {
        int depth = (int) (this.surface.get(x, 0, z) * 2.75D + 3 + random.nextDouble() * 0.25D);
        boolean hasPatch = this.patch.get(x, 0, z) >= -0.012D;
        boolean first = this.selector.get(x, 0, z) >= 0;
        boolean bare = this.netherrack.get(x, 0, z) >= 0.54D;
        boolean warts = this.wart.get(x, 0, z) >= 1.17D;
        int above = 0;
        for (int y = HEIGHT - 1; y >= 0; --y) {
            int index = column | y;
            if (blocks[index] == Blocks.bedrock) {
                above = raw[index] == null ? 0 : above + 1;
                continue;
            }
            Block block = raw[index];
            blocks[index] = block;
            if (block == null || block.getMaterial() == Material.air) {
                above = 0;
                continue;
            }
            if (block != Blocks.netherrack) continue;
            ++above;
            if (y >= CEILING) continue;
            blocks[index] = this
                .getBlock(biome, y, above, getDepthBelow(raw, column, y), depth, hasPatch, first, bare, warts);
        }
    }

    /** Solid blocks from here down to the next air or lava, this one included. */
    private static int getDepthBelow(Block[] raw, int column, int y) {
        int below = 0;
        while (y >= 0 && raw[column | y] == Blocks.netherrack && below < 16) {
            ++below;
            --y;
        }
        return y < 0 ? Integer.MAX_VALUE : below;
    }

    private Block getBlock(BiomeGenBase biome, int y, int above, int below, int depth, boolean hasPatch, boolean first,
        boolean bare, boolean warts) {
        boolean ceiling = below <= 1 + depth;
        boolean floor = above <= 1 + depth;
        boolean gravel = hasPatch && y + above >= 30 && y + above < 35;
        if (biome == NetherBiomes.basaltDeltas) {
            if (ceiling) return NetherBlocks.basalt;
            if (floor) return gravel ? Blocks.gravel : first ? NetherBlocks.basalt : NetherBlocks.blackstone;
        } else if (biome == NetherBiomes.soulSandValley) {
            Block soul = first ? Blocks.soul_sand : NetherBlocks.soulSoil;
            if (ceiling) return soul;
            if (floor) return gravel ? Blocks.gravel : soul;
        } else if (above <= 1) {
            if (y <= LAVA_LEVEL && depth <= 0) return Blocks.lava;
            if (bare || y < LAVA_LEVEL) return Blocks.netherrack;
            if (biome == NetherBiomes.warpedForest)
                return warts ? NetherBlocks.warpedWartBlock : NetherBlocks.warpedNylium;
            return warts ? NetherBlocks.netherWartBlock : NetherBlocks.crimsonNylium;
        }
        return Blocks.netherrack;
    }
}
