package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.info.OreDeposit;
import com.marrybye.retromcrenewed.api.info.OreDeposits;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.OreEmiRecipe;

/** Where ores lie. */
final class OreSupport {

    private static final int TRIES = 20;

    private OreSupport() {}

    static void register(EmiRegistry registry) {
        EmiRecipeCategory category = Emi.pages("ores", new ItemStack(Blocks.diamond_ore));
        registry.addCategory(category);
        Map<ResourceLocation, Integer> used = new HashMap<>();
        List<OreDeposit> deposits = OreDeposits.getAll();
        // Dirt and stones come after them.
        deposits.sort(Comparator.comparing(deposit -> getOreNames(deposit.getBlocks()).isEmpty()));
        for (OreDeposit deposit : deposits) {
            List<ItemStack> blocks = new ArrayList<>();
            for (ItemStack block : deposit.getBlocks()) if (block != null && block.getItem() != null) blocks.add(block);
            if (blocks.isEmpty()) continue;
            ResourceLocation id = Emi.id("ore", blocks.get(0), deposit.getDimensions()[0]);
            int number = used.merge(id, 1, Integer::sum);
            if (number > 1) id = Emi.id("ore", blocks.get(0), deposit.getDimensions()[0], number);
            List<ItemStack> others = new ArrayList<>();
            for (String name : getOreNames(blocks)) others.addAll(OreDictionary.getOres(name));
            registry.addRecipe(
                new OreEmiRecipe(category, id, deposit, Emi.any(blocks), getDrops(blocks.get(0)), Emi.kinds(others)));
        }
    }

    /** Names like oreIron. The rock around the ore does not matter to those who look for it. */
    private static Set<String> getOreNames(List<ItemStack> blocks) {
        Set<String> names = new TreeSet<>();
        for (ItemStack block : blocks) if (block != null && block.getItem() != null)
            for (int id : OreDictionary.getOreIDs(block)) if (OreDictionary.getOreName(id)
                .startsWith("ore")) names.add(OreDictionary.getOreName(id));
        return names;
    }

    /** What falls out of the block, without the block itself. */
    private static List<EmiStack> getDrops(ItemStack stack) {
        List<ItemStack> drops = new ArrayList<>();
        Block block = Block.getBlockFromItem(stack.getItem());
        World world = Minecraft.getMinecraft().theWorld;
        if (world == null) return new ArrayList<>();
        // Some ores give several things, each only sometimes.
        for (int i = 0; i < TRIES; i++) {
            try {
                List<ItemStack> found = block.getDrops(world, 0, -1, 0, stack.getItemDamage(), 0);
                if (found != null) for (ItemStack drop : found)
                    if (drop != null && drop.getItem() != null && !drop.isItemEqual(stack)) drops.add(drop);
            } catch (RuntimeException e) {
                break;
            }
        }
        for (ItemStack drop : drops) drop.stackSize = 1;
        return Emi.kinds(drops);
    }
}
