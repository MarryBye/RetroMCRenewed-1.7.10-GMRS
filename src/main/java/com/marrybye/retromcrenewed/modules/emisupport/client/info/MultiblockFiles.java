package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.apache.logging.log4j.LogManager;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.marrybye.retromcrenewed.api.info.Multiblock;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;

/**
 * Structures of other mods, in {@code multiblocks/<mod>.json}. Resource packs can bring files for further mods. Each
 * structure has an {@code icon}, the {@code blocks} for its letters, its {@code layers} from below and, if it needs
 * them, {@code with} (tools), {@code makes} and {@code nbt} for the tile entities of a letter. Blocks and items are
 * {@code name@number}. The name is
 * {@code multiblock.<mod>.<structure>} in the language files, or else that of the icon, and {@code .note} says more.
 */
public final class MultiblockFiles {

    private MultiblockFiles() {}

    public static List<Multiblock> read() {
        List<Multiblock> all = new ArrayList<>();
        for (ModContainer mod : Loader.instance()
            .getActiveModList()) {
            String id = mod.getModId()
                .toLowerCase(Locale.ROOT);
            JsonObject file = open(new ResourceLocation("retromcrenewed", "multiblocks/" + id + ".json"));
            if (file == null) continue;
            for (Map.Entry<String, JsonElement> entry : file.entrySet()) try {
                all.add(
                    parse(
                        id + "." + entry.getKey(),
                        entry.getValue()
                            .getAsJsonObject()));
            } catch (RuntimeException e) {
                // Another version of the mod may lack some of the blocks.
                LogManager.getLogger("RetroMC Renewed")
                    .warn("The structure {} of {} is not known: {}", entry.getKey(), id, e.toString());
            }
        }
        return all;
    }

    private static JsonObject open(ResourceLocation place) {
        IResource resource;
        try {
            resource = Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(place);
        } catch (IOException e) {
            return null;
        }
        try (Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader)
                .getAsJsonObject();
        } catch (IOException | JsonParseException | IllegalStateException e) {
            LogManager.getLogger("RetroMC Renewed")
                .warn("{} cannot be read", place, e);
            return null;
        }
    }

    static Multiblock parse(String id, JsonObject json) {
        Multiblock structure = Multiblock.of(
            id,
            toItem(
                json.get("icon")
                    .getAsString()));
        String name = "multiblock." + id;
        if (StatCollector.canTranslate(name)) structure.name(name);
        if (StatCollector.canTranslate(name + ".note")) structure.note(name + ".note");
        for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("blocks")
            .entrySet()) {
            List<Multiblock.State> states = new ArrayList<>();
            for (String block : toTexts(entry.getValue())) states.add(toState(block));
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
        for (JsonElement layer : json.getAsJsonArray("layers")) structure.layer(toTexts(layer).toArray(new String[0]));
        for (String tool : toTexts(json.get("with"))) structure.with(toItem(tool));
        for (String made : toTexts(json.get("makes"))) structure.makes(toItem(made));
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

    private static List<String> toTexts(JsonElement element) {
        List<String> texts = new ArrayList<>();
        if (element == null) return texts;
        if (element instanceof JsonArray array) for (JsonElement text : array) texts.add(text.getAsString());
        else texts.add(element.getAsString());
        return texts;
    }

    static String getName(String text) {
        int end = text.indexOf('@');
        return end < 0 ? text : text.substring(0, end);
    }

    static int getNumber(String text) {
        int end = text.indexOf('@');
        return end < 0 ? 0 : Integer.parseInt(text.substring(end + 1));
    }

    private static Multiblock.State toState(String text) {
        Block block = (Block) Block.blockRegistry.getObject(getName(text));
        // The registry gives air for what it does not know.
        if (!Block.blockRegistry.containsKey(getName(text))) throw new IllegalArgumentException("no block " + text);
        return new Multiblock.State(block, getNumber(text));
    }

    private static ItemStack toItem(String text) {
        Item item = (Item) Item.itemRegistry.getObject(getName(text));
        if (item == null) throw new IllegalArgumentException("no item " + text);
        return new ItemStack(item, 1, getNumber(text));
    }
}
