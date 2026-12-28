package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.marrybye.retromcrenewed.api.info.Multiblock;

/**
 * Structures of other mods, in {@code multiblocks/<mod>.json}, see {@link ModFiles}. Each has an {@code icon}, the
 * {@code blocks} for its letters, its {@code layers} from below and, if it needs them, {@code with} (tools),
 * {@code makes} and {@code nbt} for the tile entities of a letter. The name is {@code multiblock.<mod>.<structure>} in
 * the language files, or else that of the icon, and {@code .note} says more.
 */
public final class MultiblockFiles {

    private MultiblockFiles() {}

    public static List<Multiblock> read() {
        List<Multiblock> all = new ArrayList<>();
        ModFiles.read("multiblocks", (id, json) -> all.add(parse(id, json)));
        return all;
    }

    private static Multiblock parse(String id, JsonObject json) {
        Multiblock structure = Multiblock.of(
            id,
            ModFiles.toItem(
                json.get("icon")
                    .getAsString()));
        String name = "multiblock." + id;
        if (StatCollector.canTranslate(name)) structure.name(name);
        if (StatCollector.canTranslate(name + ".note")) structure.note(name + ".note");
        for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("blocks")
            .entrySet()) {
            List<Multiblock.State> states = new ArrayList<>();
            for (String block : ModFiles.toTexts(entry.getValue())) states.add(toState(block));
            structure.where(
                entry.getKey()
                    .charAt(0),
                states.toArray(new Multiblock.State[0]));
        }
        if (json.has("nbt")) for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("nbt")
            .entrySet()) {
                NBTTagCompound data = toNbt(
                    entry.getValue()
                        .getAsString());
                structure.tile(
                    entry.getKey()
                        .charAt(0),
                    tile -> give(tile, data));
            }
        for (JsonElement layer : json.getAsJsonArray("layers")) structure.layer(
            ModFiles.toTexts(layer)
                .toArray(new String[0]));
        for (String tool : ModFiles.toTexts(json.get("with"))) structure.with(ModFiles.toItem(tool));
        for (String made : ModFiles.toTexts(json.get("makes"))) structure.makes(ModFiles.toItem(made));
        return structure;
    }

    private static NBTTagCompound toNbt(String text) {
        try {
            return (NBTTagCompound) JsonToNBT.func_150315_a(text);
        } catch (NBTException e) {
            throw new IllegalArgumentException(text, e);
        }
    }

    /** Everything else stays as the tile entity has it. */
    private static void give(TileEntity tile, NBTTagCompound data) {
        NBTTagCompound all = new NBTTagCompound();
        tile.writeToNBT(all);
        for (Object key : data.func_150296_c()) all.setTag((String) key, data.getTag((String) key));
        tile.readFromNBT(all);
    }

    private static Multiblock.State toState(String text) {
        Block block = (Block) Block.blockRegistry.getObject(ModFiles.getName(text));
        // The registry gives air for what it does not know.
        if (!Block.blockRegistry.containsKey(ModFiles.getName(text)))
            throw new IllegalArgumentException("no block " + text);
        return new Multiblock.State(block, ModFiles.getNumber(text));
    }
}
