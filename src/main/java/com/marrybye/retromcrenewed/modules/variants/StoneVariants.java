package com.marrybye.retromcrenewed.modules.variants;

import static com.marrybye.retromcrenewed.common.shape.ShapePattern.BRICKS;
import static com.marrybye.retromcrenewed.common.shape.ShapePattern.CHISELED;
import static com.marrybye.retromcrenewed.common.shape.ShapePattern.COBBLED;
import static com.marrybye.retromcrenewed.common.shape.ShapePattern.CRACKED_BRICKS;
import static com.marrybye.retromcrenewed.common.shape.ShapePattern.ENGRAVED;
import static com.marrybye.retromcrenewed.common.shape.ShapePattern.POLISHED;
import static com.marrybye.retromcrenewed.common.shape.ShapePattern.SMOOTH;
import static com.marrybye.retromcrenewed.common.shape.ShapePattern.TILES;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.common.shape.ShapePattern;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.caves.block.CaveBlocks;
import com.marrybye.retromcrenewed.modules.ocean.OceanBlocks;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

import cpw.mods.fml.common.registry.GameRegistry;

/** Gives the stones of 26.4 the shapes and patterns that they lack there. */
final class StoneVariants {

    static final ShapePattern[] ALL = { COBBLED, POLISHED, SMOOTH, BRICKS, CRACKED_BRICKS, TILES, CHISELED, ENGRAVED };

    private StoneVariants() {}

    static void init() {
        add("stone", Blocks.stone, 0, POLISHED, TILES, ENGRAVED);
        add("cobblestone", Blocks.cobblestone, 0);
        add("sandstone", Blocks.sandstone, 0, COBBLED, POLISHED, BRICKS, CRACKED_BRICKS, TILES, ENGRAVED);
        add("red_sandstone", COBBLED, POLISHED, BRICKS, CRACKED_BRICKS, TILES, ENGRAVED);
        for (String stone : new String[] { "granite", "diorite", "andesite", "deepslate", "tuff", "basalt",
            "scorched_stone", "sulfur", "cinnabar" }) add(stone, ALL);
        add("smooth_basalt");
        // Their bricks are called polished in 26.4.
        add("calcite", COBBLED, SMOOTH, TILES, CHISELED, ENGRAVED);
        add("blackstone", COBBLED, SMOOTH, TILES, ENGRAVED);
        add("dripstone", CaveBlocks.dripstoneBlock, 0, ALL);
        add("red_dripstone", CaveBlocks.redDripstoneBlock, 0, ALL);
        add("netherrack", Blocks.netherrack, 0, ALL);
        add("end_stone", Blocks.end_stone, 0, ALL);
        add("obsidian", Blocks.obsidian, 0, ALL);
        add("purpur", POLISHED, SMOOTH, BRICKS, CRACKED_BRICKS, TILES, CHISELED, ENGRAVED);
        add("quartz", Blocks.quartz_block, 0, POLISHED, CRACKED_BRICKS, TILES, ENGRAVED);
        ModernBlocks.Variant quartzBricks = ModernBlocks.find("quartz_bricks");
        add("quartz_brick", quartzBricks.block, quartzBricks.meta);
        add(
            "prismarine",
            OceanBlocks.prismarine,
            0,
            COBBLED,
            POLISHED,
            SMOOTH,
            CRACKED_BRICKS,
            TILES,
            CHISELED,
            ENGRAVED);
        add("prismarine_brick", OceanBlocks.prismarine, 1);
        add("dark_prismarine", OceanBlocks.prismarine, 2);
        add("mud_brick", WetlandBlocks.mudBricks, 0);
        add("packed_mud", WetlandBlocks.packedMud, 0, POLISHED, SMOOTH, TILES, CHISELED, ENGRAVED);
        addTerracotta("terracotta", Blocks.hardened_clay, 0);
        for (int color = 0; color < ModernBlocks.COLORS.length; color++) {
            addTerracotta(ModernBlocks.COLORS[color] + "_terracotta", Blocks.stained_hardened_clay, color);
        }
        for (ShapeMaterial material : new ArrayList<>(ShapeMaterials.getAll())) {
            if (material.kind == ShapeKind.STONE) complete(material);
        }
        merge();
    }

