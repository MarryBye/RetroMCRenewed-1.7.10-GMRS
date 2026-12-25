package com.marrybye.retromcrenewed.modules.redstone;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.redstone.block.BlockObserver;
import com.marrybye.retromcrenewed.modules.redstone.block.BlockSlime;
import com.marrybye.retromcrenewed.modules.redstone.block.BlockTarget;
import com.marrybye.retromcrenewed.modules.redstone.crafter.BlockCrafter;
import com.marrybye.retromcrenewed.modules.redstone.crafter.TileEntityCrafter;

import cpw.mods.fml.common.registry.GameRegistry;

public final class RedstoneBlocks {

    public static Block observer;
    public static Block target;
    public static Block slime;
    public static Block crafter;

    private RedstoneBlocks() {}

    static void init() {
        observer = GameRegistry.registerBlock(new BlockObserver(), "observer");
        target = GameRegistry.registerBlock(new BlockTarget(), "target");
        slime = GameRegistry.registerBlock(new BlockSlime(), "slime_block");
        crafter = GameRegistry.registerBlock(new BlockCrafter(), "crafter");
        GameRegistry.registerTileEntity(TileEntityCrafter.class, RetroMCRenewed.MODID + ":crafter");
        Blocks.fire.setFireInfo(target, 15, 20);
    }

    static void addRecipes() {
        GameRegistry.addShapedRecipe(
            new ItemStack(observer),
            "###",
            "RRQ",
            "###",
            '#',
            Blocks.cobblestone,
            'R',
            Items.redstone,
            'Q',
            Items.quartz);
        GameRegistry
            .addShapedRecipe(new ItemStack(target), " R ", "RHR", " R ", 'R', Items.redstone, 'H', Blocks.hay_block);
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                crafter,
                "###",
                "#C#",
                "RDR",
                '#',
                "ingotIron",
                'C',
                Blocks.crafting_table,
                'R',
                Items.redstone,
                'D',
                Blocks.dropper));
        GameRegistry.addShapedRecipe(new ItemStack(slime), "###", "###", "###", '#', Items.slime_ball);
        GameRegistry.addShapelessRecipe(new ItemStack(Items.slime_ball, 9), slime);
    }
}
