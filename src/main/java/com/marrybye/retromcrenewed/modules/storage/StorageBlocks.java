package com.marrybye.retromcrenewed.modules.storage;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandBlocks;

import cpw.mods.fml.common.registry.GameRegistry;

public final class StorageBlocks {

    public static Block chiseledBookshelf;
    public static Block shelf;
    public static Block decoratedPot;

    private StorageBlocks() {}

    static void init() {
        chiseledBookshelf = GameRegistry
            .registerBlock(new BlockChiseledBookshelf(), ItemBlock.class, "chiseled_bookshelf");
        GameRegistry.registerTileEntity(TileEntityBookshelf.class, RetroMCRenewed.MODID + ":chiseled_bookshelf");
        shelf = GameRegistry.registerBlock(new BlockShelf(), ItemBlockVariants.class, "shelf");
        GameRegistry.registerTileEntity(TileEntityShelf.class, RetroMCRenewed.MODID + ":shelf");
        decoratedPot = GameRegistry.registerBlock(new BlockDecoratedPot(), ItemBlock.class, "decorated_pot");
        GameRegistry.registerTileEntity(TileEntityDecoratedPot.class, RetroMCRenewed.MODID + ":decorated_pot");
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
        GameRegistry.addShapedRecipe(new ItemStack(decoratedPot), " # ", "# #", " # ", '#', Items.brick);
    }

    private static ItemStack getStrippedLog(String wood) {
        return switch (wood) {
            case "mangrove" -> new ItemStack(WetlandBlocks.strippedMangroveLog);
            case "bamboo" -> ModernBlocks.getStack("stripped_bamboo_block", 1);
            case "crimson", "warped" -> ModernBlocks.getStack("stripped_" + wood + "_stem", 1);
            default -> ModernBlocks.getStack("stripped_" + wood + "_log", 1);
        };
    }
}
