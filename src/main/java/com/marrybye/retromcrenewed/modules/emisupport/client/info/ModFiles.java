package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;

/**
 * Files about other mods, {@code <folder>/<mod>.json}, which are only read if the mod is there. Resource packs can
 * bring
 * files for further mods. Blocks and items are written as {@code name@number}.
 */
public final class ModFiles {

    private ModFiles() {}

    /** @param parse gets everything in the files with {@code <mod>.<name>} */
    public static void read(String folder, BiConsumer<String, JsonObject> parse) {
        for (ModContainer mod : Loader.instance()
            .getActiveModList()) {
            String id = mod.getModId()
                .toLowerCase(Locale.ROOT);
            JsonObject file = open(new ResourceLocation("retromcrenewed", folder + "/" + id + ".json"));
            if (file == null) continue;
            for (Map.Entry<String, JsonElement> entry : file.entrySet()) try {
                parse.accept(
                    id + "." + entry.getKey(),
                    entry.getValue()
                        .getAsJsonObject());
            } catch (RuntimeException e) {
                // Another version of the mod may lack some of the blocks.
                LogManager.getLogger("RetroMC Renewed")
                    .warn("{} of {} in {} is not known: {}", entry.getKey(), id, folder, e.toString());
            }
        }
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

    /** One text or several; nothing if there is no such entry. */
    public static List<String> toTexts(JsonElement element) {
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

    public static ItemStack toItem(String text) {
        Item item = (Item) Item.itemRegistry.getObject(getName(text));
        if (item == null) throw new IllegalArgumentException("no item " + text);
        return new ItemStack(item, 1, getNumber(text));
    }
}
