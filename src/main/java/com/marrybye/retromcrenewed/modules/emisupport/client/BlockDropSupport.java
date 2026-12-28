package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.IGrowable;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.LootTally;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.MobLoot;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.BlockDropsEmiRecipe;

/**
 * Blocks that drop something else than themselves. The blocks are asked, so it is right for those of other mods too.
 */
final class BlockDropSupport {

    private static final int TRIES = 300;
    private static final int FEW_TRIES = 20;
    private static final int RIPE = 7;

    private BlockDropSupport() {}

    static void register(EmiRegistry registry) {
        EmiRecipeCategory category = Emi.pages("block_drops", new ItemStack(Items.iron_pickaxe));
        registry.addCategory(category);
        World world = MobLoot.getWorld();
        Set<Object> done = new HashSet<>();
        for (ItemStack stack : KnownItems.find(stack -> stack.getItem() instanceof ItemBlock)) {
            // The same machine empty and full.
            if (!done.add(LootTally.kindOf(stack))) continue;
            Block block = Block.getBlockFromItem(stack.getItem());
            int meta = stack.getItem()
                .getMetadata(stack.getItemDamage());
            add(registry, category, stack, roll(world, block, meta, stack));
        }
        for (Object entry : Block.blockRegistry) {
            Block plant = (Block) entry;
            if (!isCrop(plant)) continue;
            // What a young plant drops is its seed.
            List<ItemStack> seeds = drop(world, plant, 0);
            if (seeds.isEmpty()) continue;
            int ripe = plant instanceof BlockCrops ? RIPE : findRipe(world, plant, seeds.get(0));
            LootTally drops = ripe == 0 ? new LootTally() : roll(world, plant, ripe, null);
            add(registry, category, seeds.get(0), drops);
        }
    }

    /** Flowers and grass have several kinds in the metadata instead of an age. */
    private static boolean isCrop(Block block) {
        if (block instanceof BlockCrops) return true;
        Item item = Item.getItemFromBlock(block);
        return (block instanceof IGrowable || block instanceof IPlantable) && (item == null || !item.getHasSubtypes());
    }

    /** The age at which something else than the seed falls down first; 0 if it never does. */
    private static int findRipe(World world, Block plant, ItemStack seed) {
        for (int age = 1; age < 16; age++) for (int i = 0; i < FEW_TRIES; i++) {
            for (ItemStack stack : drop(world, plant, age)) if (!stack.isItemEqual(seed)) return age;
        }
        return 0;
    }

    private static void add(EmiRegistry registry, EmiRecipeCategory category, ItemStack source, LootTally drops) {
        if (!drops.getLines()
            .isEmpty()) registry.addRecipe(new BlockDropsEmiRecipe(category, Emi.id("drops", source), source, drops));
    }

    /** Empty if the block only drops itself. */
    private static LootTally roll(World world, Block block, int meta, ItemStack itself) {
        LootTally tally = new LootTally();
        world.rand.setSeed(Block.getIdFromBlock(block) * 31L + meta);
        for (int i = 0; i < TRIES; i++) {
            List<ItemStack> drops = drop(world, block, meta);
            // Nearly all blocks drop themselves every time, there is no need to ask them again.
            if (itself != null && drops.stream()
                .anyMatch(
                    drop -> drop.getItem() == itself.getItem()
                        && (drop.getItemDamage() == itself.getItemDamage() || drop.getItem()
                            .isDamageable())))
                return new LootTally();
            tally.add(drops);
        }
        return tally;
    }

    private static List<ItemStack> drop(World world, Block block, int meta) {
        try {
            List<ItemStack> drops = block.getDrops(world, 0, 0, 0, meta, 0);
            if (drops == null) return Collections.emptyList();
            List<ItemStack> found = new ArrayList<>(drops);
            found.removeIf(stack -> stack == null || stack.getItem() == null);
            return found;
        } catch (RuntimeException e) {
            // It needs its tile entity or its neighbours to know.
            return Collections.emptyList();
        }
    }
}
