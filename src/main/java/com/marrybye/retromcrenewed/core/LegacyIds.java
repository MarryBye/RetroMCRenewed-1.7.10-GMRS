package com.marrybye.retromcrenewed.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.item.Item;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.registry.LegacyNames;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.modules.ores.Ores;

import cpw.mods.fml.common.event.FMLMissingMappingsEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Gives the blocks, items and entities in worlds of the merged mods their new names. */
public final class LegacyIds {

    /** Names that changed with the merge. */
    static final Map<String, String> RENAMED = Collections
        .singletonMap("villagertradesbackport:spawn_egg", "illager_spawn_egg");
    /** Names of removed content, which disappears without a question. */
    private static final Set<String> REMOVED = new HashSet<>(
        Arrays.asList(
            "oceansandcaves:sulfur_cube_bucket",
            RetroMCRenewed.MODID + ":music_disc_5",
            RetroMCRenewed.MODID + ":disc_fragment_5",
            RetroMCRenewed.MODID + ":phantom_membrane",
            RetroMCRenewed.MODID + ":pottery_sherd"));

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

    public static void onLoadComplete() {
        MigrationTable.update();
    }

    public static void remap(FMLMissingMappingsEvent event) {
        List<FMLMissingMappingsEvent.MissingMapping> mappings = event.getAll();
        WorldIds.startWorld();
        for (FMLMissingMappingsEvent.MissingMapping mapping : mappings) {
            if (mapping.name.startsWith(RetroMCRenewed.MODID + ":")) remapOwn(mapping);
        }
        for (String modId : LegacyNames.MOD_IDS) {
            for (FMLMissingMappingsEvent.MissingMapping mapping : mappings) {
                if (mapping.name.startsWith(modId + ":")) remap(mapping, modId);
            }
        }
    }

    private static void remapOwn(FMLMissingMappingsEvent.MissingMapping mapping) {
        if (REMOVED.contains(mapping.name)) {
            mapping.ignore();
            return;
        }
        if (remapMerged(mapping, RetroMCRenewed.MODID)) return;
        // Every ore had a block once, whether the pack has its material or not.
        if (Ores.isOreBlock(mapping.name.substring(RetroMCRenewed.MODID.length() + 1))) mapping.ignore();
    }

    private static void remap(FMLMissingMappingsEvent.MissingMapping mapping, String modId) {
        if (REMOVED.contains(mapping.name)) {
            mapping.ignore();
            return;
        }
        if (remapMerged(mapping, modId)) return;
        String own = mapping.name.substring(modId.length() + 1);
        if (Ores.isOreBlock(own) && GameRegistry.findBlock(RetroMCRenewed.MODID, own) == null) {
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

    /** Blocks that now share an id with others. The world keeps the old id until every chunk has been converted. */
    private static boolean remapMerged(FMLMissingMappingsEvent.MissingMapping mapping, String modId) {
        boolean isBlock = mapping.type == GameRegistry.Type.BLOCK;
        String name = mapping.name.substring(modId.length() + 1);
        if ((isBlock ? MergedBlocks.findBlock(name) : MergedBlocks.findItem(name)) == null) return false;
        WorldIds.addFound(isBlock, mapping.id, name);
        mapping.ignore();
        return true;
    }
}
