package com.marrybye.retromcrenewed.modules.commands;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

/** Tags of the command /tag. Forge saves them with the entity; those of players also survive death. */
public final class EntityTags {

    private static final String KEY = "RetroMCTags";
    private static final int MAX_TAGS = 1024;

    private EntityTags() {}

    private static NBTTagCompound data(Entity entity, boolean create) {
        NBTTagCompound data = entity.getEntityData();
        if (!(entity instanceof EntityPlayer)) return data;
        NBTTagCompound persisted = data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        if (create) data.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
        return persisted;
    }

    public static Set<String> get(Entity entity) {
        NBTTagList list = data(entity, false).getTagList(KEY, 8);
        if (list.tagCount() == 0) return Collections.emptySet();
        Set<String> tags = new LinkedHashSet<>();
        for (int i = 0; i < list.tagCount(); i++) tags.add(list.getStringTagAt(i));
        return tags;
    }

    public static void set(Entity entity, Collection<String> tags) {
        NBTTagList list = new NBTTagList();
        for (String tag : tags) list.appendTag(new NBTTagString(tag));
        data(entity, true).setTag(KEY, list);
    }

    public static boolean add(Entity entity, String tag) {
        Set<String> tags = new LinkedHashSet<>(get(entity));
        if (tags.size() >= MAX_TAGS || !tags.add(tag)) return false;
        set(entity, tags);
        return true;
    }

    public static boolean remove(Entity entity, String tag) {
        Set<String> tags = new LinkedHashSet<>(get(entity));
        if (!tags.remove(tag)) return false;
        set(entity, tags);
        return true;
    }
}
