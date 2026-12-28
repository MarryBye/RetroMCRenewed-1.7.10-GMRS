package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import com.marrybye.retromcrenewed.modules.emisupport.client.info.OrePlace;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.OreEmiRecipe;

/** Where ores lie. */
final class OreSupport {

    private static final int TRIES = 20;

    private OreSupport() {}

    static void register(EmiRegistry registry) {
        EmiRecipeCategory category = Emi.pages("ores", new ItemStack(Blocks.diamond_ore));
        registry.addCategory(category);
        Map<ResourceLocation, Integer> used = new HashMap<>();
        List<OrePlace> places = OrePlace.getAll();
        // Stones come after them.
        places.sort(
            Comparator.comparing(
                place -> OrePlace.getOreNames(place.blocks)
                    .isEmpty()));
        for (OrePlace place : places) {
            ResourceLocation id = Emi.id("ore", place.blocks.get(0), place.dimensions[0]);
            int number = used.merge(id, 1, Integer::sum);
            if (number > 1) id = Emi.id("ore", place.blocks.get(0), place.dimensions[0], number);
            List<ItemStack> others = new ArrayList<>();
            for (String name : OrePlace.getOreNames(place.blocks)) others.addAll(OreDictionary.getOres(name));
            registry.addRecipe(
                new OreEmiRecipe(
                    category,
                    id,
                    place,
                    Emi.any(place.blocks),
                    getDrops(place.blocks.get(0)),
                    Emi.kinds(others)));
        }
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
