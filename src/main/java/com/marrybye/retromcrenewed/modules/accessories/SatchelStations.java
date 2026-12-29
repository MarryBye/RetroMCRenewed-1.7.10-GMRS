package com.marrybye.retromcrenewed.modules.accessories;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.common.slots.StorageAction;
import com.marrybye.retromcrenewed.modules.accessories.network.AccessoriesNetwork;
import com.marrybye.retromcrenewed.modules.accessories.network.OpenSatchelStation;

import cpw.mods.fml.common.registry.GameRegistry;

/** Stations that can be built into a satchel. They open wherever the player is, as long as it is worn. */
public final class SatchelStations {

    private static final String TAG = "Stations";

    private static final class Station {

        private final String name;
        private final ItemStack block;
        private final Consumer<EntityPlayerMP> opener;

        private Station(String name, ItemStack block, Consumer<EntityPlayerMP> opener) {
            this.name = name;
            this.block = block;
            this.opener = opener;
        }
    }

    private static final List<Station> STATIONS = new ArrayList<>();

    private SatchelStations() {}

    /** @param name saved in the satchel */
    public static void add(String name, ItemStack block, Consumer<EntityPlayerMP> opener) {
        STATIONS.add(new Station(name, block, opener));
        GameRegistry.addRecipe(new SatchelStationRecipe(name, block));
    }

    public static boolean has(ItemStack satchel, String name) {
        return satchel.hasTagCompound() && satchel.getTagCompound()
            .getCompoundTag(TAG)
            .getBoolean(name);
    }

    static ItemStack build(ItemStack satchel, String name) {
        ItemStack result = satchel.copy();
        result.stackSize = 1;
        if (!result.hasTagCompound()) result.setTagCompound(new NBTTagCompound());
        NBTTagCompound stations = result.getTagCompound()
            .getCompoundTag(TAG);
        stations.setBoolean(name, true);
        result.getTagCompound()
            .setTag(TAG, stations);
        return result;
    }

    /** The blocks of what is built in. */
    public static List<ItemStack> getBlocks(ItemStack satchel) {
        List<ItemStack> blocks = new ArrayList<>();
        for (Station station : STATIONS) if (has(satchel, station.name)) blocks.add(station.block);
        return blocks;
    }

    static List<StorageAction> getActions(ItemStack satchel) {
        List<StorageAction> actions = new ArrayList<>();
        for (Station station : STATIONS) {
            if (has(satchel, station.name)) actions.add(
                new StorageAction(
                    station.block,
                    () -> AccessoriesNetwork.INSTANCE.sendToServer(new OpenSatchelStation(station.name))));
        }
        return actions;
    }

    public static boolean isWorn(EntityPlayer player, String name) {
        for (Slot slot : HeldSlots.getWorn(player)) {
            if (AccessoryItems.isSatchel(slot.getStack()) && has(slot.getStack(), name)) return true;
        }
        return false;
    }

    public static void open(EntityPlayerMP player, String name) {
        for (Station station : STATIONS) if (station.name.equals(name) && isWorn(player, name)) {
            station.opener.accept(player);
            return;
        }
    }
}
