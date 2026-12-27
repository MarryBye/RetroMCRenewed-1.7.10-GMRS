package com.marrybye.retromcrenewed.bridges.mods.thaumcraft;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.common.item.ItemVariants;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.common.shape.item.ItemShape;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapeDoor;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapeHangingSign;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapeSign;
import com.marrybye.retromcrenewed.modules.tweaks.TweaksModule;

/**
 * Registers Thaumcraft 4 aspects for all blocks, items, shapes and entities of RetroMC Renewed via reflection so that
 * everything in the mod can be scanned with the Thaumometer without depending on Thaumcraft.
 */
public final class ThaumcraftAspects {

    private static final String MOD_PREFIX = RetroMCRenewed.MODID + ":";
    private static final String ENTITY_PREFIX = RetroMCRenewed.MODID + ".";

    /** All 48 base Thaumcraft 4.2.3.5 aspects (1.7.10). */
    public static final Set<String> VALID_ASPECTS = Collections.unmodifiableSet(
        new HashSet<>(
            Arrays.asList(
                "aer",
                "terra",
                "ignis",
                "aqua",
                "ordo",
                "perditio",
                "vacuos",
                "lux",
                "potentia",
                "motus",
                "victus",
                "vitreus",
                "tempestas",
                "gelum",
                "venenum",
                "permutatio",
                "metallum",
                "mortuus",
                "volatus",
                "tenebrae",
                "spiritus",
                "sano",
                "iter",
                "alienis",
                "praecantatio",
                "auram",
                "vitium",
                "limus",
                "herba",
                "arbor",
                "bestia",
                "corpus",
                "exanimis",
                "cognitio",
                "sensus",
                "humanus",
                "messis",
                "perfodio",
                "instrumentum",
                "meto",
                "telum",
                "tutamen",
                "fames",
                "lucrum",
                "fabrico",
                "pannus",
                "machina",
                "vinculum")));

    private static final Map<String, Map<String, Integer>> ORE_ASPECTS = new LinkedHashMap<>();
    private static final Map<String, Map<String, Integer>> EXACT_ITEMS = new HashMap<>();
    private static final Map<String, Map<String, Integer>> EXACT_ENTITIES = new HashMap<>();

    static {
        initOreAspects();
        initExactItems();
        initExactEntities();
    }

    private static Bridge bridge;
    private static boolean lookupFailed;

    private ThaumcraftAspects() {}

    /** Registers OreDictionary base materials early so Thaumcraft's recipe generator inherits them. */
    public static void registerBase() {
        Bridge api = getBridge();
        if (api == null) return;
        for (Map.Entry<String, Map<String, Integer>> entry : ORE_ASPECTS.entrySet()) {
            api.registerOre(entry.getKey(), entry.getValue());
        }
    }

    /** Registers aspects for every RetroMC Renewed block, item, shape variant and entity after all mods load. */
    public static void registerAll() {
        Bridge api = getBridge();
        if (api == null) return;
        registerBase();
        int items = registerItems(api);
        int shapes = registerShapes(api);
        int entities = registerEntities(api);
        TweaksModule.LOG.info(
            "Thaumcraft aspects registered: " + items
                + " item/block entries, "
                + shapes
                + " shape variants, "
                + entities
                + " entities.");
    }

