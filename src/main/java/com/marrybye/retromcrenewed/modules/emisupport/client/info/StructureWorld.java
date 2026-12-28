package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.api.info.Multiblock;

/** Holds one structure, so that its blocks see each other while they are drawn. */
public final class StructureWorld extends SampleWorld {

    private static final int BRIGHT = 15 << 20 | 15 << 4;

    private final Map<Long, Multiblock.State> blocks = new HashMap<>();
    private final Map<Long, TileEntity> tiles = new HashMap<>();
    /** Higher blocks are not there. */
    private int top = Integer.MAX_VALUE;

    public StructureWorld(Collection<Multiblock.Cell> cells) {
        for (Multiblock.Cell cell : cells)
            if (!cell.states.isEmpty()) this.blocks.put(key(cell.x, cell.y, cell.z), cell.states.get(0));
        for (Multiblock.Cell cell : cells) if (!cell.states.isEmpty()) this.addTile(cell, cell.states.get(0));
    }

    private static long key(int x, int y, int z) {
        return (x & 0x1FFFFFL) << 42 | (y & 0x1FFFFFL) << 21 | z & 0x1FFFFFL;
    }

    private void addTile(Multiblock.Cell cell, Multiblock.State state) {
        if (!state.block.hasTileEntity(state.meta)) return;
        try {
            TileEntity tile = state.block.createTileEntity(this, state.meta);
            if (tile == null) return;
            tile.setWorldObj(this);
            tile.xCoord = cell.x;
            tile.yCoord = cell.y;
            tile.zCoord = cell.z;
            tile.blockType = state.block;
            tile.blockMetadata = state.meta;
            cell.prepare(tile);
            this.tiles.put(key(cell.x, cell.y, cell.z), tile);
        } catch (RuntimeException e) {
            LogManager.getLogger("RetroMC Renewed")
                .debug("A block of a structure has no tile entity in EMI", e);
        }
    }

    public void setTop(int y) {
        this.top = y;
    }

    public List<TileEntity> getTiles() {
        List<TileEntity> shown = new ArrayList<>();
        for (TileEntity tile : this.tiles.values()) if (tile.yCoord <= this.top) shown.add(tile);
        return shown;
    }

    /** One that cannot be drawn. */
    public void forget(TileEntity tile) {
        this.tiles.values()
            .remove(tile);
    }

    private Multiblock.State getState(int x, int y, int z) {
        return y > this.top ? null : this.blocks.get(key(x, y, z));
    }

    @Override
    public boolean blockExists(int x, int y, int z) {
        return true;
    }

    @Override
    public Block getBlock(int x, int y, int z) {
        Multiblock.State state = this.getState(x, y, z);
        return state == null ? Blocks.air : state.block;
    }

    @Override
    public int getBlockMetadata(int x, int y, int z) {
        Multiblock.State state = this.getState(x, y, z);
        return state == null ? 0 : state.meta;
    }

    @Override
    public TileEntity getTileEntity(int x, int y, int z) {
        return y > this.top ? null : this.tiles.get(key(x, y, z));
    }

    @Override
    public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean otherwise) {
        return this.getBlock(x, y, z)
            .isSideSolid(this, x, y, z, side);
    }

    @Override
    public int getLightBrightnessForSkyBlocks(int x, int y, int z, int least) {
        return BRIGHT;
    }

    @Override
    public float getLightBrightness(int x, int y, int z) {
        return 1;
    }
}
