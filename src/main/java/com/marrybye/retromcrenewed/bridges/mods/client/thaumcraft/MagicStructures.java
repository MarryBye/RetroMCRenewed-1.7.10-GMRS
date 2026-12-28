package com.marrybye.retromcrenewed.bridges.mods.client.thaumcraft;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.api.info.Multiblock;
import com.marrybye.retromcrenewed.common.compat.Reading;

/**
 * What a wand makes out of blocks. The pages of the Thaumonomicon have a list for each: the vis, the size and the
 * blocks from the top to the bottom.
 */
final class MagicStructures {

    private static final int LENGTH = 5;
    /** An invisible block of Thaumcraft, which stands for a place that has to stay empty. */
    private static final int EMPTY = 15;
    private static final int NODE = 5;

    private MagicStructures() {}

    static List<Multiblock> getAll() {
        List<Multiblock> all = new ArrayList<>();
        for (Object research : Research.getAll()) {
            int count = 0;
            for (Object recipe : Research.getRecipes(research)) {
                if (!(recipe instanceof List<?>parts) || parts.size() != LENGTH
                    || !(parts.get(1) instanceof Integer)
                    || !(parts.get(LENGTH - 1) instanceof List)) continue;
                all.add(read(research, parts, count++));
            }
        }
        return all;
    }

    private static Multiblock read(Object research, List<?> parts, int number) {
        String key = Reading.get(research, "key");
        ItemStack icon = Reading.get(research, "icon_item");
        int width = (Integer) parts.get(1);
        int height = (Integer) parts.get(2);
        int depth = (Integer) parts.get(3);
        List<?> blocks = (List<?>) parts.get(LENGTH - 1);
        Multiblock structure = Multiblock
            .of(
                "thaumcraft." + key.toLowerCase(java.util.Locale.ROOT) + (number == 0 ? "" : "_" + number),
                icon == null ? findIcon(blocks) : icon)
            .name("tc.research_name." + key)
            .note("emi.retromcrenewed.multiblock.wand", Magic.describe(parts.get(0)));
        boolean hasWand = false;
        for (int i = 0; i < blocks.size() && i < width * height * depth; i++) {
            Object block = blocks.get(i);
            if (block instanceof ItemStack stack && !(stack.getItem() instanceof ItemBlock)
                && Block.getBlockFromItem(stack.getItem()) == Blocks.air) {
                hasWand |= stack.getItem() == Magic.getItem("WandCasting");
                structure.with(stack);
                continue;
            }
            Multiblock.State[] states = toStates(block);
            if (states.length == 0) continue;
            structure.put(i % width, height - 1 - i / (width * depth), i / width % depth, states);
        }
        if (!hasWand) structure.with(createWand());
        return structure;
    }

    private static ItemStack findIcon(List<?> blocks) {
        for (Object block : blocks) if (block instanceof ItemStack stack && toStates(block).length > 0) return stack;
        return createWand();
    }

    static ItemStack createWand() {
        return new ItemStack(Magic.getItem("WandCasting"));
    }

    private static Multiblock.State[] toStates(Object block) {
        if (block instanceof String ore) {
            List<Multiblock.State> states = new ArrayList<>();
            for (ItemStack stack : OreDictionary.getOres(ore)) {
                Multiblock.State[] found = toStates(stack);
                if (found.length > 0) states.add(found[0]);
            }
            return states.toArray(new Multiblock.State[0]);
        }
        if (!(block instanceof ItemStack stack) || stack.getItem() == null) return new Multiblock.State[0];
        Block type = Block.getBlockFromItem(stack.getItem());
        int damage = stack.getItemDamage() == OreDictionary.WILDCARD_VALUE ? 0 : stack.getItemDamage();
        if (type == Blocks.air || type == Magic.getBlock("blockHole") && damage == EMPTY)
            return new Multiblock.State[0];
        if (type == Magic.getBlock("blockAiry") && damage == NODE)
            return new Multiblock.State[] { Multiblock.State.appearing(type, damage) };
        return new Multiblock.State[] { new Multiblock.State(
            type,
            stack.getItem()
                .getMetadata(damage),
            new ItemStack(stack.getItem(), 1, damage)) };
    }
}
