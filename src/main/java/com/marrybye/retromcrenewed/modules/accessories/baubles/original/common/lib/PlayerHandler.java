package com.marrybye.retromcrenewed.modules.accessories.baubles.original.common.lib;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;
import com.marrybye.retromcrenewed.modules.accessories.baubles.original.common.container.InventoryBaubles;

public class PlayerHandler {

    public static InventoryBaubles getPlayerBaubles(EntityPlayer player) {
        PlayerAccessories accessories = PlayerAccessories.get(player);
        if (accessories.baubles == null) accessories.baubles = new InventoryBaubles(player);
        return (InventoryBaubles) accessories.baubles;
    }

    public static void setPlayerBaubles(EntityPlayer player, InventoryBaubles inventory) {
        PlayerAccessories.get(player).baubles = inventory;
    }

    public static void clearPlayerBaubles(EntityPlayer player) {
        PlayerAccessories.get(player).baubles = null;
    }

    /** The files of Baubles, which some mods write themselves. */
    public static void savePlayerBaubles(EntityPlayer player, File file, File backup) {
        if (player == null || player.worldObj.isRemote || file == null) return;
        NBTTagCompound tag = new NBTTagCompound();
        getPlayerBaubles(player).saveNBT(tag);
        try (FileOutputStream out = new FileOutputStream(file)) {
            CompressedStreamTools.writeCompressed(tag, out);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot write " + file, e);
        }
    }

    public static void loadPlayerBaubles(EntityPlayer player, File file, File backup) {
        if (player == null || player.worldObj.isRemote) return;
        File source = file != null && file.exists() ? file : backup;
        if (source == null || !source.exists()) return;
        try (FileInputStream in = new FileInputStream(source)) {
            InventoryBaubles inventory = new InventoryBaubles(player);
            inventory.readNBT(CompressedStreamTools.readCompressed(in));
            setPlayerBaubles(player, inventory);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + source, e);
        }
    }
}
