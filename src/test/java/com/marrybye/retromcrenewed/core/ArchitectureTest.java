package com.marrybye.retromcrenewed.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.Test;

/** Keeps the modules apart. See "Structure" in AGENTS.md before changing the table. */
public class ArchitectureTest {

    private static final Path ROOT = Paths.get("src/main/java/com/marrybye/retromcrenewed");
    private static final String PACKAGE = "com.marrybye.retromcrenewed.";
    private static final Pattern MODULE_REFERENCE = Pattern
        .compile("com\\.marrybye\\.retromcrenewed\\.(?:modules|mixins\\.(?:early|late))\\.(\\w+)\\.");
    private static final Pattern IMPORT = Pattern.compile("^import (?:static )?([\\w.]+);", Pattern.MULTILINE);

    /** What comes with Minecraft, Forge and UniMixins. The mod has no other dependency. */
    private static final List<String> LIBRARIES = Arrays.asList(
        "java.",
        "javax.",
        "net.minecraft.",
        "net.minecraftforge.",
        "cpw.mods.fml.",
        "com.google.",
        "com.mojang.",
        "gnu.trove.",
        "io.netty.",
        "org.apache.",
        "org.lwjgl.",
        // The sound engine of Minecraft.
        "paulscode.sound.",
        "org.objectweb.asm.",
        "org.spongepowered.asm.",
        "com.llamalad7.mixinextras.",
        "com.gtnewhorizon.gtnhmixins.",
        // Only for the compiler.
        "com.github.bsideup.jabel.",
        PACKAGE);

    /** The modules that each module may use. A module only uses modules above it, so there are no cycles. */
    private static final Map<String, List<String>> ALLOWED = new LinkedHashMap<>();

    static {
        allow("waterlogging");
        allow("boats", "waterlogging");
        allow("potions");
        allow("movement", "waterlogging");
        allow("ocean", "potions", "waterlogging");
        allow("wetlands", "ocean");
        allow("caves", "ocean", "waterlogging", "wetlands");
        allow("mobs", "caves", "ocean", "wetlands");
        allow("banners");
        allow("discs");
        allow("armorstand");
        allow("workstations", "armorstand", "banners");
        allow("materials");
        allow("building");
        allow("animals", "potions");
        allow("tweaks");
        allow("storage");
        allow("redstone");
        allow("copper", "building", "tweaks");
        allow("combat", "banners");
        allow("spears", "combat", "materials");
        allow("trees", "building");
        allow("trims", "materials");
        allow("village", "animals", "banners", "building", "ocean", "potions", "workstations");
        allow("nether", "building", "ocean", "spears", "village", "waterlogging");
        allow("nature", "animals", "building", "caves", "waterlogging", "wetlands");
        allow("pale", "animals", "building", "nature");
        allow("accessories", "building", "nature", "potions");
        allow("end", "building", "movement", "potions", "village");
        allow("chests", "copper", "end", "tweaks");
        allow("foliage");
        allow("weather", "waterlogging");
        allow("cauldron", "potions");
        allow("offhand");
        allow("carry");
        allow("inventory");
        allow("skins");
        allow("ores");
        allow("depths", "building", "caves");
        allow("variants", "building");
        allow("signs");
        allow("text");
        allow("commands");
        allow("cursor");
        allow("tooltips");
        allow("menu");
        allow("hud");
        allow("music");
        allow("textures");
        allow("camps", "animals", "building", "copper", "nature", "ocean", "pale", "village");
        allow("terrain", "nature", "pale", "wetlands");
        allow("survey");
        allow("emi");
        allow("neiplugins", "emi");
        allow(
            "emisupport",
            "accessories",
            "animals",
            "banners",
            "building",
            "copper",
            "emi",
            "end",
            "hud",
            "potions",
            "redstone",
            "survey",
            "village",
            "workstations");
    }

    private static void allow(String module, String... used) {
        for (String other : used) {
            assertTrue(module + " may only use modules above it, not " + other, ALLOWED.containsKey(other));
        }
        ALLOWED.put(module, Arrays.asList(used));
    }

    @Test
    public void everyModuleIsInTheTable() throws IOException {
        try (Stream<Path> modules = Files.list(ROOT.resolve("modules"))) {
            assertEquals(
                new TreeSet<>(ALLOWED.keySet()),
                modules.map(
                    path -> path.getFileName()
                        .toString())
                    .collect(Collectors.toCollection(TreeSet::new)));
        }
    }

