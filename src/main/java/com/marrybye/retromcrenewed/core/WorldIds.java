package com.marrybye.retromcrenewed.core;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.event.world.WorldEvent;

import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Numbers that belong to one world: ids that blocks had before they were merged, and the damage of items that are made
 * of
 * the blocks of other mods.
 */
public class WorldIds extends WorldSavedData {

    private static final String NAME = "retromcrenewed_ids";

    /** Found in the world that is just being loaded, before its data can be reached. */
    private static final Map<Integer, String> FOUND_BLOCKS = new HashMap<>();
    private static final Map<Integer, String> FOUND_ITEMS = new HashMap<>();

    private final Map<Integer, String> blocks = new HashMap<>();
    private final Map<Integer, String> items = new HashMap<>();
    private final Map<String, Integer> materials = new LinkedHashMap<>();

    public WorldIds(String name) {
        super(name);
    }

    static void startWorld() {
        FOUND_BLOCKS.clear();
        FOUND_ITEMS.clear();
    }

    static void addFound(boolean isBlock, int id, String name) {
        (isBlock ? FOUND_BLOCKS : FOUND_ITEMS).put(id, name);
    }

    /** Comes before any chunk or player of the world is read. */
    public static final class Loader {

        @SubscribeEvent
        public void onLoad(WorldEvent.Load event) {
            World world = event.world;
            if (world.isRemote || world.provider.dimensionId != 0) return;
            WorldIds ids = (WorldIds) world.mapStorage.loadData(WorldIds.class, NAME);
            if (ids == null) {
                ids = new WorldIds(NAME);
                world.mapStorage.setData(NAME, ids);
            }
            ids.blocks.putAll(FOUND_BLOCKS);
            ids.items.putAll(FOUND_ITEMS);
            startWorld();
            OldWorlds.setIds(ids.blocks, ids.items);
            ShapeMaterials.setForeignNumbers(ids.materials);
            ids.materials.putAll(ShapeMaterials.getForeignNumbers());
            ids.markDirty();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        read(tag.getCompoundTag("Blocks"), this.blocks);
        read(tag.getCompoundTag("Items"), this.items);
        NBTTagCompound numbers = tag.getCompoundTag("Materials");
        for (Object name : numbers.func_150296_c())
            this.materials.put((String) name, numbers.getInteger((String) name));
    }

    private static void read(NBTTagCompound tag, Map<Integer, String> ids) {
        for (Object name : tag.func_150296_c()) ids.put(tag.getInteger((String) name), (String) name);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setTag("Blocks", write(this.blocks));
        tag.setTag("Items", write(this.items));
        NBTTagCompound numbers = new NBTTagCompound();
        this.materials.forEach(numbers::setInteger);
        tag.setTag("Materials", numbers);
    }

    private static NBTTagCompound write(Map<Integer, String> ids) {
        NBTTagCompound tag = new NBTTagCompound();
        ids.forEach((id, name) -> tag.setInteger(name, id));
        return tag;
    }
}
