package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipFile;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IConfigureNEI;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;

/** Finds the plugins by their name, as Not Enough Items does: {@code NEI...Config}. */
final class NeiMods {

    private static final String SUFFIX = "Config.class";
    private static boolean loaded;
    /** The mod whose plugin is running. */
    private static String current = "neiplugins";

    /** Plugins that their mods only start together with Not Enough Items: the name of the mod and what starts it. */
    private static final Map<String, Callable<?>> STARTED = new LinkedHashMap<>();

    private static final Set<String> SKIPPED = new HashSet<>();

    private NeiMods() {}

    static void skip(String mod) {
        SKIPPED.add(mod);
    }

    static void add(String mod, Callable<?> plugin) {
        STARTED.put(mod, plugin);
    }

    static String getCurrent() {
        return current;
    }

    /** They tell everything once, when a world is entered for the first time. */
    static void load() {
        if (loaded) return;
        loaded = true;
        Set<File> seen = new HashSet<>();
        for (ModContainer mod : Loader.instance()
            .getActiveModList()) {
            if (mod.getModId()
                .equals(RetroMCRenewed.MODID) || SKIPPED.contains(mod.getModId())) continue;
            File source = mod.getSource();
            if (source == null || !source.exists() || !seen.add(source)) continue;
            for (String name : find(source)) {
                current = mod.getModId();
                run(name);
            }
        }
        STARTED.forEach((mod, plugin) -> {
            current = mod;
            try {
                plugin.call();
            } catch (Exception | LinkageError e) {
                LogManager.getLogger("RetroMC Renewed")
                    .warn("The plugin of {} for Not Enough Items does not work without it", mod, e);
            }
        });
        current = "neiplugins";
    }

    private static void run(String name) {
        try {
            Class<?> type = Class.forName(name);
            if (!IConfigureNEI.class.isAssignableFrom(type) || type.isInterface()) return;
            IConfigureNEI plugin = (IConfigureNEI) type.newInstance();
            plugin.loadConfig();
            LogManager.getLogger("RetroMC Renewed")
                .info("Recipes of {} are shown by its plugin for Not Enough Items", plugin.getName());
        } catch (Exception | LinkageError e) {
            LogManager.getLogger("RetroMC Renewed")
                .warn("The plugin {} for Not Enough Items does not work without it", name, e);
        }
    }

    private static Set<String> find(File source) {
        try {
            if (source.isDirectory()) {
                Path root = source.toPath();
                try (Stream<Path> files = Files.walk(root)) {
                    return select(
                        files.map(
                            file -> root.relativize(file)
                                .toString()
                                .replace('\\', '/')));
                }
            }
            try (ZipFile zip = new ZipFile(source)) {
                List<String> names = zip.stream()
                    .map(entry -> entry.getName())
                    .collect(Collectors.toList());
                return select(names.stream());
            }
        } catch (IOException e) {
            // FML complains about broken files itself.
            return new TreeSet<>();
        }
    }

    /** @return names of the classes, always in the same order */
    static Set<String> select(Stream<String> files) {
        return files.filter(file -> {
            String name = file.substring(file.lastIndexOf('/') + 1);
            return name.startsWith("NEI") && name.endsWith(SUFFIX);
        })
            .map(
                file -> file.substring(0, file.length() - ".class".length())
                    .replace('/', '.'))
            .collect(Collectors.toCollection(TreeSet::new));
    }
}