    @Test
    public void modulesOnlyUseWhatTheyMay() throws IOException {
        TreeSet<String> mistakes = new TreeSet<>();
        for (Path file : sources()) {
            String owner = owner(file);
            if (owner.equals("core") || owner.equals("bridges")) continue;
            List<String> allowed = ALLOWED.getOrDefault(owner, Collections.emptyList());
            Matcher reference = MODULE_REFERENCE.matcher(read(file));
            while (reference.find()) {
                String used = reference.group(1);
                if (!used.equals(owner) && !used.equals("common") && !allowed.contains(used)) {
                    mistakes.add(ROOT.relativize(file) + " uses " + used);
                }
            }
        }
        assertEquals(Collections.emptySet(), mistakes);
    }

    /** A module that no longer needs another one has to leave the table, or the next use goes unnoticed. */
    @Test
    public void theTableHasNoUnusedEntries() throws IOException {
        Map<String, Set<String>> used = new HashMap<>();
        for (Path file : sources()) {
            Matcher reference = MODULE_REFERENCE.matcher(read(file));
            while (reference.find()) used.computeIfAbsent(owner(file), key -> new TreeSet<>())
                .add(reference.group(1));
        }
        TreeSet<String> unused = new TreeSet<>();
        ALLOWED.forEach(
            (module, others) -> others.forEach(
                other -> {
                    if (!used.getOrDefault(module, Collections.emptySet())
                        .contains(other)) unused.add(module + " -> " + other);
                }));
        assertEquals(Collections.emptySet(), unused);
    }

    /** Bridges know the modules, never the other way round. */
    @Test
    public void onlyTheCoreUsesBridges() throws IOException {
        TreeSet<String> mistakes = new TreeSet<>();
        for (Path file : sources()) {
            String owner = owner(file);
            if (!owner.equals("core") && !owner.equals("bridges") && read(file).contains(PACKAGE + "bridges.")) {
                mistakes.add(ROOT.relativize(file) + " uses a bridge");
            }
        }
        assertEquals(Collections.emptySet(), mistakes);
    }

    /** Other mods are only reached by reflection and by mixins that name their classes as text. */
    @Test
    public void nothingElseIsImported() throws IOException {
        TreeSet<String> mistakes = new TreeSet<>();
        for (Path file : sources()) {
            Matcher imported = IMPORT.matcher(read(file));
            while (imported.find()) {
                String name = imported.group(1);
                if (LIBRARIES.stream()
                    .noneMatch(name::startsWith)) mistakes.add(ROOT.relativize(file) + " imports " + name);
            }
        }
        assertEquals(Collections.emptySet(), mistakes);
    }

    /** A dedicated server has no client classes, so it must never load a class that needs them. */
    @Test
    public void clientCodeIsMarked() throws IOException {
        TreeSet<String> mistakes = new TreeSet<>();
        for (Path file : sources()) {
            String path = ROOT.relativize(file)
                .toString()
                .replace('\\', '/');
            if (path.contains("client/") || path.contains("/Client")
                || path.startsWith("common/ui/")
                || path.startsWith("api/emi/")) continue;
            String text = read(file);
            if (text.contains("@SideOnly(Side.CLIENT)")) continue;
            Matcher imported = IMPORT.matcher(text);
            while (imported.find()) {
                String name = imported.group(1);
                if (name.startsWith("net.minecraft.client.") || name.startsWith("org.lwjgl.")
                    || name.startsWith(PACKAGE + "common.ui.")
                    || name.startsWith(PACKAGE) && name.contains(".client.")) {
                    mistakes.add(path + " imports " + name);
                }
            }
        }
        assertEquals(Collections.emptySet(), mistakes);
    }

    /**
     * The module a file belongs to, "core" and "bridges" for the code that joins them or "common" for everything
     * shared.
     */
    private static String owner(Path file) {
        Path path = ROOT.relativize(file);
        String first = path.getName(0)
            .toString();
        if (first.equals("modules")) return path.getName(1)
            .toString();
        if (first.equals("mixins") && path.getNameCount() > 3) return path.getName(2)
            .toString();
        if (path.startsWith(Paths.get("api", "emi"))) return "emi";
        if (first.equals("bridges")) return first;
        return first.equals("core") || first.endsWith(".java") ? "core" : "common";
    }

    private static List<Path> sources() throws IOException {
        try (Stream<Path> files = Files.walk(ROOT)) {
            return files.filter(
                file -> file.toString()
                    .endsWith(".java"))
                .collect(Collectors.toList());
        }
    }

    private static String read(Path file) {
        try {
            return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
