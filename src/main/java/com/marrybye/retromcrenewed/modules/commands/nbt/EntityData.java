package com.marrybye.retromcrenewed.modules.commands.nbt;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import com.marrybye.retromcrenewed.modules.commands.EntityTags;

/** The NBT of entities for /data, for selectors and for suggestions. */
public final class EntityData {

    private EntityData() {}

    public static NBTTagCompound read(Entity entity) {
        NBTTagCompound data = new NBTTagCompound();
        entity.writeToNBT(data);
        NBTTagList tags = new NBTTagList();
        for (String tag : EntityTags.get(entity)) tags.appendTag(new NBTTagString(tag));
        if (tags.tagCount() > 0) data.setTag("Tags", tags);
        if (entity instanceof EntityPlayer player && player.getCurrentEquippedItem() != null) data.setTag(
            "SelectedItem",
            player.getCurrentEquippedItem()
                .writeToNBT(new NBTTagCompound()));
        return data;
    }

    /** Reads everything but the identity of the entity. */
    public static void write(Entity entity, NBTTagCompound data) {
        UUID id = entity.getUniqueID();
        data.setLong("UUIDMost", id.getMostSignificantBits());
        data.setLong("UUIDLeast", id.getLeastSignificantBits());
        // Forge keeps the tags of /tag in here, so they are written after the rest.
        entity.readFromNBT(data);
        readTags(entity, data);
    }

    public static void readTags(Entity entity, NBTTagCompound data) {
        if (!data.hasKey("Tags", 9)) return;
        NBTTagList list = data.getTagList("Tags", 8);
        Set<String> tags = new LinkedHashSet<>();
        for (int i = 0; i < list.tagCount(); i++) tags.add(list.getStringTagAt(i));
        EntityTags.set(entity, tags);
    }
}
