package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockOre;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.IPlantable;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiInfoRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.common.item.OreNames;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiRecipes;

/** Says what is known about things that nothing else explains, so that nobody has to guess whether EMI is broken. */
final class UnknownSupport {

    private static final String[] NATURAL = { "ore", "log", "treeLeaves", "treeSapling", "crop" };

    private UnknownSupport() {}

    /** After the plugins of all mods. */
    static void register(EmiRegistry registry) {
        registry.addDeferredRecipes(UnknownSupport::add);
    }

    private static void add(Consumer<EmiRecipe> recipes) {
        Set<Object> explained = new HashSet<>();
        for (EmiRecipe recipe : EmiRecipes.getAdded())
            for (EmiStack made : recipe.getOutputs()) explained.add(made.getKey());
        int number = 0;
        for (EmiStack stack : new ArrayList<>(EmiApi.getIndexStacks())) {
            if (!explained.add(stack.getKey())) continue;
            ItemStack item = stack.getItemStack();
            String text = item == null || item.getItem() == null ? "unknown" : describe(item);
            recipes.accept(
                new EmiInfoRecipe(
                    Collections.singletonList(stack),
                    Collections.singletonList(Text.translatable("emi.retromcrenewed.info." + text)),
                    Emi.id("info/" + text, number++)));
        }
    }

    private static String describe(ItemStack item) {
        if (item.getItem() instanceof ItemMonsterPlacer || isCreative(item.getUnlocalizedName())
            || isCreative(
                item.getItem()
                    .getClass()
                    .getSimpleName()))
            return "never";
        Block block = Block.getBlockFromItem(item.getItem());
        if (isNatural(block) || isNatural(OreNames.get(item))) return "unseen";
        return block == Blocks.air ? "unknown" : "block";
    }

    /** By the names that mods give to spawn eggs and to things for the creative mode. */
    static boolean isCreative(String name) {
        String small = name.toLowerCase(Locale.ROOT);
        return small.contains("creative") || small.contains("spawn") && small.contains("egg");
    }

    private static boolean isNatural(Block block) {
        return block != Blocks.air && (block instanceof BlockLeavesBase || block instanceof BlockLog
            || block instanceof BlockOre
            || block instanceof IPlantable);
    }

    static boolean isNatural(List<String> names) {
        for (String name : names) for (String start : NATURAL) if (name.startsWith(start)) return true;
        return false;
    }
}
