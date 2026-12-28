package com.marrybye.retromcrenewed.common.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;

/** What axes and shovels make of blocks. Modules add their logs and soils; those with the tools do the work. */
public final class ToolWork {

    private static final Map<Block, Block> STRIPPED = new HashMap<>();
    private static final Map<Block, Map<Integer, ShapeMaterial>> FOREIGN = new HashMap<>();
    private static final List<IStripping> RULES = new ArrayList<>();
    private static final Set<Block> EARTH = new HashSet<>();

    static {
        EARTH.add(Blocks.grass);
        EARTH.add(Blocks.dirt);
        EARTH.add(Blocks.mycelium);
    }

    private ToolWork() {}

    /** For blocks with several kinds of wood. */
    public interface IStripping {

        /** The block without its bark, or null if this says nothing about it. */
        ModernBlocks.Variant strip(Block log, int meta);
    }

    /** A log of its own block, and what an axe makes of it. The bits of the axis are the same. */
    public static void addStripped(Block log, Block stripped) {
        STRIPPED.put(log, stripped);
    }

    /** A log of another mod. The metadata is its kind, without the axis. */
    public static void addStripped(Block log, int meta, ShapeMaterial wood) {
        FOREIGN.computeIfAbsent(log, key -> new HashMap<>())
            .put(meta, wood);
    }

    public static void addStripped(IStripping rule) {
        RULES.add(rule);
    }

    /** A block that a shovel turns into a path. */
    public static void addEarth(Block block) {
        EARTH.add(block);
    }

    public static Set<Block> getEarth() {
        return Collections.unmodifiableSet(EARTH);
    }

    /** The block without its bark, or null for one that has none and for those of other mods. */
    public static ModernBlocks.Variant getStripped(Block log, int meta) {
        if (STRIPPED.containsKey(log)) return new ModernBlocks.Variant(STRIPPED.get(log), meta);
        for (IStripping rule : RULES) {
            ModernBlocks.Variant stripped = rule.strip(log, meta);
            if (stripped != null) return stripped;
        }
        return null;
    }

    /** The wood of a log of another mod, or null. */
    public static ShapeMaterial getForeign(Block log, int meta) {
        return FOREIGN.getOrDefault(log, Collections.emptyMap())
            .get(meta);
    }

    /** What an axe makes of a log as an item, also of those of other mods. Null if it does nothing. */
    public static ItemStack getStrippedStack(Block log, int meta) {
        ShapeMaterial foreign = getForeign(log, meta);
        if (foreign != null) return foreign.getStack(Shape.STRIPPED_LOG, 1);
        ModernBlocks.Variant stripped = getStripped(log, meta);
        return stripped == null ? null : stripped.toStack(1);
    }
}
