package com.marrybye.retromcrenewed.modules.carry;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/** A block that was picked up, with its tile entity. It never changes. */
public final class CarriedBlock {

    private static final String BLOCK = "Block";
    private static final String META = "Meta";
    private static final String ITEM = "Item";
    private static final String TILE = "Tile";

    public final Block block;
    public final int meta;
    /** What the block looks like in the hands, and what it is when it falls down. */
    public final ItemStack item;
    private final NBTTagCompound tile;

    public CarriedBlock(Block block, int meta, ItemStack item, NBTTagCompound tile) {
        this.block = block;
        this.meta = meta;
        this.item = item;
        this.tile = tile;
    }

    /** For the place where it is put down now. */
    public NBTTagCompound getTile(int x, int y, int z) {
        NBTTagCompound tag = (NBTTagCompound) this.tile.copy();
        tag.setInteger("x", x);
        tag.setInteger("y", y);
        tag.setInteger("z", z);
        return tag;
    }

    /** The block as an item and everything in it. */
    public List<ItemStack> getDrops() {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(this.item.copy());
        if (TileEntity.createAndLoadEntity(getTile(0, 0, 0)) instanceof IInventory inventory) {
            for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (stack != null) drops.add(stack);
            }
        }
        return drops;
    }

    public NBTTagCompound write() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString(BLOCK, Block.blockRegistry.getNameForObject(this.block));
        tag.setByte(META, (byte) this.meta);
        tag.setTag(ITEM, this.item.writeToNBT(new NBTTagCompound()));
        tag.setTag(TILE, this.tile);
        return tag;
    }

    /** Null if there is nothing, or if the mod of the block is gone, as it is with blocks in the world. */
    public static CarriedBlock read(NBTTagCompound tag) {
        ItemStack item = ItemStack.loadItemStackFromNBT(tag.getCompoundTag(ITEM));
        if (item == null || !Block.blockRegistry.containsKey(tag.getString(BLOCK))) return null;
        return new CarriedBlock(
            (Block) Block.blockRegistry.getObject(tag.getString(BLOCK)),
            tag.getByte(META),
            item,
            tag.getCompoundTag(TILE));
    }
}
