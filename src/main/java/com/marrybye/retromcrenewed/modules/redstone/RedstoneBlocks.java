package com.marrybye.retromcrenewed.modules.redstone;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.redstone.block.BlockObserver;
import com.marrybye.retromcrenewed.modules.redstone.block.BlockSlime;
import com.marrybye.retromcrenewed.modules.redstone.block.BlockTarget;

import cpw.mods.fml.common.registry.GameRegistry;

public final class RedstoneBlocks {

    public static Block observer;
    public static Block target;
    public static Block slime;

    private RedstoneBlocks() {}

    static void init() {
        observer = GameRegistry.registerBlock(new BlockObserver(), "observer");
        target = GameRegistry.registerBlock(new BlockTarget(), "target");
        slime = GameRegistry.registerBlock(new BlockSlime(), "slime_block");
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
        GameRegistry.addShapedRecipe(new ItemStack(slime), "###", "###", "###", '#', Items.slime_ball);
        GameRegistry.addShapelessRecipe(new ItemStack(Items.slime_ball, 9), slime);
    }
}