    /** These were blocks of the ocean and the wetlands. */
    private static void merge() {
        ShapeMaterial mud = ShapeMaterials.byId("mud_brick");
        for (Shape shape : new Shape[] { Shape.STAIRS, Shape.SLAB, Shape.DOUBLE_SLAB, Shape.WALL })
            MergedBlocks.add(mud, shape);
        ShapeMaterial[] prismarine = { ShapeMaterials.byId("prismarine"), ShapeMaterials.byId("prismarine_brick"),
            ShapeMaterials.byId("dark_prismarine") };
        String[] stairs = { "prismarine_stairs", "prismarine_bricks_stairs", "dark_prismarine_stairs" };
        for (int i = 0; i < stairs.length; i++) MergedBlocks.add(stairs[i], stairs[i], Shape.STAIRS, prismarine[i]);
        for (Shape shape : new Shape[] { Shape.SLAB, Shape.DOUBLE_SLAB }) {
            String name = "prismarine" + shape.suffix;
            MergedBlocks.add(name, name, shape, prismarine);
        }
    }

    private static void addTerracotta(String name, Block block, int meta) {
        add(name, block, meta, POLISHED, SMOOTH, BRICKS, CRACKED_BRICKS, TILES, CHISELED, ENGRAVED);
    }

    /** A block that has its name of 26.4 in {@link ModernBlocks}, or a material with shapes. */
    private static void add(String name, ShapePattern... patterns) {
        ShapeMaterial known = ShapeMaterials.byId(name);
        if (known != null) {
            addPatterns(known, patterns);
        } else {
            ModernBlocks.Variant full = ModernBlocks.find(name);
            add(name, full.block, full.meta, patterns);
        }
    }

    private static void add(String name, Block block, int meta, ShapePattern... patterns) {
        addPatterns(ShapeMaterials.add(name, block, meta), patterns);
    }

    /** What 26.4 has stays a block of its own. */
    static boolean hasOwn(String name) {
        return ModernBlocks.isOwn(name) || BlockCubes.has(name);
    }

    static void addPatterns(ShapeMaterial material, ShapePattern... patterns) {
        if (!VariantsConfig.patterns && !material.isForeign()) return;
        for (ShapePattern pattern : patterns) {
            if (!material.isForeign() && hasOwn(pattern.nameOf(material.name, false))) continue;
            material.with(pattern)
                .add(Shape.CUBE, Shape.STAIRS, Shape.SLAB, Shape.WALL);
        }
    }

    /** Adds the missing stairs, slab and wall, and their recipes where 1.7.10 makes nothing else in the same way. */
    private static void complete(ShapeMaterial material) {
        Cutting.add(material);
        ItemStack full = material.getFull(1);
        if (KnownParts.get(material, Shape.STAIRS, 1) == null) {
            material.add(Shape.STAIRS);
            GameRegistry.addRecipe(material.getStack(Shape.STAIRS, 4), "#  ", "## ", "###", '#', full);
        }
        if (KnownParts.get(material, Shape.SLAB, 1) == null) {
            material.add(Shape.SLAB);
            // This gives the slab of smooth stone.
            if (material.getBlock() != Blocks.stone) {
                GameRegistry.addRecipe(material.getStack(Shape.SLAB, 6), "###", '#', full);
            }
        }
        if (KnownParts.get(material, Shape.WALL, 1) == null) {
            material.add(Shape.WALL);
            GameRegistry.addRecipe(material.getStack(Shape.WALL, 6), "###", "###", '#', full);
        }
    }
}
