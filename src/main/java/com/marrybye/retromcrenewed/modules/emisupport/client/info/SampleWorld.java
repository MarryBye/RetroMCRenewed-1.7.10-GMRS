package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.profiler.Profiler;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.IChunkProvider;

/**
 * An empty place where mobs can be asked what they drop. It says that it is a server, because mobs drop nothing on a
 * client, and nothing that appears in it stays.
 */
public class SampleWorld extends World {

    private final Chunk nothing;

    protected SampleWorld() {
        super(
            null,
            "samples",
            new WorldProviderSurface(),
            new WorldSettings(0, WorldSettings.GameType.SURVIVAL, false, false, WorldType.DEFAULT),
            new Profiler());
        this.difficultySetting = EnumDifficulty.NORMAL;
        this.provider.worldObj = this;
        this.nothing = new EmptyChunk(this, 0, 0);
    }

    @Override
    protected IChunkProvider createChunkProvider() {
        return null;
    }

    @Override
    protected int func_152379_p() {
        return 0;
    }

    @Override
    public Entity getEntityByID(int id) {
        return null;
    }

    @Override
    public Chunk getChunkFromChunkCoords(int x, int z) {
        return this.nothing;
    }

    @Override
    protected boolean chunkExists(int x, int z) {
        return false;
    }

    @Override
    public boolean blockExists(int x, int y, int z) {
        return false;
    }

    @Override
    public Block getBlock(int x, int y, int z) {
        return Blocks.air;
    }

    @Override
    public int getBlockMetadata(int x, int y, int z) {
        return 0;
    }

    @Override
    public TileEntity getTileEntity(int x, int y, int z) {
        return null;
    }

    @Override
    public boolean setBlock(int x, int y, int z, Block block, int meta, int flags) {
        return false;
    }

    @Override
    public BiomeGenBase getBiomeGenForCoords(int x, int z) {
        return BiomeGenBase.plains;
    }

    @Override
    public BiomeGenBase getBiomeGenForCoordsBody(int x, int z) {
        return BiomeGenBase.plains;
    }

    @Override
    public boolean spawnEntityInWorld(Entity entity) {
        return false;
    }

    @Override
    public void playSoundAtEntity(Entity entity, String name, float volume, float pitch) {}

    @Override
    public WorldSavedData loadItemData(Class<? extends WorldSavedData> type, String name) {
        return null;
    }

    @Override
    public void setItemData(String name, WorldSavedData data) {}
}
