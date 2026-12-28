package com.marrybye.retromcrenewed.bridges.mods.client.structurelib;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.emisupport.client.info.SampleWorld;

/**
 * An empty world in which a machine can build itself. It thinks that it is on the server, or nothing would be placed.
 */
public final class BuildWorld extends SampleWorld {

    /** Messages about what happens in here must not reach the players in a real one. */
    private static final int NOWHERE = Integer.MIN_VALUE + 7;

    static final class Place {

        final Block block;
        int meta;
        TileEntity tile;

        private Place(Block block, int meta) {
            this.block = block;
            this.meta = meta;
        }
    }

    final Map<ChunkCoordinates, Place> places = new LinkedHashMap<>();

    BuildWorld() {
        this.isRemote = false;
        this.provider.dimensionId = NOWHERE;
    }

    private Place find(int x, int y, int z) {
        return this.places.get(new ChunkCoordinates(x, y, z));
    }

    @Override
    public boolean setBlock(int x, int y, int z, Block block, int meta, int flags) {
        ChunkCoordinates at = new ChunkCoordinates(x, y, z);
        if (block == Blocks.air) return this.places.remove(at) != null;
        Place place = new Place(block, meta);
        this.places.put(at, place);
        if (block.hasTileEntity(meta)) this.setTileEntity(x, y, z, block.createTileEntity(this, meta));
        return true;
    }

    @Override
    public boolean setBlockMetadataWithNotify(int x, int y, int z, int meta, int flags) {
        Place place = this.find(x, y, z);
        if (place == null) return false;
        place.meta = meta;
        if (place.tile != null) place.tile.blockMetadata = meta;
        return true;
    }

    @Override
    public void setTileEntity(int x, int y, int z, TileEntity tile) {
        Place place = this.find(x, y, z);
        if (place == null || tile == null) return;
        tile.setWorldObj(this);
        tile.xCoord = x;
        tile.yCoord = y;
        tile.zCoord = z;
        tile.blockType = place.block;
        tile.blockMetadata = place.meta;
        place.tile = tile;
    }

    @Override
    public void removeTileEntity(int x, int y, int z) {
        Place place = this.find(x, y, z);
        if (place != null) place.tile = null;
    }

    @Override
    public boolean blockExists(int x, int y, int z) {
        return true;
    }

    @Override
    public Block getBlock(int x, int y, int z) {
        Place place = this.find(x, y, z);
        return place == null ? Blocks.air : place.block;
    }

    @Override
    public int getBlockMetadata(int x, int y, int z) {
        Place place = this.find(x, y, z);
        return place == null ? 0 : place.meta;
    }

    @Override
    public TileEntity getTileEntity(int x, int y, int z) {
        Place place = this.find(x, y, z);
        return place == null ? null : place.tile;
    }

    @Override
    public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean otherwise) {
        return this.getBlock(x, y, z)
            .isSideSolid(this, x, y, z, side);
    }
}