    private static int registerItems(Bridge api) {
        int count = 0;
        for (Object keyObj : Item.itemRegistry.getKeys()) {
            String key = String.valueOf(keyObj);
            if (!key.startsWith(MOD_PREFIX)) continue;
            Item item = (Item) Item.itemRegistry.getObject(key);
            if (item == null || isShapeItem(item)) continue;
            String name = key.substring(MOD_PREFIX.length());

            if (item instanceof ItemVariants variants) {
                for (int d = 0; d < variants.getVariantCount(); d++) {
                    if (!variants.hasVariant(d)) continue;
                    ItemStack stack = new ItemStack(item, 1, d);
                    if (!api.hasAspects(stack) && api.registerItem(stack, resolveItemAspects(variants.getName(d)))) {
                        count++;
                    }
                }
                continue;
            }

            if (item instanceof ItemBlock itemBlock) {
                Block block = itemBlock.field_150939_a;
                if (block instanceof BlockCubes cubes) {
                    for (int m = 0; m < 16; m++) {
                        if (!cubes.hasVariant(m)) continue;
                        ItemStack stack = new ItemStack(item, 1, m);
                        if (!api.hasAspects(stack)
                            && api.registerItem(stack, resolveItemAspects(cubes.getVariantName(m)))) {
                            count++;
                        }
                    }
                    continue;
                }
                if (block instanceof IVariantNames named) {
                    boolean anyRegistered = false;
                    for (int m = 0; m < 16; m++) {
                        String variant = safeVariantName(named, m);
                        if (variant == null || variant.isEmpty()) continue;
                        ItemStack stack = new ItemStack(item, 1, m);
                        if (!api.hasAspects(stack) && api.registerItem(stack, resolveItemAspects(variant))) count++;
                        anyRegistered = true;
                    }
                    if (anyRegistered) {
                        ItemStack wild = new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE);
                        if (!api.hasAspects(wild) && api.registerItem(wild, resolveItemAspects(name))) count++;
                        continue;
                    }
                }
            }

            int special = registerSpecialSubtypes(api, item, name);
            if (special >= 0) {
                count += special;
                continue;
            }

            ItemStack probe = new ItemStack(item, 1, 0);
            if (!api.hasAspects(probe)) {
                if (api.registerItem(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE), resolveItemAspects(name)))
                    count++;
            } else if (item.isDamageable()) {
                // Ensure damaged tools/armour/weapons also remain scannable.
                ItemStack wild = new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE);
                if (!api.hasAspects(wild)) {
                    Map<String, Integer> existing = api.getAspects(probe);
                    if (api.registerItem(wild, existing.isEmpty() ? resolveItemAspects(name) : existing)) count++;
                }
            }
        }
        return count;
    }

    private static int registerSpecialSubtypes(Bridge api, Item item, String name) {
        if ("satchel".equals(name)) {
            int count = 0;
            String[] tiers = { "satchel", "copper_satchel", "iron_satchel", "gold_satchel", "diamond_satchel",
                "netherite_satchel" };
            for (int d = 0; d < tiers.length; d++) {
                ItemStack stack = new ItemStack(item, 1, d);
                if (!api.hasAspects(stack) && api.registerItem(stack, resolveItemAspects(tiers[d]))) count++;
            }
            if (api.registerItem(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE), resolveItemAspects("satchel")))
                count++;
            return count;
        }
        if ("metal_chest".equals(name)) {
            int count = 0;
            String[] tiers = { "copper_chest", "iron_chest", "gold_chest", "diamond_chest", "netherite_chest" };
            for (int d = 0; d < tiers.length; d++) {
                ItemStack stack = new ItemStack(item, 1, d);
                if (!api.hasAspects(stack) && api.registerItem(stack, resolveItemAspects(tiers[d]))) count++;
            }
            if (api
                .registerItem(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE), resolveItemAspects("iron_chest")))
                count++;
            return count;
        }
        if (item.getHasSubtypes()) {
            // Register wildcard so every colour, tier, trim, sherd, egg or variant is always scannable.
            ItemStack probe = new ItemStack(item, 1, 0);
            if (!api.hasAspects(probe)
                && api.registerItem(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE), resolveItemAspects(name)))
                return 1;
            return 0;
        }
        return -1;
    }

    private static int registerShapes(Bridge api) {
        int count = 0;
        for (ShapeMaterial material : ShapeMaterials.getAll()) {
            count += registerMaterialShapes(api, material);
            for (ShapeMaterial patterned : material.getPatterns()) {
                count += registerMaterialShapes(api, patterned);
            }
        }
        return count;
    }

    private static int registerMaterialShapes(Bridge api, ShapeMaterial material) {
        int count = 0;
        Map<String, Integer> base = getBaseMaterialAspects(api, material);
        for (Shape shape : Shape.values()) {
            if (shape == Shape.DOUBLE_SLAB || shape == Shape.WALL_SIGN || !material.isDrawn(shape)) continue;
            ItemStack stack = material.getStack(shape, 1);
            if (stack == null || stack.getItem() == null || api.hasAspects(stack)) continue;
            if (api.registerItem(stack, deriveShapeAspects(base, shape, material.kind))) count++;
        }
        return count;
    }

    private static Map<String, Integer> getBaseMaterialAspects(Bridge api, ShapeMaterial material) {
        Block block = material.getBlock();
        if (block != null) {
            Item item = Item.getItemFromBlock(block);
            if (item != null) {
                Map<String, Integer> existing = api.getAspects(new ItemStack(item, 1, material.getMeta()));
                if (!existing.isEmpty()) return existing;
            }
        }
        Map<String, Integer> resolved = resolveItemAspects(material.name);
        if (!resolved.isEmpty()) return resolved;
        return defaultKindAspects(material.kind);
    }

    /** Scales a base block's aspects to a shape (slab, stairs, wall, fence, door, sign, etc.). */
    public static Map<String, Integer> deriveShapeAspects(Map<String, Integer> base, Shape shape, ShapeKind kind) {
        Map<String, Integer> src = base == null || base.isEmpty() ? defaultKindAspects(kind) : base;
        Map<String, Integer> out = new LinkedHashMap<>();
        switch (shape) {
            case SLAB:
                for (Map.Entry<String, Integer> e : src.entrySet()) {
                    out.put(e.getKey(), Math.max(1, e.getValue() / 2));
                }
                break;
            case BUTTON:
                String primary = src.keySet()
                    .iterator()
                    .next();
                out.put(primary, 1);
                addAspect(out, "machina", 1);
                break;
            case PRESSURE_PLATE:
                for (Map.Entry<String, Integer> e : src.entrySet()) {
                    out.put(e.getKey(), Math.max(1, e.getValue() / 2));
                }
                addAspect(out, "machina", 1);
                break;
            case DOOR:
                for (Map.Entry<String, Integer> e : src.entrySet()) {
                    out.put(e.getKey(), Math.max(1, (e.getValue() * 3 + 1) / 2));
                }
                addAspect(out, "motus", 1);
                break;
            case TRAPDOOR:
            case FENCE_GATE:
                out.putAll(src);
                addAspect(out, "motus", 1);
                break;
            case SIGN:
                out.putAll(src);
                addAspect(out, "cognitio", 1);
                break;
            case HANGING_SIGN:
                out.putAll(src);
                addAspect(out, "metallum", 1);
                addAspect(out, "cognitio", 1);
                break;
            case FENCE:
            case WALL:
                out.putAll(src);
                addAspect(out, "tutamen", 1);
                break;
            default:
                out.putAll(src);
                break;
        }
        return out;
    }

    private static Map<String, Integer> defaultKindAspects(ShapeKind kind) {
        if (kind == ShapeKind.WOOL) return of("pannus", 2, "bestia", 1);
        if (kind == ShapeKind.FIREPROOF_WOOD) return of("arbor", 2, "ignis", 1);
        if (kind == ShapeKind.WOOD) return of("arbor", 2);
        return of("terra", 2);
    }

    private static int registerEntities(Bridge api) {
        int count = 0;
        for (Object keyObj : EntityList.stringToClassMapping.keySet()) {
            String fullName = String.valueOf(keyObj);
            if (!fullName.startsWith(ENTITY_PREFIX)) continue;
            String shortName = fullName.substring(ENTITY_PREFIX.length());
            Map<String, Integer> aspects = resolveEntityAspects(shortName);
            if (!aspects.isEmpty() && api.registerEntity(fullName, aspects)) count++;
        }
        return count;
    }

    private static boolean isShapeItem(Item item) {
        return item instanceof ItemShape || item instanceof ItemShapeDoor
            || item instanceof ItemShapeSign
            || item instanceof ItemShapeHangingSign;
    }

    private static String safeVariantName(IVariantNames named, int meta) {
        try {
            return named.getVariantName(meta);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Resolves Thaumcraft 4 aspects for any RetroMC Renewed block or item name (without mod prefix). */
    public static Map<String, Integer> resolveItemAspects(String rawName) {
        String name = normalize(rawName);
        Map<String, Integer> exact = EXACT_ITEMS.get(name);
        if (exact != null) return new LinkedHashMap<>(exact);

        // Strip colour or oxidation/wax prefixes while remembering modifiers.
        Map<String, Integer> out = new LinkedHashMap<>();
        boolean waxed = name.startsWith("waxed_");
        String core = waxed ? name.substring("waxed_".length()) : name;
        boolean stripped = core.startsWith("stripped_");
        if (stripped) core = core.substring("stripped_".length());
        boolean oxidized = core.startsWith("exposed_") || core.startsWith("weathered_") || core.startsWith("oxidized_");
        core = core.replaceFirst("^(exposed|weathered|oxidized)_", "");
        boolean colored = hasColorPrefix(core);
        String uncolored = stripColorPrefix(core);

        Map<String, Integer> coreExact = EXACT_ITEMS.get(core);
        if (coreExact == null) coreExact = EXACT_ITEMS.get(uncolored);
        if (coreExact != null) {
            out.putAll(coreExact);
            if (waxed) addAspect(out, "ordo", 1);
            if (oxidized) addAspect(out, "permutatio", 1);
            if (colored) addAspect(out, "sensus", 1);
            return out;
        }

        // Pattern-based classification covering every RetroMC family.
        if (uncolored.contains("copper")) {
            classifyCopper(out, uncolored, waxed, oxidized);
        } else if (uncolored.contains("netherite")) {
            classifyTieredGear(out, uncolored, "metallum", 4, "ignis", 3, "tenebrae", 2);
        } else if (uncolored.endsWith("_spear")) {
            classifySpear(out, uncolored);
        } else if (uncolored.endsWith("_satchel")) {
            classifySatchel(out, uncolored);
        } else if (uncolored.endsWith("_chest")) {
            classifyChest(out, uncolored);
        } else if (uncolored.endsWith("_shulker_box") || "shulker_box".equals(uncolored)) {
            add(out, "vacuos", 6, "alienis", 4, "tutamen", 3);
        } else if (uncolored.endsWith("_smithing_template") || uncolored.contains("smithing_template")) {
            add(out, "fabrico", 3, "ordo", 3, "terra", 2);
            if (uncolored.contains("netherite")) addAspect(out, "ignis", 2);
        } else if (uncolored.endsWith("_pottery_sherd") || uncolored.contains("pottery_sherd")) {
            add(out, "terra", 2, "cognitio", 2, "sensus", 1);
        } else if (uncolored.contains("music_disc") || uncolored.startsWith("record_")) {
            add(out, "sensus", 4, "lucrum", 3, "aer", 2);
        } else if (uncolored.endsWith("_map") || "treasure_map".equals(uncolored)) {
            add(out, "cognitio", 3, "iter", 3, "sensus", 2);
        } else if (uncolored.endsWith("_bucket")) {
            add(out, "metallum", 3, "aqua", 2);
            if (uncolored.contains("powder_snow")) addAspect(out, "gelum", 3);
            else if (uncolored.contains("axolotl") || uncolored.contains("tadpole")
                || uncolored.contains("cod")
                || uncolored.contains("salmon")
                || uncolored.contains("fish")
                || uncolored.contains("pufferfish")) addAspect(out, "bestia", 2);
        } else if (uncolored.endsWith("_boat") || uncolored.endsWith("_raft")) {
            add(out, "arbor", 4, "iter", 3, "aqua", 1);
            if (uncolored.contains("chest")) addAspect(out, "vacuos", 4);
        } else if (uncolored.endsWith("_hanging_sign")) {
            add(out, "arbor", 2, "metallum", 1, "cognitio", 1);
        } else if (uncolored.endsWith("_sign")) {
            add(out, "arbor", 2, "cognitio", 1);
        } else if (uncolored.endsWith("_bed")) {
            add(out, "pannus", 3, "arbor", 3, "sano", 1);
        } else if (uncolored.endsWith("_bundle") || "bundle".equals(uncolored)) {
            add(out, "vacuos", 3, "pannus", 2, "bestia", 1);
        } else if (uncolored.endsWith("_saddlebags") || uncolored.endsWith("_harness")) {
            add(out, "pannus", 3, "bestia", 2, "iter", 2);
            if (uncolored.endsWith("_saddlebags")) addAspect(out, "vacuos", 4);
        } else if (uncolored.endsWith("_cushion")) {
            add(out, "pannus", 2, "aer", 1);
        } else if (uncolored.endsWith("_candle") || "candle".equals(uncolored)) {
            add(out, "lux", 2, "ignis", 1, "ordo", 1);
        } else if (uncolored.endsWith("_concrete_powder")) {
            add(out, "terra", 2, "perditio", 1);
        } else if (uncolored.endsWith("_concrete")) {
            add(out, "terra", 3, "ordo", 1);
        } else if (uncolored.endsWith("_glazed_terracotta") || uncolored.endsWith("_terracotta")) {
            add(out, "terra", 3, "ignis", 1, "sensus", 1);
        } else if (uncolored.endsWith("_dye")) {
            add(out, "sensus", 2, "herba", 1);
        } else if (uncolored.endsWith("_shelf")) {
            add(out, "arbor", 3, "vacuos", 2);
        } else if (uncolored.endsWith("_banner") || "banner".equals(uncolored)) {
            add(out, "pannus", 4, "arbor", 1, "sensus", 2);
        } else if (uncolored.contains("loom_pattern") || uncolored.contains("banner_pattern")) {
            add(out, "cognitio", 2, "sensus", 2, "pannus", 1);
        } else if (uncolored.contains("spawn_egg")) {
            add(out, "victus", 3, "bestia", 2, "praecantatio", 1);
        } else if (uncolored.contains("tipped_arrow") || uncolored.contains("spectral_arrow")) {
            add(out, "telum", 2, "volatus", 1, "praecantatio", 2);
            if (uncolored.contains("spectral")) addAspect(out, "lux", 2);
        } else if (uncolored.contains("lingering_potion") || uncolored.contains("potion")) {
            add(out, "aqua", 2, "praecantatio", 3, "vitreus", 1);
        } else if (uncolored.contains("coral")) {
            add(out, "aqua", 2, "victus", 2, "terra", 1);
            if (uncolored.contains("dead")) {
                out.remove("victus");
                addAspect(out, "mortuus", 2);
            }
        } else if (uncolored.contains("amethyst")) {
            add(out, "vitreus", 3, "praecantatio", 2, "sensus", 1);
        } else if (uncolored.contains("prismarine")) {
            add(out, "terra", 2, "aqua", 2, "vitreus", 1);
        } else if (uncolored.contains("raw_") && uncolored.endsWith("_block")) {
            classifyRawOre(out, uncolored, 3);
        } else if (uncolored.startsWith("raw_") || uncolored.endsWith("_ore") || uncolored.contains("fortune_ore")) {
            classifyRawOre(out, uncolored, 1);
        } else if (uncolored.contains("deepslate")) {
            add(out, "terra", 3, "tenebrae", 1);
        } else if (uncolored.contains("blackstone") || uncolored.contains("basalt")) {
            add(out, "terra", 2, "ignis", 1, "tenebrae", 1);
            if (uncolored.contains("gilded")) addAspect(out, "lucrum", 3);
        } else if (uncolored.contains("tuff") || uncolored.contains("calcite")
            || uncolored.contains("granite")
            || uncolored.contains("diorite")
            || uncolored.contains("andesite")
            || uncolored.contains("dripstone")
            || uncolored.contains("sandstone")
            || uncolored.contains("stone")) {
                add(out, "terra", 2);
                if (uncolored.contains("calcite") || uncolored.contains("quartz")) addAspect(out, "vitreus", 1);
                if (uncolored.contains("scorched")) addAspect(out, "ignis", 2);
            } else if (uncolored.contains("sulfur")) {
                add(out, "ignis", 2, "perditio", 2, "terra", 1);
            } else if (uncolored.contains("cinnabar")) {
                add(out, "metallum", 2, "venenum", 2, "permutatio", 1);
            } else if (uncolored.contains("resin")) {
                add(out, "arbor", 2, "limus", 2, "ignis", 1);
            } else if (uncolored.contains("packed_ice") || uncolored.contains("blue_ice")
                || uncolored.contains("ice")
                || uncolored.contains("snow")) {
                    add(out, "gelum", 3, "aqua", 1);
                } else if (uncolored.contains("mud")) {
                    add(out, "terra", 2, "aqua", 1);
                } else if (uncolored.contains("purpur") || uncolored.contains("chorus") || uncolored.contains("end_")) {
                    add(out, "alienis", 2, "terra", 2);
                    if (uncolored.contains("rod")) addAspect(out, "lux", 3);
                } else
                    if (uncolored.contains("crimson") || uncolored.contains("warped") || uncolored.contains("nether")) {
                        if (uncolored.contains("leaves") || uncolored.contains("wart")
                            || uncolored.contains("roots")
                            || uncolored.contains("fungus")
                            || uncolored.contains("sprouts")
                            || uncolored.contains("nylium")
                            || uncolored.contains("vines")) {
                            add(out, "herba", 2, "ignis", 1, "praecantatio", 1);
                        } else if (uncolored.contains("brick")) {
                            add(out, "terra", 2, "ignis", 2);
                        } else {
                            add(out, "arbor", 3, "ignis", 1);
                        }
                    } else if (uncolored.contains("soul_")) {
                        add(out, "spiritus", 3, "ignis", 2);
                    } else if (uncolored.endsWith("_leaves") || uncolored.endsWith("_sapling")
                        || uncolored.contains("moss")
                        || uncolored.contains("vines")
                        || uncolored.contains("flower")
                        || uncolored.contains("grass")
                        || uncolored.contains("bush")
                        || uncolored.contains("petals")
                        || uncolored.contains("blossom")
                        || uncolored.contains("shrub")
                        || uncolored.contains("litter")
                        || uncolored.contains("kelp")
                        || uncolored.contains("mushroom")
                        || uncolored.contains("bamboo")
                        || uncolored.contains("dripleaf")
                        || uncolored.contains("lily")
                        || uncolored.contains("rose")) {
                            add(out, "herba", 2);
                            if (uncolored.contains("pale")) addAspect(out, "tenebrae", 1);
                            if (uncolored.contains("wither")) addAspect(out, "mortuus", 3);
                            if (uncolored.contains("glow") || uncolored.contains("firefly")
                                || uncolored.contains("open_eyeblossom")) addAspect(out, "lux", 2);
                            if (uncolored.contains("kelp") || uncolored.contains("seagrass")
                                || uncolored.contains("dripleaf")) addAspect(out, "aqua", 1);
                        } else if (uncolored.endsWith("_log") || uncolored.endsWith("_wood")
                            || uncolored.endsWith("_planks")
                            || uncolored.endsWith("_stem")
                            || uncolored.endsWith("_hyphae")
                            || uncolored.endsWith("_door")
                            || uncolored.endsWith("_trapdoor")
                            || uncolored.endsWith("_fence")
                            || uncolored.endsWith("_fence_gate")
                            || uncolored.endsWith("_button")
                            || uncolored.endsWith("_pressure_plate")
                            || uncolored.endsWith("_stairs")
                            || uncolored.endsWith("_slab")) {
                                add(out, "arbor", 2);
                                if (uncolored.contains("pale")) addAspect(out, "tenebrae", 1);
                            } else if (uncolored.endsWith("_wall") || uncolored.endsWith("_bricks")
                                || uncolored.endsWith("_pillar")) {
                                    add(out, "terra", 2, "ordo", 1);
                                } else if (uncolored.contains("honey") || uncolored.contains("bee")) {
                                    add(out, "victus", 2, "ordo", 2, "fames", 1);
                                } else if (uncolored.contains("berry") || uncolored.contains("berries")
                                    || uncolored.contains("beetroot")
                                    || uncolored.contains("stew")
                                    || uncolored.contains("mutton")
                                    || uncolored.contains("rabbit")) {
                                        add(out, "fames", 2, "victus", 1);
                                        if (uncolored.contains("mutton") || uncolored.contains("rabbit"))
                                            addAspect(out, "corpus", 2);
                                        else addAspect(out, "herba", 1);
                                    } else {
                                        // Safe non-empty fallback so nothing in RetroMC Renewed is ever unscannable.
                                        add(out, "ordo", 1, "terra", 1);
                                    }

        if (waxed) addAspect(out, "ordo", 1);
        if (oxidized) addAspect(out, "permutatio", 1);
        if (colored) addAspect(out, "sensus", 1);
        return out;
    }

    private static void classifyCopper(Map<String, Integer> out, String name, boolean waxed, boolean oxidized) {
        if (name.contains("sword") || name.contains("spear")) {
            add(out, "metallum", 4, "telum", 3, "permutatio", 1);
        } else if (name.contains("pickaxe")) {
            add(out, "metallum", 4, "perfodio", 3, "instrumentum", 2);
        } else if (name.contains("axe") || name.contains("shovel") || name.contains("hoe")) {
            add(out, "metallum", 3, "instrumentum", 3, "permutatio", 1);
        } else if (name.contains("helmet") || name.contains("chestplate")
            || name.contains("leggings")
            || name.contains("boots")
            || name.contains("horse_armor")) {
                add(out, "metallum", 5, "tutamen", 4, "permutatio", 1);
            } else if (name.contains("chest")) {
                add(out, "metallum", 6, "vacuos", 6, "permutatio", 2);
            } else if (name.contains("bulb") || name.contains("lantern") || name.contains("torch")) {
                add(out, "metallum", 2, "lux", 3, "potentia", 1);
            } else if (name.contains("lightning_rod")) {
                add(out, "metallum", 4, "tempestas", 3, "potentia", 3);
            } else if (name.contains("nugget")) {
                add(out, "metallum", 1);
            } else if (name.contains("ingot")) {
                add(out, "metallum", 3, "permutatio", 1);
            } else if (name.contains("satchel")) {
                add(out, "vacuos", 5, "pannus", 3, "metallum", 3);
            } else {
                add(out, "metallum", 4, "permutatio", 2);
            }
    }

    private static void classifyTieredGear(Map<String, Integer> out, String name, String a1, int v1, String a2, int v2,
        String a3, int v3) {
        add(out, a1, v1, a2, v2, a3, v3);
        if (name.contains("sword") || name.contains("spear")) addAspect(out, "telum", 5);
        else if (name.contains("pickaxe")) add(out, "perfodio", 5, "instrumentum", 3);
        else if (name.contains("axe") || name.contains("shovel") || name.contains("hoe"))
            addAspect(out, "instrumentum", 5);
        else if (name.contains("helmet") || name.contains("chestplate")
            || name.contains("leggings")
            || name.contains("boots")
            || name.contains("horse_armor")) addAspect(out, "tutamen", 6);
        else if (name.contains("chest")) addAspect(out, "vacuos", 8);
        else if (name.contains("satchel")) add(out, "vacuos", 8, "pannus", 3);
    }

    private static void classifySpear(Map<String, Integer> out, String name) {
        add(out, "telum", 3, "arbor", 2, "motus", 1);
        if (name.contains("wooden")) addAspect(out, "arbor", 2);
        else if (name.contains("stone")) addAspect(out, "terra", 2);
        else if (name.contains("iron")) addAspect(out, "metallum", 3);
        else if (name.contains("gold")) add(out, "metallum", 2, "lucrum", 3);
        else if (name.contains("diamond")) add(out, "vitreus", 4, "lucrum", 3);
        else if (name.contains("copper")) add(out, "metallum", 3, "permutatio", 1);
        else if (name.contains("netherite")) add(out, "metallum", 5, "ignis", 3);
    }

    private static void classifySatchel(Map<String, Integer> out, String name) {
        add(out, "vacuos", 4, "pannus", 3, "bestia", 2);
        if (name.contains("copper")) add(out, "metallum", 3, "permutatio", 1);
        else if (name.contains("iron")) add(out, "metallum", 4, "vacuos", 2);
        else if (name.contains("gold")) add(out, "metallum", 3, "lucrum", 4, "vacuos", 3);
        else if (name.contains("diamond")) add(out, "vitreus", 4, "lucrum", 4, "vacuos", 4);
        else if (name.contains("netherite")) add(out, "metallum", 5, "ignis", 3, "vacuos", 5);
    }

    private static void classifyChest(Map<String, Integer> out, String name) {
        add(out, "vacuos", 6, "arbor", 3);
        if (name.contains("copper")) add(out, "metallum", 4, "permutatio", 2);
        else if (name.contains("iron")) add(out, "metallum", 6, "vacuos", 2);
        else if (name.contains("gold")) add(out, "metallum", 4, "lucrum", 6, "vacuos", 3);
        else if (name.contains("diamond")) add(out, "vitreus", 6, "lucrum", 6, "vacuos", 4);
        else if (name.contains("netherite")) add(out, "metallum", 8, "ignis", 4, "vacuos", 6);
    }

    private static void classifyRawOre(Map<String, Integer> out, String name, int mult) {
        add(out, "terra", 1 * mult);
        if (name.contains("gold")) add(out, "metallum", 2 * mult, "lucrum", 2 * mult);
        else if (name.contains("copper")) add(out, "metallum", 2 * mult, "permutatio", 1 * mult);
        else if (name.contains("diamond") || name.contains("emerald"))
            add(out, "vitreus", 3 * mult, "lucrum", 3 * mult);
        else if (name.contains("redstone")) add(out, "potentia", 2 * mult, "machina", 1 * mult);
        else if (name.contains("lapis")) add(out, "sensus", 2 * mult, "praecantatio", 1 * mult);
        else if (name.contains("coal")) add(out, "ignis", 2 * mult, "potentia", 2 * mult);
        else if (name.contains("quartz")) add(out, "vitreus", 2 * mult, "potentia", 1 * mult);
        else add(out, "metallum", 2 * mult);
    }

    /** Resolves Thaumcraft 4 aspects for any RetroMC Renewed entity short name (without mod prefix). */
    public static Map<String, Integer> resolveEntityAspects(String rawName) {
        String name = normalize(rawName);
        Map<String, Integer> exact = EXACT_ENTITIES.get(name);
        if (exact != null) return new LinkedHashMap<>(exact);

        Map<String, Integer> out = new LinkedHashMap<>();
        if (name.endsWith("_pillager") || "pillager".equals(name)) {
            add(out, "humanus", 4, "telum", 3, "lucrum", 1);
        } else if (name.endsWith("_vindicator") || "vindicator".equals(name)) {
            add(out, "humanus", 4, "telum", 4, "instrumentum", 2);
        } else if (name.endsWith("_evoker") || "evoker".equals(name)) {
            add(out, "humanus", 4, "praecantatio", 4, "spiritus", 3);
        } else if (name.endsWith("_ravager") || "ravager".equals(name)) {
            add(out, "bestia", 6, "tutamen", 4, "telum", 4, "terra", 2);
        } else if (name.endsWith("_spider")) {
            add(out, "bestia", 3, "venenum", 2, "vinculum", 1);
        } else if (name.endsWith("_creeper")) {
            add(out, "ignis", 3, "perditio", 3, "herba", 1);
        } else if (name.endsWith("_enderman")) {
            add(out, "alienis", 4, "iter", 3, "tenebrae", 2);
        } else if (name.endsWith("_slime") || "sulfur_cube".equals(name)) {
            add(out, "limus", 3, "aqua", 2);
        } else if (name.contains("fish") || "cod".equals(name) || "salmon".equals(name)) {
            add(out, "bestia", 2, "aqua", 3);
            if (name.contains("puffer")) addAspect(out, "venenum", 2);
        } else if (name.contains("guardian")) {
            add(out, "aqua", 4, "praecantatio", 3, "tutamen", 3, "telum", 2);
        } else {
            add(out, "bestia", 2, "victus", 2);
        }

        // Biome modifier aspects for biome-specific mob variants.
        if (name.contains("sand") || name.contains("dune") || name.contains("desert") || name.contains("canyon")) {
            addAspect(out, "terra", 2);
        } else if (name.contains("bog") || name.contains("marsh") || name.contains("swamp") || name.contains("mud")) {
            addAspect(out, "aqua", 2);
            addAspect(out, "venenum", 1);
        } else if (name.contains("frost") || name.contains("frozen") || name.contains("ice") || name.contains("snow")) {
            addAspect(out, "gelum", 2);
        } else if (name.contains("moss") || name.contains("blooming")
            || name.contains("vine")
            || name.contains("jungle")) {
                addAspect(out, "herba", 2);
            } else if (name.contains("ember") || name.contains("magma") || name.contains("scorched")) {
                addAspect(out, "ignis", 2);
            } else if (name.contains("sulfur") || name.contains("acid") || name.contains("caustic")) {
                addAspect(out, "venenum", 2);
                addAspect(out, "perditio", 1);
            } else if (name.contains("dripstone") || name.contains("clay")) {
                addAspect(out, "terra", 2);
            }
        return out;
    }

    private static void initOreAspects() {
        ORE_ASPECTS.put("ingotCopper", of("metallum", 3, "permutatio", 1));
        ORE_ASPECTS.put("nuggetCopper", of("metallum", 1));
        ORE_ASPECTS.put("blockCopper", of("metallum", 20, "permutatio", 6));
        ORE_ASPECTS.put("oreCopper", of("metallum", 2, "terra", 1, "permutatio", 1));
        ORE_ASPECTS.put("rawCopper", of("metallum", 2, "terra", 1, "permutatio", 1));
        ORE_ASPECTS.put("rawIron", of("metallum", 2, "terra", 1));
        ORE_ASPECTS.put("rawGold", of("metallum", 2, "lucrum", 2, "terra", 1));
        ORE_ASPECTS.put("ingotNetherite", of("metallum", 6, "ignis", 4, "tutamen", 4, "tenebrae", 2));
        ORE_ASPECTS.put("scrapNetherite", of("metallum", 3, "ignis", 2, "terra", 1));
        ORE_ASPECTS.put("blockNetherite", of("metallum", 40, "ignis", 20, "tutamen", 20, "tenebrae", 10));
        ORE_ASPECTS.put("shardAmethyst", of("vitreus", 3, "praecantatio", 2, "sensus", 1));
        ORE_ASPECTS.put("blockAmethyst", of("vitreus", 8, "praecantatio", 4, "sensus", 2));
    }

    private static void initExactItems() {
        // Workstations & functional blocks
        EXACT_ITEMS.put("barrel", of("arbor", 4, "vacuos", 4));
        EXACT_ITEMS.put("blast_furnace", of("metallum", 6, "terra", 4, "ignis", 4, "fabrico", 2));
        EXACT_ITEMS.put("smoker", of("arbor", 4, "terra", 4, "ignis", 3, "fames", 2));
        EXACT_ITEMS.put("stonecutter", of("terra", 4, "metallum", 2, "fabrico", 3, "instrumentum", 2));
        EXACT_ITEMS.put("sawmill", of("arbor", 4, "metallum", 2, "fabrico", 3, "instrumentum", 2));
        EXACT_ITEMS.put("smithing_table", of("arbor", 4, "metallum", 4, "fabrico", 4));
        EXACT_ITEMS.put("cartography_table", of("arbor", 4, "cognitio", 3, "iter", 2));
        EXACT_ITEMS.put("fletching_table", of("arbor", 4, "telum", 3, "fabrico", 2));
        EXACT_ITEMS.put("loom", of("arbor", 4, "pannus", 3, "fabrico", 2));
        EXACT_ITEMS.put("grindstone", of("terra", 4, "arbor", 2, "permutatio", 2, "instrumentum", 2));
        EXACT_ITEMS.put("composter", of("arbor", 4, "herba", 2, "permutatio", 2));
        EXACT_ITEMS.put("lectern", of("arbor", 4, "cognitio", 4));
        EXACT_ITEMS.put("bell", of("metallum", 5, "lucrum", 4, "sensus", 3, "aer", 2));
        EXACT_ITEMS.put("campfire", of("arbor", 4, "ignis", 4, "lux", 2));
        EXACT_ITEMS.put("soul_campfire", of("arbor", 4, "ignis", 4, "spiritus", 4, "lux", 2));
        EXACT_ITEMS.put("lantern", of("metallum", 2, "lux", 3, "ignis", 2));
        EXACT_ITEMS.put("soul_lantern", of("metallum", 2, "lux", 3, "spiritus", 3));
        EXACT_ITEMS.put("soul_torch", of("arbor", 1, "lux", 2, "spiritus", 2));
        EXACT_ITEMS.put("iron_chain", of("metallum", 3, "vinculum", 2));
        EXACT_ITEMS.put("conduit", of("aqua", 10, "praecantatio", 8, "lux", 6, "sano", 4));
        EXACT_ITEMS.put("respawn_anchor", of("terra", 6, "praecantatio", 6, "spiritus", 4, "lux", 4));
        EXACT_ITEMS.put("lodestone", of("terra", 6, "metallum", 6, "iter", 6, "ordo", 4));
        EXACT_ITEMS.put("lodestone_compass", of("metallum", 3, "iter", 6, "sensus", 3));
        EXACT_ITEMS.put("crying_obsidian", of("terra", 4, "tenebrae", 3, "praecantatio", 3, "aqua", 2));
        EXACT_ITEMS.put("creaking_heart", of("arbor", 4, "tenebrae", 4, "spiritus", 4, "vinculum", 2));
        EXACT_ITEMS.put("chiseled_bookshelf", of("arbor", 4, "cognitio", 3, "vacuos", 3));
        EXACT_ITEMS.put("decorated_pot", of("terra", 4, "vacuos", 4, "sensus", 2));
        EXACT_ITEMS.put("scaffolding", of("herba", 3, "arbor", 2, "motus", 2));
        EXACT_ITEMS.put("lightning_rod", of("metallum", 4, "tempestas", 3, "potentia", 3));

        // Redstone
        EXACT_ITEMS.put("observer", of("terra", 3, "sensus", 3, "machina", 3, "potentia", 2));
        EXACT_ITEMS.put("target", of("messis", 3, "sensus", 3, "machina", 2));
        EXACT_ITEMS.put("slime_block", of("limus", 9, "motus", 3));
        EXACT_ITEMS.put("crafter", of("metallum", 4, "machina", 5, "fabrico", 5, "potentia", 2));

        // Accessories & equipment
        EXACT_ITEMS.put("spyglass", of("metallum", 3, "vitreus", 3, "sensus", 4));
        EXACT_ITEMS.put("belt", of("pannus", 3, "bestia", 2, "metallum", 1, "vinculum", 1));
        EXACT_ITEMS.put("quiver", of("pannus", 3, "bestia", 2, "telum", 3, "vacuos", 3));
        EXACT_ITEMS.put("satchel", of("vacuos", 5, "pannus", 4, "bestia", 3, "metallum", 1));
        EXACT_ITEMS.put("elytra", of("volatus", 10, "aer", 6, "alienis", 4, "iter", 4));
        EXACT_ITEMS.put("totem_of_undying", of("victus", 10, "sano", 8, "spiritus", 8, "lucrum", 6));
        EXACT_ITEMS.put("trident", of("aqua", 6, "telum", 6, "metallum", 4, "tempestas", 3));
        EXACT_ITEMS.put("crossbow", of("arbor", 3, "metallum", 2, "telum", 4, "machina", 2));
        EXACT_ITEMS.put("shield", of("arbor", 4, "metallum", 2, "tutamen", 5));
        EXACT_ITEMS.put("wolf_armor", of("tutamen", 6, "bestia", 4, "terra", 2));
        EXACT_ITEMS.put("turtle_helmet", of("tutamen", 5, "aqua", 4, "bestia", 2));
        EXACT_ITEMS.put("armor_stand", of("arbor", 4, "terra", 2, "humanus", 1));
        EXACT_ITEMS.put("warped_fungus_on_a_stick", of("arbor", 2, "herba", 2, "ignis", 1, "motus", 2));

        // Ocean, Caves, End, Nether, Nature, Animals materials
        EXACT_ITEMS.put("heart_of_the_sea", of("aqua", 8, "praecantatio", 6, "lux", 4, "sano", 2));
        EXACT_ITEMS.put("nautilus_shell", of("aqua", 3, "tutamen", 2, "mortuus", 1));
        EXACT_ITEMS.put("sea_lantern", of("lux", 6, "aqua", 4, "vitreus", 4));
        EXACT_ITEMS.put("sea_pickle", of("aqua", 2, "lux", 2, "victus", 1));
        EXACT_ITEMS.put("sponge", of("aqua", 4, "vacuos", 4, "herba", 1));
        EXACT_ITEMS.put("magma_block", of("ignis", 4, "terra", 3, "potentia", 2));
        EXACT_ITEMS.put("shroomlight", of("lux", 5, "herba", 3, "ignis", 2));
        EXACT_ITEMS.put("dried_ghast", of("spiritus", 4, "volatus", 3, "aer", 3, "aqua", 1));
        EXACT_ITEMS.put("bone_block", of("mortuus", 6, "terra", 3));
        EXACT_ITEMS.put("ancient_debris", of("metallum", 3, "ignis", 2, "terra", 3, "tenebrae", 1));
        EXACT_ITEMS.put("netherite_scrap", of("metallum", 3, "ignis", 2, "terra", 1));
        EXACT_ITEMS.put("netherite_ingot", of("metallum", 6, "ignis", 4, "tutamen", 4, "tenebrae", 2));
        EXACT_ITEMS.put("netherite_block", of("metallum", 40, "ignis", 20, "tutamen", 20, "tenebrae", 10));
        EXACT_ITEMS.put("iron_nugget", of("metallum", 1));
        EXACT_ITEMS.put("dragon_breath", of("praecantatio", 6, "alienis", 4, "aer", 3, "ignis", 2));
        EXACT_ITEMS.put("dragon_head", of("alienis", 8, "spiritus", 6, "tenebrae", 4, "corpus", 4));
        EXACT_ITEMS.put("piglin_head", of("humanus", 3, "lucrum", 3, "corpus", 2, "ignis", 2));
        EXACT_ITEMS.put("end_crystal", of("vitreus", 6, "alienis", 6, "potentia", 6, "sano", 4));
        EXACT_ITEMS.put("shulker_shell", of("tutamen", 3, "alienis", 3, "vacuos", 2));
        EXACT_ITEMS.put("chorus_fruit", of("alienis", 2, "herba", 2, "iter", 1, "fames", 1));
        EXACT_ITEMS.put("popped_chorus_fruit", of("alienis", 2, "iter", 2, "ignis", 1));
        EXACT_ITEMS.put("turtle_scute", of("tutamen", 3, "aqua", 2, "bestia", 2));
        EXACT_ITEMS.put("armadillo_scute", of("tutamen", 3, "terra", 2, "bestia", 2));
        EXACT_ITEMS.put("turtle_egg", of("victus", 3, "aqua", 2, "bestia", 2));
        EXACT_ITEMS.put("frogspawn", of("victus", 2, "aqua", 2, "limus", 1));
        EXACT_ITEMS.put("rabbit_hide", of("pannus", 2, "bestia", 1));
        EXACT_ITEMS.put("rabbit_foot", of("motus", 3, "lucrum", 2, "bestia", 2));
        EXACT_ITEMS.put("honeycomb", of("ordo", 2, "victus", 1, "fames", 1));
        EXACT_ITEMS.put("honey_bottle", of("fames", 3, "sano", 2, "victus", 2, "vitreus", 1));
        EXACT_ITEMS.put("honey_block", of("limus", 4, "fames", 4, "vinculum", 3));
        EXACT_ITEMS.put("tinted_glass", of("vitreus", 3, "tenebrae", 3));
        EXACT_ITEMS.put("powder_snow", of("gelum", 3, "aer", 1));
        EXACT_ITEMS.put("ice_ball", of("gelum", 2, "motus", 1));
        EXACT_ITEMS.put("barrier", of("ordo", 8, "tutamen", 8, "vitreus", 4));
        EXACT_ITEMS.put("light", of("lux", 8, "aer", 2));
        EXACT_ITEMS.put("dirt_path", of("terra", 2, "iter", 1));
        EXACT_ITEMS.put("straw_bed", of("messis", 4, "arbor", 2, "sano", 1));
        EXACT_ITEMS.put("dried_kelp", of("herba", 1, "fames", 1, "ignis", 1));
        EXACT_ITEMS.put("dried_kelp_block", of("herba", 4, "ignis", 3, "potentia", 2));
        EXACT_ITEMS.put("beetroot_seeds", of("herba", 1, "messis", 1));
    }

    private static void initExactEntities() {
        EXACT_ENTITIES.put("rabbit", of("bestia", 2, "motus", 2, "corpus", 1));
        EXACT_ENTITIES.put("killer_bunny", of("bestia", 3, "telum", 4, "mortuus", 2));
        EXACT_ENTITIES.put("bee", of("bestia", 2, "volatus", 2, "ordo", 2));
        EXACT_ENTITIES.put("camel", of("bestia", 4, "iter", 4, "terra", 2));
        EXACT_ENTITIES.put("armadillo", of("bestia", 3, "tutamen", 3, "terra", 2));
        EXACT_ENTITIES.put("frog", of("bestia", 2, "aqua", 2, "limus", 2));
        EXACT_ENTITIES.put("tadpole", of("bestia", 1, "aqua", 2, "victus", 1));
        EXACT_ENTITIES.put("axolotl", of("bestia", 2, "aqua", 3, "sano", 3));
        EXACT_ENTITIES.put("turtle", of("bestia", 3, "aqua", 3, "tutamen", 3));
        EXACT_ENTITIES.put("wandering_trader", of("humanus", 4, "lucrum", 3, "iter", 3));
        EXACT_ENTITIES.put("drowned", of("corpus", 3, "exanimis", 2, "aqua", 3));
        EXACT_ENTITIES.put("guardian", of("aqua", 4, "praecantatio", 3, "tutamen", 3, "telum", 2));
        EXACT_ENTITIES.put("elder_guardian", of("aqua", 8, "praecantatio", 6, "tutamen", 6, "spiritus", 4));
        EXACT_ENTITIES.put("piglin", of("humanus", 3, "lucrum", 3, "ignis", 2));
        EXACT_ENTITIES.put("piglin_brute", of("humanus", 4, "telum", 4, "lucrum", 3, "ignis", 2));
        EXACT_ENTITIES.put("hoglin", of("bestia", 4, "corpus", 3, "ignis", 2, "fames", 2));
        EXACT_ENTITIES.put("zoglin", of("bestia", 3, "exanimis", 3, "ignis", 2, "telum", 3));
        EXACT_ENTITIES.put("strider", of("bestia", 3, "ignis", 3, "iter", 3));
        EXACT_ENTITIES.put("happy_ghast", of("bestia", 4, "volatus", 4, "spiritus", 3, "aer", 3));
        EXACT_ENTITIES.put("shulker", of("alienis", 4, "tutamen", 4, "volatus", 2));
        EXACT_ENTITIES.put("endermite", of("alienis", 2, "bestia", 2, "iter", 1));
        EXACT_ENTITIES.put("creaking", of("arbor", 4, "tenebrae", 4, "spiritus", 3, "vinculum", 2));
        EXACT_ENTITIES.put("vex", of("spiritus", 3, "volatus", 3, "telum", 2));
        EXACT_ENTITIES.put("armor_stand", of("arbor", 3, "humanus", 1, "tutamen", 1));
        EXACT_ENTITIES.put("boat", of("arbor", 4, "iter", 3, "aqua", 2));
        EXACT_ENTITIES.put("chest_boat", of("arbor", 4, "iter", 3, "aqua", 2, "vacuos", 4));
        EXACT_ENTITIES.put("cushion", of("pannus", 2, "aer", 1));
        EXACT_ENTITIES.put("husk", of("corpus", 3, "exanimis", 2, "terra", 2, "fames", 2));
        EXACT_ENTITIES.put("mired", of("corpus", 3, "exanimis", 2, "aqua", 2, "terra", 1));
        EXACT_ENTITIES.put("frostbite", of("corpus", 3, "exanimis", 2, "gelum", 3));
        EXACT_ENTITIES.put("overgrown", of("corpus", 3, "exanimis", 2, "herba", 3));
        EXACT_ENTITIES.put("scorched", of("corpus", 3, "exanimis", 2, "ignis", 3));
        EXACT_ENTITIES.put("corroded", of("corpus", 3, "exanimis", 2, "venenum", 2, "perditio", 2));
        EXACT_ENTITIES.put("entangled", of("corpus", 3, "exanimis", 2, "herba", 2, "vinculum", 2));
        EXACT_ENTITIES.put("claybound", of("corpus", 3, "exanimis", 2, "terra", 3));
        EXACT_ENTITIES.put("petrified", of("corpus", 3, "exanimis", 2, "terra", 3, "tutamen", 2));
        EXACT_ENTITIES.put("parched", of("exanimis", 3, "telum", 2, "terra", 2));
        EXACT_ENTITIES.put("bogged", of("exanimis", 3, "telum", 2, "venenum", 2, "herba", 1));
        EXACT_ENTITIES.put("stray", of("exanimis", 3, "telum", 2, "gelum", 3));
        EXACT_ENTITIES.put("sprouted", of("exanimis", 3, "telum", 2, "herba", 3));
        EXACT_ENTITIES.put("charred", of("exanimis", 3, "telum", 2, "ignis", 3));
        EXACT_ENTITIES.put("caustic", of("exanimis", 3, "telum", 2, "venenum", 3));
        EXACT_ENTITIES.put("vinebound", of("exanimis", 3, "telum", 2, "herba", 2, "vinculum", 2));
        EXACT_ENTITIES.put("drifter", of("exanimis", 3, "telum", 2, "terra", 2, "aer", 1));
        EXACT_ENTITIES.put("calcified", of("exanimis", 3, "telum", 2, "terra", 3));
        EXACT_ENTITIES.put("thrown_trident", of("aqua", 4, "telum", 4, "motus", 2));
        EXACT_ENTITIES.put("ice_ball", of("gelum", 2, "motus", 1));
        EXACT_ENTITIES.put("shulker_bullet", of("alienis", 2, "volatus", 2, "motus", 2));
        EXACT_ENTITIES.put("evoker_fangs", of("praecantatio", 2, "telum", 3, "terra", 1));
        EXACT_ENTITIES.put("lingering_potion", of("aqua", 2, "praecantatio", 3, "aer", 2));
        EXACT_ENTITIES.put("area_effect_cloud", of("aer", 2, "praecantatio", 3));
        EXACT_ENTITIES.put("falling_stalactite", of("terra", 3, "motus", 2, "telum", 2));
        EXACT_ENTITIES.put("falling_tree", of("arbor", 4, "motus", 2));
    }

    private static String normalize(String name) {
        if (name == null) return "";
        String lower = name.toLowerCase(Locale.ENGLISH);
        int slash = lower.indexOf('/');
        if (slash >= 0) lower = lower.substring(0, slash);
        int colon = lower.indexOf(':');
        if (colon >= 0) lower = lower.substring(colon + 1);
        return lower;
    }

    private static boolean hasColorPrefix(String name) {
        return !stripColorPrefix(name).equals(name);
    }

    private static String stripColorPrefix(String name) {
        return name.replaceFirst(
            "^(white|orange|magenta|light_blue|yellow|lime|pink|gray|light_gray|cyan|purple|blue|brown|green|red|black)_",
            "");
    }

    private static Map<String, Integer> of(Object... pairs) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((String) pairs[i], (Integer) pairs[i + 1]);
        }
        return map;
    }

    private static void add(Map<String, Integer> map, Object... pairs) {
        for (int i = 0; i < pairs.length; i += 2) {
            addAspect(map, (String) pairs[i], (Integer) pairs[i + 1]);
        }
    }

    private static void addAspect(Map<String, Integer> map, String tag, int amount) {
        if (amount <= 0) return;
        Integer prev = map.get(tag);
        map.put(tag, prev == null ? amount : prev + amount);
    }

    private static Bridge getBridge() {
        if (bridge != null || lookupFailed) return bridge;
        try {
            bridge = new Bridge();
        } catch (ReflectiveOperationException e) {
            lookupFailed = true;
            TweaksModule.LOG.warn("Thaumcraft aspect integration disabled: " + e.getMessage());
        }
        return bridge;
    }

    /** Reflection handle to Thaumcraft 4's API, looked up once. */
    private static final class Bridge {

        private final Method getAspect;
        private final Method getTag;
        private final Constructor<?> newAspectList;
        private final Method addAspect;
        private final Method getAspects;
        private final Method getAmount;
        private final Method registerItemTag;
        private final Method registerOreTag;
        private final Method registerEntityTag;
        private final Method getObjectAspects;
        private final Object emptyEntityTagsNbt;

        Bridge() throws ReflectiveOperationException {
            Class<?> aspectClass = Class.forName("thaumcraft.api.aspects.Aspect");
            Class<?> listClass = Class.forName("thaumcraft.api.aspects.AspectList");
            Class<?> apiClass = Class.forName("thaumcraft.api.ThaumcraftApi");
            Class<?> entityNbtClass = Class.forName("thaumcraft.api.ThaumcraftApi$EntityTagsNBT");
            Class<?> entityNbtArrayClass = Array.newInstance(entityNbtClass, 0)
                .getClass();

            this.getAspect = aspectClass.getMethod("getAspect", String.class);
            this.getTag = aspectClass.getMethod("getTag");
            this.newAspectList = listClass.getConstructor();
            this.addAspect = listClass.getMethod("add", aspectClass, int.class);
            this.getAspects = listClass.getMethod("getAspects");
            this.getAmount = listClass.getMethod("getAmount", aspectClass);
            this.registerItemTag = apiClass.getMethod("registerObjectTag", ItemStack.class, listClass);
            this.registerOreTag = apiClass.getMethod("registerObjectTag", String.class, listClass);
            this.registerEntityTag = apiClass
                .getMethod("registerEntityTag", String.class, listClass, entityNbtArrayClass);
            this.getObjectAspects = findGetObjectTags();
            this.emptyEntityTagsNbt = Array.newInstance(entityNbtClass, 0);
        }

        private static Method findGetObjectTags() {
            try {
                return Class.forName("thaumcraft.common.lib.crafting.ThaumcraftCraftingManager")
                    .getMethod("getObjectTags", ItemStack.class);
            } catch (Throwable ignored) {}
            try {
                return Class.forName("thaumcraft.api.ThaumcraftApiHelper")
                    .getMethod("getObjectAspects", ItemStack.class);
            } catch (Throwable ignored) {}
            return null;
        }

        private Object toList(Map<String, Integer> aspects) throws ReflectiveOperationException {
            Object list = this.newAspectList.newInstance();
            int count = 0;
            for (Map.Entry<String, Integer> entry : aspects.entrySet()) {
                if (entry.getValue() <= 0) continue;
                Object aspect = this.getAspect.invoke(null, entry.getKey());
                if (aspect != null) {
                    this.addAspect.invoke(list, aspect, entry.getValue());
                    count++;
                }
            }
            return count == 0 ? null : list;
        }

        boolean hasAspects(ItemStack stack) {
            return !getAspects(stack).isEmpty();
        }

        Map<String, Integer> getAspects(ItemStack stack) {
            if (this.getObjectAspects == null || stack == null || stack.getItem() == null)
                return Collections.emptyMap();
            try {
                Object list = this.getObjectAspects.invoke(null, stack);
                if (list == null) return Collections.emptyMap();
                Object[] aspects = (Object[]) this.getAspects.invoke(list);
                if (aspects == null || aspects.length == 0) return Collections.emptyMap();
                Map<String, Integer> out = new LinkedHashMap<>();
                for (Object aspect : aspects) {
                    if (aspect == null) continue;
                    int amount = (Integer) this.getAmount.invoke(list, aspect);
                    if (amount > 0) out.put((String) this.getTag.invoke(aspect), amount);
                }
                return out;
            } catch (Throwable e) {
                return Collections.emptyMap();
            }
        }

        void registerOre(String ore, Map<String, Integer> aspects) {
            try {
                Object list = toList(aspects);
                if (list != null) this.registerOreTag.invoke(null, ore, list);
            } catch (Throwable ignored) {}
        }

        boolean registerItem(ItemStack stack, Map<String, Integer> aspects) {
            if (stack == null || stack.getItem() == null || aspects == null || aspects.isEmpty()) return false;
            try {
                Object list = toList(aspects);
                if (list != null) {
                    this.registerItemTag.invoke(null, stack, list);
                    return true;
                }
            } catch (Throwable ignored) {}
            return false;
        }

        boolean registerEntity(String name, Map<String, Integer> aspects) {
            if (aspects == null || aspects.isEmpty()) return false;
            try {
                Object list = toList(aspects);
                if (list != null) {
                    this.registerEntityTag.invoke(null, name, list, this.emptyEntityTagsNbt);
                    return true;
                }
            } catch (Throwable ignored) {}
            return false;
        }
    }
}
