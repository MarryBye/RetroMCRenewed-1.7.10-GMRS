package com.marrybye.retromcrenewed.modules.trees.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.trees.EntityFallingTree.Part;

/** Only the blocks of a falling tree, with the light and the colours of the place where it stood. */
class TreeBlocks implements IBlockAccess {

    private final World world;
    private final Map<ChunkCoordinates, Part> parts = new HashMap<>();

    TreeBlocks(World world, int x, int y, int z, Iterable<Part> parts) {
        this.world = world;
        for (Part part : parts) this.parts.put(new ChunkCoordinates(x + part.x, y + part.y, z + part.z), part);
    }

    @Override
    public Block getBlock(int x, int y, int z) {
        Part part = this.parts.get(new ChunkCoordinates(x, y, z));
        return part == null ? Blocks.air : part.block;
    }

    @Override
    public int getBlockMetadata(int x, int y, int z) {
        Part part = this.parts.get(new ChunkCoordinates(x, y, z));
        return part == null ? 0 : part.meta;
    }

    @Override
    public TileEntity getTileEntity(int x, int y, int z) {
        return null;
    }

    @Override
    public int getLightBrightnessForSkyBlocks(int x, int y, int z, int blockLight) {
        return this.world.getLightBrightnessForSkyBlocks(x, y, z, blockLight);
    }

    @Override
    public int isBlockProvidingPowerTo(int x, int y, int z, int side) {
        return 0;
    }

    @Override
    public boolean isAirBlock(int x, int y, int z) {
        return this.getBlock(x, y, z) == Blocks.air;
    }

    @Override
    public BiomeGenBase getBiomeGenForCoords(int x, int z) {
        return this.world.getBiomeGenForCoords(x, z);
    }

    @Override
    public int getHeight() {
        return this.world.getHeight();
    }

    @Override
    public boolean extendedLevelsInChunkCache() {
        return false;
    }

    @Override
    public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean otherwise) {
        return this.getBlock(x, y, z)
            .isSideSolid(this, x, y, z, side);
    }
}
