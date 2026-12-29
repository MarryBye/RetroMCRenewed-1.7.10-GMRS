package com.marrybye.retromcrenewed.modules.carry.client;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

/** One block with nothing around it, in the light of its place. */
final class SingleBlock implements IBlockAccess {

    private final World world;
    private final Block block;
    private final int x;
    private final int y;
    private final int z;

    SingleBlock(World world, Block block, int x, int y, int z) {
        this.world = world;
        this.block = block;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public Block getBlock(int blockX, int blockY, int blockZ) {
        return blockX == this.x && blockY == this.y && blockZ == this.z ? this.block : Blocks.air;
    }

    @Override
    public int getBlockMetadata(int blockX, int blockY, int blockZ) {
        return 0;
    }

    @Override
    public TileEntity getTileEntity(int blockX, int blockY, int blockZ) {
        return null;
    }

    @Override
    public int getLightBrightnessForSkyBlocks(int blockX, int blockY, int blockZ, int blockLight) {
        return this.world.getLightBrightnessForSkyBlocks(this.x, this.y, this.z, blockLight);
    }

    @Override
    public int isBlockProvidingPowerTo(int blockX, int blockY, int blockZ, int side) {
        return 0;
    }

    @Override
    public boolean isAirBlock(int blockX, int blockY, int blockZ) {
        return getBlock(blockX, blockY, blockZ) == Blocks.air;
    }

    @Override
    public BiomeGenBase getBiomeGenForCoords(int blockX, int blockZ) {
        return this.world.getBiomeGenForCoords(this.x, this.z);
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
    public boolean isSideSolid(int blockX, int blockY, int blockZ, ForgeDirection side, boolean otherwise) {
        return false;
    }
}
