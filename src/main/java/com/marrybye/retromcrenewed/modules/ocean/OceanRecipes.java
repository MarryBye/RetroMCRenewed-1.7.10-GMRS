package com.marrybye.retromcrenewed.modules.ocean;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.modules.ocean.block.BlockPrismarine;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockSponge;
import com.marrybye.retromcrenewed.modules.potions.Brewing;
import com.marrybye.retromcrenewed.modules.potions.PotionType;

import cpw.mods.fml.common.registry.GameRegistry;

final class OceanRecipes {

    private OceanRecipes() {}

    static void register() {
        GameRegistry.addRecipe(
            new ItemStack(OceanBlocks.prismarine, 1, BlockPrismarine.NORMAL),
            "##",
            "##",
            '#',
            OceanItems.prismarineShard);
        GameRegistry.addRecipe(
            new ItemStack(OceanBlocks.prismarine, 1, BlockPrismarine.BRICKS),
            "###",
            "###",
            "###",
            '#',
            OceanItems.prismarineShard);
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                new ItemStack(OceanBlocks.prismarine, 1, BlockPrismarine.DARK),
                "SSS",
                "SIS",
                "SSS",
                'S',
                OceanItems.prismarineShard,
                'I',
                "dyeBlack"));
        GameRegistry.addRecipe(
            new ItemStack(OceanBlocks.seaLantern),
            "SCS",
            "CCC",
            "SCS",
            'S',
            OceanItems.prismarineShard,
            'C',
            OceanItems.prismarineCrystals);
        for (int variant = 0; variant < 3; variant++) {
            ItemStack prismarineBlock = new ItemStack(OceanBlocks.prismarine, 1, variant);
            Block prismarineStairs = variant == BlockPrismarine.NORMAL ? OceanBlocks.prismarineStairs
                : variant == BlockPrismarine.BRICKS ? OceanBlocks.prismarineBrickStairs
                    : OceanBlocks.darkPrismarineStairs;
            GameRegistry.addRecipe(new ItemStack(prismarineStairs, 4), "P  ", "PP ", "PPP", 'P', prismarineBlock);
            GameRegistry.addRecipe(new ItemStack(OceanBlocks.prismarineSlab, 6, variant), "PPP", 'P', prismarineBlock);
        }

        GameRegistry.addRecipe(new ItemStack(OceanBlocks.blueIce), "###", "###", "###", '#', Blocks.packed_ice);
        // 1.7.10 has no way to craft packed ice, which would leave blue ice without a source.
        GameRegistry.addRecipe(new ItemStack(Blocks.packed_ice), "###", "###", "###", '#', Blocks.ice);
        // Recipes of other mods ask for the vanilla sponge, so both can be turned into each other.
        ItemStack drySponge = new ItemStack(OceanBlocks.sponge, 1, BlockSponge.DRY);
        GameRegistry.addShapelessRecipe(new ItemStack(Blocks.sponge), drySponge);
        GameRegistry.addShapelessRecipe(drySponge, Blocks.sponge);
        FurnaceRecipes.smelting()
            .func_151394_a(
                new ItemStack(OceanBlocks.sponge, 1, BlockSponge.WET),
                new ItemStack(OceanBlocks.sponge, 1, BlockSponge.DRY),
                0.15F);

        GameRegistry
            .addRecipe(new ItemStack(OceanBlocks.driedKelpBlock), "###", "###", "###", '#', OceanItems.driedKelp);
        GameRegistry.addShapelessRecipe(new ItemStack(OceanItems.driedKelp, 9), OceanBlocks.driedKelpBlock);
        if (OceanBlocks.magmaBlock != null) {
            GameRegistry.addRecipe(new ItemStack(OceanBlocks.magmaBlock), "##", "##", '#', Items.magma_cream);
        }
        GameRegistry.addRecipe(
            new ItemStack(OceanBlocks.conduit),
            "###",
            "#X#",
            "###",
            '#',
            OceanItems.nautilusShell,
            'X',
            OceanItems.heartOfTheSea);

        GameRegistry.addRecipe(new ItemStack(OceanItems.turtleHelmet), "XXX", "X X", 'X', OceanItems.turtleScute);
        Brewing.addPotion(OceanItems.turtleHelmet, PotionType.TURTLE_MASTER, null, null);

        FurnaceRecipes.smelting()
            .func_151396_a(OceanItems.kelp, new ItemStack(OceanItems.driedKelp), 0.1F);
        FurnaceRecipes.smelting()
            .func_151394_a(new ItemStack(OceanItems.seaPickle, 1, 0), new ItemStack(Items.dye, 1, 10), 0.1F);
        GameRegistry.registerFuelHandler(
            fuel -> fuel.getItem() == Item.getItemFromBlock(OceanBlocks.driedKelpBlock) ? 4000 : 0);
    }
}
