package com.marrybye.retromcrenewed.modules.ocean;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.item.ItemBlockMetadata;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockBlueIce;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockBubbleColumn;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockConduit;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockCoral;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockCoralFan;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockCoralPlant;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockCoralWallFan;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockDriedKelp;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockKelp;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockMagma;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockPrismarine;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockPrismarineSlab;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockPrismarineStairs;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockSeaLantern;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockSeaPickle;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockSeagrass;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockSponge;
import com.marrybye.retromcrenewed.modules.ocean.block.BlockTurtleEgg;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemBlockCoral;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemBlockCoralFan;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemBlockSponge;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemKelp;
import com.marrybye.retromcrenewed.modules.ocean.item.ItemTurtleEgg;

import cpw.mods.fml.common.registry.GameRegistry;

/** The blocks of the oceans. */
public final class OceanBlocks {

    public static Block coralBlock;
    public static Block coralPlant;
    public static Block coralFan;
    public static Block coralWallFanNorth;
    public static Block coralWallFanSouth;
    public static Block coralWallFanWest;
    public static Block coralWallFanEast;
    public static Block kelp;
    public static Block seagrass;
    public static Block seaPickle;
    public static Block turtleEgg;
    public static Block prismarine;
    public static Block prismarineStairs;
    public static Block prismarineBrickStairs;
    public static Block darkPrismarineStairs;
    public static Block prismarineSlab;
    public static Block prismarineDoubleSlab;
    public static Block seaLantern;
    public static Block sponge;
    public static Block driedKelpBlock;
    public static Block magmaBlock;
    public static Block bubbleColumn;
    public static Block blueIce;
    public static Block conduit;

    private OceanBlocks() {}

    public static Block coralWallFan(ForgeDirection facing) {
        switch (facing) {
            case NORTH:
                return coralWallFanNorth;
            case SOUTH:
                return coralWallFanSouth;
            case WEST:
                return coralWallFanWest;
            case EAST:
                return coralWallFanEast;
            default:
                return null;
        }
    }

    public static void register() {

        coralBlock = new BlockCoral().setBlockName("coral_block")
            .setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(coralBlock, ItemBlockCoral.class, "coral_block");
        for (int i = 0; i < BlockCoral.COLOUR_NAMES.length; i++)
            ModernItems.add(BlockCoral.COLOUR_NAMES[i] + "_coral_block", new ItemStack(coralBlock, 1, i));

        coralPlant = new BlockCoralPlant().setBlockName("coral_plant")
            .setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(coralPlant, ItemBlockCoral.class, "coral_plant");

        coralFan = new BlockCoralFan().setBlockName("coral_fan")
            .setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(coralFan, ItemBlockCoralFan.class, "coral_fan");

        coralWallFanNorth = new BlockCoralWallFan(ForgeDirection.NORTH).setBlockName("coral_fan");
        GameRegistry.registerBlock(coralWallFanNorth, null, "coral_wall_fan_north");
        coralWallFanSouth = new BlockCoralWallFan(ForgeDirection.SOUTH).setBlockName("coral_fan");
        GameRegistry.registerBlock(coralWallFanSouth, null, "coral_wall_fan_south");
        coralWallFanWest = new BlockCoralWallFan(ForgeDirection.WEST).setBlockName("coral_fan");
        GameRegistry.registerBlock(coralWallFanWest, null, "coral_wall_fan_west");
        coralWallFanEast = new BlockCoralWallFan(ForgeDirection.EAST).setBlockName("coral_fan");
        GameRegistry.registerBlock(coralWallFanEast, null, "coral_wall_fan_east");

        kelp = new BlockKelp().setBlockName("kelp");
        GameRegistry.registerBlock(kelp, ItemKelp.class, "kelp");
        kelp.setCreativeTab(CreativeTabs.tabDecorations);

        seagrass = new BlockSeagrass().setBlockName("seagrass")
            .setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(seagrass, ItemBlockMetadata.class, "seagrass");

        seaPickle = new BlockSeaPickle().setBlockName("sea_pickle")
            .setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(seaPickle, ItemBlockMetadata.class, "sea_pickle");

        turtleEgg = new BlockTurtleEgg().setBlockName("turtle_egg")
            .setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(turtleEgg, ItemTurtleEgg.class, "turtle_egg");

        prismarine = new BlockPrismarine().setBlockName("prismarine")
            .setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(prismarine, ItemBlockMetadata.class, "prismarine");

        prismarineStairs = new BlockPrismarineStairs(prismarine, BlockPrismarine.NORMAL, "prismarine_stairs");
        GameRegistry.registerBlock(prismarineStairs, "prismarine_stairs");
        prismarineBrickStairs = new BlockPrismarineStairs(
            prismarine,
            BlockPrismarine.BRICKS,
            "prismarine_bricks_stairs");
        GameRegistry.registerBlock(prismarineBrickStairs, "prismarine_bricks_stairs");
        darkPrismarineStairs = new BlockPrismarineStairs(prismarine, BlockPrismarine.DARK, "dark_prismarine_stairs");
        GameRegistry.registerBlock(darkPrismarineStairs, "dark_prismarine_stairs");

        prismarineSlab = new BlockPrismarineSlab(false).setBlockName("prismarine_slab");
        GameRegistry.registerBlock(prismarineSlab, null, "prismarine_slab");
        prismarineDoubleSlab = new BlockPrismarineSlab(true).setBlockName("prismarine_slab");
        GameRegistry.registerBlock(prismarineDoubleSlab, null, "prismarine_double_slab");
        GameRegistry.registerItem(
            new net.minecraft.item.ItemSlab(
                prismarineSlab,
                (net.minecraft.block.BlockSlab) prismarineSlab,
                (net.minecraft.block.BlockSlab) prismarineDoubleSlab,
                false),
            "prismarine_slab");

        blueIce = new BlockBlueIce().setBlockName("blue_ice")
            .setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(blueIce, "blue_ice");

        seaLantern = new BlockSeaLantern().setBlockName("sea_lantern")
            .setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(seaLantern, "sea_lantern");

        sponge = new BlockSponge().setBlockName("sponge")
            .setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(sponge, ItemBlockSponge.class, "sponge");
        // One sponge is enough in the creative menu; the vanilla one stays craftable for recipes that ask for it.
        net.minecraft.init.Blocks.sponge.setCreativeTab(null);

        driedKelpBlock = new BlockDriedKelp().setBlockName("dried_kelp_block")
            .setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(driedKelpBlock, "dried_kelp_block");

        if (OceanConfig.enableMagmaBlock) {
            magmaBlock = new BlockMagma().setBlockName("magma_block")
                .setCreativeTab(CreativeTabs.tabBlock);
            GameRegistry.registerBlock(magmaBlock, "magma_block");
        }

        bubbleColumn = new BlockBubbleColumn().setBlockName("bubble_column");
        GameRegistry.registerBlock(bubbleColumn, "bubble_column");

        conduit = new BlockConduit().setBlockName("conduit")
            .setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(conduit, "conduit");

    }
}
