package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.gen.structure.StructureNetherBridgePieces;
import net.minecraftforge.common.ChestGenHooks;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.info.LootSource;
import com.marrybye.retromcrenewed.api.info.LootSources;
import com.marrybye.retromcrenewed.common.world.ChestLoot;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.LootTally;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.LootEmiRecipe;

import cpw.mods.fml.relauncher.ReflectionHelper;

/** What is in chests, what is fished and the like. */
final class LootSupport {

    private static final int TRIES = 2000;
    private static final int CHEST_SIZE = 27;
    private static final String[] FORGE_CHESTS = { ChestGenHooks.MINESHAFT_CORRIDOR, ChestGenHooks.PYRAMID_DESERT_CHEST,
        ChestGenHooks.PYRAMID_JUNGLE_CHEST, ChestGenHooks.PYRAMID_JUNGLE_DISPENSER, ChestGenHooks.STRONGHOLD_CORRIDOR,
        ChestGenHooks.STRONGHOLD_LIBRARY, ChestGenHooks.STRONGHOLD_CROSSING, ChestGenHooks.VILLAGE_BLACKSMITH,
        ChestGenHooks.BONUS_CHEST, ChestGenHooks.DUNGEON_CHEST };

    private LootSupport() {}

    static void register(EmiRegistry registry) {
        EmiRecipeCategory category = Emi.pages("loot", new ItemStack(Blocks.chest));
        registry.addCategory(category);
        List<LootSource> sources = new ArrayList<>();
        for (String chest : FORGE_CHESTS) sources.add(ofForge(chest));
        sources.add(ofFortress());
        sources.addAll(LootSources.getAll());
        for (LootSource source : sources) {
            // The same numbers each time.
            Random random = new Random(
                source.getId()
                    .hashCode());
            LootTally tally = new LootTally();
            for (int i = 0; i < TRIES; i++) tally.add(source.roll(random));
            if (!tally.getLines()
                .isEmpty())
                registry.addRecipe(new LootEmiRecipe(category, Emi.id("loot", source.getId()), source, tally));
        }
    }

    private static LootSource ofForge(String chest) {
        ItemStack icon = new ItemStack(
            chest.equals(ChestGenHooks.PYRAMID_JUNGLE_DISPENSER) ? Blocks.dispenser : Blocks.chest);
        return LootSource.of("forge." + chest, () -> icon, random -> {
            ChestGenHooks info = ChestGenHooks.getInfo(chest);
            return generate(random, info.getItems(random), info.getCount(random));
        });
    }

    private static List<ItemStack> generate(Random random, WeightedRandomChestContent[] items, int count) {
        IInventory chest = new InventoryBasic("", false, CHEST_SIZE);
        WeightedRandomChestContent.generateChestContents(random, items, chest, count);
        return LootSource.getContent(chest);
    }

    /** The game has these things in a class that others do not see. */
    private static LootSource ofFortress() {
        WeightedRandomChestContent[] items = {};
        for (Class<?> piece : StructureNetherBridgePieces.class.getDeclaredClasses()) if (piece.getSimpleName()
            .equals("Piece")) items = ReflectionHelper.getPrivateValue(uncheck(piece), null, "field_111019_a");
        WeightedRandomChestContent[] all = ChestLoot.addFortressItems(items);
        return LootSource.of(
            "forge." + ChestLoot.NETHER_FORTRESS,
            () -> new ItemStack(Blocks.chest),
            random -> generate(random, all, 2 + random.nextInt(4)));
    }

    @SuppressWarnings("unchecked")
    private static Class<Object> uncheck(Class<?> type) {
        return (Class<Object>) type;
    }
}
