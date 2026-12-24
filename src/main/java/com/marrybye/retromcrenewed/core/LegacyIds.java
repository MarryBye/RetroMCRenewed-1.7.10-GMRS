package com.marrybye.retromcrenewed.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.item.Item;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.registry.LegacyNames;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;

import cpw.mods.fml.common.event.FMLMissingMappingsEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Gives the blocks, items and entities in worlds of the merged mods their new names. */
public final class LegacyIds {

    /** Names that changed with the merge. */
    private static final Map<String, String> RENAMED = Collections
        .singletonMap("villagertradesbackport:spawn_egg", "illager_spawn_egg");
    /** Names of removed content, which disappears without a question. */
    private static final Set<String> REMOVED = Collections.singleton("oceansandcaves:sulfur_cube_bucket");

    private LegacyIds() {}

    /** Has to run after the modules have registered their entities. */
    @SuppressWarnings("unchecked")
    public static void aliasEntities() {
        Map<String, Class<? extends Entity>> classes = EntityList.stringToClassMapping;
        String prefix = ModEntityRegistry.fullName("");
        for (Map.Entry<String, Class<? extends Entity>> entry : new ArrayList<>(classes.entrySet())) {
            if (!entry.getKey()
                .startsWith(prefix)) continue;
            String name = entry.getKey()
                .substring(prefix.length());
            for (String modId : LegacyNames.MOD_IDS) classes.putIfAbsent(modId + "." + name, entry.getValue());
        }
    }

    public static void remap(FMLMissingMappingsEvent event) {
        List<FMLMissingMappingsEvent.MissingMapping> mappings = event.getAll();
        for (String modId : LegacyNames.MOD_IDS) {
            for (FMLMissingMappingsEvent.MissingMapping mapping : mappings) {
                if (mapping.name.startsWith(modId + ":")) remap(mapping, modId);
            }
        }
    }

    private static void remap(FMLMissingMappingsEvent.MissingMapping mapping, String modId) {
        if (REMOVED.contains(mapping.name)) {
            mapping.ignore();
            return;
        }
        String name = RENAMED.getOrDefault(mapping.name, mapping.name.substring(modId.length() + 1));
        if (mapping.type == GameRegistry.Type.BLOCK) {
            Block block = GameRegistry.findBlock(RetroMCRenewed.MODID, name);
            if (block != null) mapping.remap(block);
        } else {
            Item item = GameRegistry.findItem(RetroMCRenewed.MODID, name);
            if (item != null) mapping.remap(item);
        }
    }
}
