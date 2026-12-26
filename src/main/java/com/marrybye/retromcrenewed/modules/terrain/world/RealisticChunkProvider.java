package com.marrybye.retromcrenewed.modules.terrain.world;

import java.util.BitSet;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderGenerate;

import com.marrybye.retromcrenewed.modules.terrain.shape.ChunkTerrain;

/** Vanilla generator with Tectonic terrain. Surfaces, carvers, structures and decoration stay vanilla. */
public final class RealisticChunkProvider extends ChunkProviderGenerate {

    private static final int HEIGHT = 256;
    /** Open blocks below this much solid ground are caves, not part of the surface. */
    private static final int CAVE_COVER = 8;

    private final ChunkTerrain terrain;
    private byte[] materials;
    private final BitSet caves = new BitSet(HEIGHT * HEIGHT);

    public RealisticChunkProvider(World world, long seed, boolean structures, ChunkTerrain terrain) {
        super(world, seed, structures);
        this.terrain = terrain;
    }

    /** Fills the chunk with stone and fluids. Caves are closed for now, see {@link #replaceBlocksForBiome}. */
    @Override
    public void func_147424_a(int chunkX, int chunkZ, Block[] blocks) {
        materials = terrain.generate(chunkX, chunkZ);
        caves.clear();
        for (int column = 0; column < blocks.length; column += HEIGHT) {
            int cover = 0;
            for (int y = HEIGHT - 1; y >= 0; y--) {
                int index = column + y;
                byte material = materials[index];
                if (material == ChunkTerrain.STONE) {
                    cover++;
                    blocks[index] = Blocks.stone;
                } else if (cover >= CAVE_COVER) {
                    caves.set(index);
                    blocks[index] = Blocks.stone;
                } else {
                    cover = 0;
                    blocks[index] = block(material);
                }
            }
        }
    }

    /** Biomes cover every open floor with grass or sand, so caves are opened only after the surface is done. */
    @Override
    public void replaceBlocksForBiome(int chunkX, int chunkZ, Block[] blocks, byte[] metadata, BiomeGenBase[] biomes) {
        super.replaceBlocksForBiome(chunkX, chunkZ, blocks, metadata, biomes);
        for (int i = caves.nextSetBit(0); i >= 0; i = caves.nextSetBit(i + 1)) {
            if (blocks[i] != Blocks.bedrock) {
                blocks[i] = block(materials[i]);
                metadata[i] = 0;
            }
        }
        materials = null;
        supportLooseBlocks(blocks, metadata);
        coolLava(blocks);
    }

    /**
     * Lava next to water becomes obsidian. 1.21 leaves that to block updates, but in 1.7.10 one update runs through the
     * whole lava surface recursively, and under a flooded cave it is large enough to overflow the stack.
     */
    private static void coolLava(Block[] blocks) {
        for (int i = 0; i < blocks.length; i++) {
            if (blocks[i] == Blocks.lava && touchesWater(blocks, i)) {
                blocks[i] = Blocks.obsidian;
            }
        }
    }

    /** Checks the block above and the four sides, the directions water can flow from. */
    private static boolean touchesWater(Block[] blocks, int index) {
        int y = index & HEIGHT - 1;
        int z = index / HEIGHT & 15;
        int x = index / HEIGHT >> 4;
        return y < HEIGHT - 1 && blocks[index + 1] == Blocks.water || z > 0 && blocks[index - HEIGHT] == Blocks.water
            || z < 15 && blocks[index + HEIGHT] == Blocks.water
            || x > 0 && blocks[index - 16 * HEIGHT] == Blocks.water
            || x < 15 && blocks[index + 16 * HEIGHT] == Blocks.water;
    }

    /** Sand and gravel above an opening become solid, as in 1.21, instead of falling when something touches them. */
    private static void supportLooseBlocks(Block[] blocks, byte[] metadata) {
        for (int i = 1; i < blocks.length; i++) {
            if (blocks[i - 1] != null || (i & HEIGHT - 1) == 0) {
                continue;
            }
            if (blocks[i] == Blocks.sand) {
                // Metadata 1 is red sand, which has no sandstone in 1.7.10. Orange clay has its colour.
                blocks[i] = metadata[i] == 1 ? Blocks.stained_hardened_clay : Blocks.sandstone;
            } else if (blocks[i] == Blocks.gravel) {
                blocks[i] = Blocks.stone;
            }
        }
    }

    private static Block block(byte material) {
        switch (material) {
            case ChunkTerrain.STONE:
                return Blocks.stone;
            case ChunkTerrain.WATER:
                return Blocks.water;
            case ChunkTerrain.LAVA:
                return Blocks.lava;
            default:
                return null;
        }
    }
}
