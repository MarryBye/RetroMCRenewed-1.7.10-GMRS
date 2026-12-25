package com.marrybye.retromcrenewed.modules.storage;

import java.util.Arrays;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.common.world.ChestLoot;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

import cpw.mods.fml.common.registry.GameRegistry;

public final class StorageBlocks {

    public static Block chiseledBookshelf;
    public static Block shelf;
    public static Block decoratedPot;
    public static Item potterySherd;

    /** Sherds that 26.4 finds with a brush in and below desert pyramids and at desert wells. */
    private static final String[] DESERT = { "archer", "miner", "prize", "skull", "arms_up", "brewer" };

    private StorageBlocks() {}

    static void init() {
        chiseledBookshelf = GameRegistry
            .registerBlock(new BlockChiseledBookshelf(), ItemBlock.class, "chiseled_bookshelf");
        GameRegistry.registerTileEntity(TileEntityBookshelf.class, RetroMCRenewed.MODID + ":chiseled_bookshelf");
        shelf = GameRegistry.registerBlock(new BlockShelf(), ItemBlockVariants.class, "shelf");
        GameRegistry.registerTileEntity(TileEntityShelf.class, RetroMCRenewed.MODID + ":shelf");
        decoratedPot = GameRegistry.registerBlock(new BlockDecoratedPot(), ItemDecoratedPot.class, "decorated_pot");
        GameRegistry.registerTileEntity(TileEntityDecoratedPot.class, RetroMCRenewed.MODID + ":decorated_pot");
        potterySherd = new ItemPotterySherd();
        GameRegistry.registerItem(potterySherd, "pottery_sherd");
        for (int wood = 0; wood < BlockShelf.WOODS.length; wood++) {
            String name = BlockShelf.WOODS[wood] + "_shelf";
            MergedBlocks
                .addColored(name, name, shelf, Item.getItemFromBlock(shelf), RetroMCRenewed.MODID + ":shelf", wood);
        }
        Blocks.fire.setFireInfo(chiseledBookshelf, 30, 20);
        Blocks.fire.setFireInfo(shelf, 30, 20);
    }

    static void addRecipes() {
        GameRegistry
            .addRecipe(new ShapedOreRecipe(chiseledBookshelf, "###", "XXX", "###", '#', "plankWood", 'X', "slabWood"));
        for (int wood = 0; wood < BlockShelf.WOODS.length; wood++) {
            ItemStack log = getStrippedLog(BlockShelf.WOODS[wood]);
            if (log != null) GameRegistry.addShapedRecipe(new ItemStack(shelf, 6, wood), "###", "   ", "###", '#', log);
        }
        RecipeSorter.register(
            RetroMCRenewed.MODID + ":decorated_pot",
            RecipeDecoratedPot.class,
            RecipeSorter.Category.SHAPED,
            "after:minecraft:shaped");
        GameRegistry.addRecipe(new RecipeDecoratedPot());
        addLoot();
    }

    private static ItemStack getStrippedLog(String wood) {
        return switch (wood) {
            case "mangrove" -> new ItemStack(WetlandBlocks.strippedMangroveLog);
            case "bamboo" -> ModernBlocks.getStack("stripped_bamboo_block", 1);
            case "crimson", "warped" -> ModernBlocks.getStack("stripped_" + wood + "_stem", 1);
            default -> ModernBlocks.getStack("stripped_" + wood + "_log", 1);
        };
    }

    /**
     * 1.7.10 has neither brushes nor the ruins and chambers where 26.4 hides most sherds, so the chests of the same
     * places
     * have them, and all others are in dungeons.
     */
    private static void addLoot() {
        for (int i = 0; i < ItemPotterySherd.NAMES.length; i++) {
            boolean desert = Arrays.asList(DESERT)
                .contains(ItemPotterySherd.NAMES[i]);
            ChestLoot.addToChests(
                desert ? ChestGenHooks.PYRAMID_DESERT_CHEST : ChestGenHooks.DUNGEON_CHEST,
                new ItemStack(potterySherd, 1, i),
                1,
                desert ? 1 / 8.0D : 1 / 40.0D);
        }
    }
}
