package com.marrybye.retromcrenewed.modules.commands.block;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.commands.nbt.NbtTools;

/** A block with its metadata and the NBT of its tile entity. */
public final class BlockInput {

    public final Block block;
    /** -1 if none was given, which matters for tests. */
    private final int metadata;
    public final NBTTagCompound tag;

    BlockInput(Block block, int metadata, NBTTagCompound tag) {
        this.block = block;
        this.metadata = metadata;
        this.tag = tag;
    }

    public int getMetadata() {
        return Math.max(this.metadata, 0);
    }

    public boolean matches(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) != this.block) return false;
        if (this.metadata >= 0 && world.getBlockMetadata(x, y, z) != this.metadata) return false;
        if (this.tag == null) return true;
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile == null) return false;
        NBTTagCompound data = new NBTTagCompound();
        tile.writeToNBT(data);
        return NbtTools.matches(this.tag, data);
    }

    /** Returns whether anything has changed. Strict placement does not tell the neighbours. */
    public boolean place(World world, int x, int y, int z, boolean strict) {
        boolean changed = world.setBlock(x, y, z, this.block, getMetadata(), 2);
        // Blocks like chests turn themselves when they are placed.
        if (changed && this.metadata >= 0) world.setBlockMetadataWithNotify(x, y, z, this.metadata, 2);
        if (this.tag != null) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile != null) {
                NBTTagCompound before = new NBTTagCompound();
                tile.writeToNBT(before);
                NBTTagCompound after = (NBTTagCompound) before.copy();
                NbtTools.merge(after, this.tag);
                after.setInteger("x", x);
                after.setInteger("y", y);
                after.setInteger("z", z);
                if (!after.equals(before)) {
                    tile.readFromNBT(after);
                    tile.markDirty();
                    world.markBlockForUpdate(x, y, z);
                    changed = true;
                }
            }
        }
        if (changed && !strict) world.notifyBlockChange(x, y, z, this.block);
        return changed;
    }
}
