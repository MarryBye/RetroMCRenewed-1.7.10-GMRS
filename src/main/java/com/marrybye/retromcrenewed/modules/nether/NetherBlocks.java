package com.marrybye.retromcrenewed.modules.nether;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.common.item.FireproofItems;
import com.marrybye.retromcrenewed.modules.materials.MaterialItems;
import com.marrybye.retromcrenewed.modules.nether.block.BlockAncientDebris;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNether;
import com.marrybye.retromcrenewed.modules.nether.block.BlockNetherGoldOre;

import cpw.mods.fml.common.registry.GameRegistry;

public final class NetherBlocks {

    private static final int DIAMOND = 3;

    public static Block netherGoldOre;
    public static Block ancientDebris;
    public static Block netheriteBlock;

    private NetherBlocks() {}

    static void init() {
        netherGoldOre = register("nether_gold_ore", new BlockNetherGoldOre());
        ancientDebris = register("ancient_debris", new BlockAncientDebris());
        netheriteBlock = register(
            "netherite_block",
            new BlockNether("netherite_block", Material.iron, 50, 1200, DIAMOND) {

                @Override
                public boolean isBeaconBase(IBlockAccess world, int x, int y, int z, int beaconX, int beaconY,
                    int beaconZ) {
                    return true;
                }
            });
        FireproofItems.add(Item.getItemFromBlock(ancientDebris), Item.getItemFromBlock(netheriteBlock));
        // Not oreGold: the ores module would replace it with its own gold ore, which does not drop nuggets.
        OreDictionary.registerOre("oreNetherGold", netherGoldOre);
        OreDictionary.registerOre("blockNetherite", netheriteBlock);
    }

    static void addRecipes() {
        ItemStack ingot = new ItemStack(MaterialItems.netheriteIngot);
        GameRegistry.addRecipe(new ItemStack(netheriteBlock), "###", "###", "###", '#', ingot);
        GameRegistry.addShapelessRecipe(new ItemStack(MaterialItems.netheriteIngot, 9), netheriteBlock);
        GameRegistry.addSmelting(ancientDebris, new ItemStack(MaterialItems.netheriteScrap), 2);
        GameRegistry.addSmelting(netherGoldOre, new ItemStack(Items.gold_ingot), 1);
    }

    private static Block register(String name, Block block) {
        return GameRegistry.registerBlock(block, name);
    }
}
