package com.marrybye.retromcrenewed.core;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.nbt.NBTTagCompound;

import org.apache.logging.log4j.Level;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.registry.LegacyNames;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks.Target;
import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;

import cpw.mods.fml.common.FMLLog;

/**
 * Tells the world migrator, which knows neither the game nor the mod, what became of the old names. The table is part
 * of
 * the sources and is written anew whenever the game starts from the project.
 */
final class MigrationTable {

    private static final String FILE = "src/migrator/resources/migration.txt";
    private static final String PREFIX = RetroMCRenewed.MODID + ":";

    private MigrationTable() {}

    /** After all modules have registered their content. */
    static void update() {
        if (!Boolean.TRUE.equals(Launch.blackboard.get("fml.deobfuscatedEnvironment"))) return;
        // The game runs in run/client or run/server.
        Path file = new File(Launch.minecraftHome, "../../" + FILE).toPath();
        if (!Files.isDirectory(file.getParent())) return;
        try {
            List<String> before = Files.exists(file) ? Files.readAllLines(file, StandardCharsets.UTF_8)
                : Collections.emptyList();
            List<String> table = create(before);
            if (!before.equals(table)) Files.write(
                file,
                String.join("\n", table)
                    .concat("\n")
                    .getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            FMLLog.log(Level.WARN, e, "Cannot write the table of the world migrator");
        }
    }

    private static List<String> create(List<String> before) {
        TreeSet<String> lines = new TreeSet<>(getKnown(before));
        for (Map.Entry<String, String> entry : LegacyIds.RENAMED.entrySet())
            lines.add(line("renamed", entry.getKey(), entry.getValue()));
        for (String name : MergedBlocks.getNames(true)) {
            String old = name.substring(PREFIX.length());
            lines.add(describeBlock(old, MergedBlocks.findBlock(old)));
        }
        for (String name : MergedBlocks.getNames(false)) {
            String old = name.substring(PREFIX.length());
            lines.add(describeItem(old, MergedBlocks.findItem(old)));
        }
        for (Object name : Block.blockRegistry.getKeys())
            if (((String) name).startsWith(PREFIX)) lines.add(line("known", "b" + name));
        for (Object name : Item.itemRegistry.getKeys())
            if (((String) name).startsWith(PREFIX)) lines.add(line("known", "i" + name));
        String entities = ModEntityRegistry.fullName("");
        for (Object name : EntityList.stringToClassMapping.keySet()) if (((String) name).startsWith(entities))
            lines.add(line("entity", ((String) name).substring(entities.length())));
        List<String> table = new ArrayList<>();
        table.add(line("own", RetroMCRenewed.MODID));
        // Their order matters.
        for (String mod : LegacyNames.MOD_IDS) table.add(line("mod", mod));
        table.addAll(lines);
        return table;
    }

    /**
     * Blocks that only exist together with other mods, such as ores, are not there every time. Names that share an id
     * now
     * are no longer known.
     */
    private static List<String> getKnown(List<String> before) {
        List<String> merged = MergedBlocks.getNames(true);
        merged.addAll(MergedBlocks.getNames(false));
        List<String> known = new ArrayList<>();
        for (String line : before) {
            if (line.startsWith(line("known", "")) && !merged.contains(line.substring(line.indexOf(PREFIX))))
                known.add(line);
        }
        return known;
    }

    private static String describeBlock(String old, Target target) {
        String name = Block.blockRegistry.getNameForObject(target.block);
        String known = line(
            "block",
            old,
            name,
            String.valueOf(Item.getItemFromBlock(target.block) != null),
            forAll(target::getMeta));
        if (target.getTile() == null) return known;
        String key = target.getMaterial(0) != null ? "Material" : "Color";
        return line(known, target.getTile(), key, forAll(meta -> {
            NBTTagCompound tile = new NBTTagCompound();
            target.write(tile, meta);
            return key.equals("Color") ? tile.getByte(key) : tile.getString(key);
        }));
    }

    private static String describeItem(String old, Target target) {
        String name = Item.itemRegistry.getNameForObject(target.item);
        boolean ofBlock = target.item instanceof ItemBlock
            && name.equals(Block.blockRegistry.getNameForObject(Block.getBlockFromItem(target.item)));
        return line("item", old, name, String.valueOf(ofBlock), forAll(target::getDamage));
    }

    private static String forAll(IntFunction<Object> value) {
        return IntStream.range(0, 16)
            .mapToObj(value)
            .map(String::valueOf)
            .collect(Collectors.joining(","));
    }

    private static String line(String... parts) {
        return String.join("\t", parts);
    }
}
