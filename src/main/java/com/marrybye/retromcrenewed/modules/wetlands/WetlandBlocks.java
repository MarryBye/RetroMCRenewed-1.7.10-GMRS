package com.marrybye.retromcrenewed.modules.wetlands;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;

import com.marrybye.retromcrenewed.modules.wetlands.block.BlockFrogspawn;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangroveDoor;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangroveFenceGate;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangroveLeaves;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangroveLog;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangrovePlanks;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangrovePropagule;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangroveRoots;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangroveSlab;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangroveStairs;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangroveTrapdoor;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMud;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMudBrickSlab;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMudBrickStairs;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMudBrickWall;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMudBricks;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMuddyMangroveRoots;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockPackedMud;
import com.marrybye.retromcrenewed.modules.wetlands.item.ItemFrogspawn;

import cpw.mods.fml.common.registry.GameRegistry;

/** The blocks of the mangrove swamps. */
public final class WetlandBlocks {

    public static Block frogspawn;
    public static Block mud;
    public static Block packedMud;
    public static Block mudBricks;
    public static Block mudBrickStairs;
    public static Block mudBrickSlab;
    public static Block mudBrickDoubleSlab;
    public static Block mudBrickWall;
    public static Block mangroveLog;
    public static Block strippedMangroveLog;
    public static Block mangrovePlanks;
    public static Block mangroveLeaves;
    public static Block mangroveRoots;
    public static Block muddyMangroveRoots;
    public static Block mangrovePropagule;
    public static Block mangroveStairs;
    public static Block mangroveSlab;
    public static Block mangroveDoubleSlab;
    public static Block mangroveFence;
    public static Block mangroveFenceGate;
    public static Block mangroveDoor;
    public static Block mangroveTrapdoor;

    private WetlandBlocks() {}

    public static void register() {
        frogspawn = new BlockFrogspawn().setBlockName("frogspawn")
            .setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(frogspawn, ItemFrogspawn.class, "frogspawn");

        mud = new BlockMud().setBlockName("mud")
            .setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(mud, "mud");

        packedMud = new BlockPackedMud().setBlockName("packed_mud")
            .setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(packedMud, "packed_mud");

        mudBricks = new BlockMudBricks().setBlockName("mud_bricks")
            .setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(mudBricks, "mud_bricks");

        mudBrickStairs = new BlockMudBrickStairs();
        GameRegistry.registerBlock(mudBrickStairs, "mud_brick_stairs");

        mudBrickSlab = new BlockMudBrickSlab(false).setBlockName("mud_brick_slab");
        mudBrickDoubleSlab = new BlockMudBrickSlab(true).setBlockName("mud_brick_slab");
        GameRegistry.registerBlock(mudBrickSlab, null, "mud_brick_slab");
        GameRegistry.registerBlock(mudBrickDoubleSlab, null, "mud_brick_double_slab");
        GameRegistry.registerItem(
            new net.minecraft.item.ItemSlab(
                mudBrickSlab,
                (net.minecraft.block.BlockSlab) mudBrickSlab,
                (net.minecraft.block.BlockSlab) mudBrickDoubleSlab,
                false),
            "mud_brick_slab");

        mudBrickWall = new BlockMudBrickWall().setBlockName("mud_brick_wall");
        GameRegistry.registerBlock(mudBrickWall, "mud_brick_wall");

        mangroveLog = new BlockMangroveLog(
            "mangrove_log",
            "retromcrenewed:mangrove_log",
            "retromcrenewed:mangrove_log_top",
            2.0F,
            2.0F).setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(mangroveLog, "mangrove_log");

        strippedMangroveLog = new BlockMangroveLog(
            "stripped_mangrove_log",
            "retromcrenewed:stripped_mangrove_log",
            "retromcrenewed:stripped_mangrove_log_top",
            2.0F,
            2.0F).setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(strippedMangroveLog, "stripped_mangrove_log");

        mangrovePlanks = new BlockMangrovePlanks().setBlockName("mangrove_planks")
            .setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(mangrovePlanks, "mangrove_planks");

        mangroveLeaves = new BlockMangroveLeaves().setBlockName("mangrove_leaves")
            .setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(mangroveLeaves, "mangrove_leaves");

        mangroveRoots = new BlockMangroveRoots().setBlockName("mangrove_roots")
            .setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(mangroveRoots, "mangrove_roots");

        muddyMangroveRoots = new BlockMuddyMangroveRoots().setCreativeTab(CreativeTabs.tabBlock);
        GameRegistry.registerBlock(muddyMangroveRoots, "muddy_mangrove_roots");

        mangrovePropagule = new BlockMangrovePropagule().setBlockName("mangrove_propagule")
            .setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(mangrovePropagule, "mangrove_propagule");

        mangroveStairs = new BlockMangroveStairs();
        GameRegistry.registerBlock(mangroveStairs, "mangrove_stairs");

        mangroveSlab = new BlockMangroveSlab(false).setBlockName("mangrove_slab");
        mangroveDoubleSlab = new BlockMangroveSlab(true).setBlockName("mangrove_slab");
        GameRegistry.registerBlock(mangroveSlab, null, "mangrove_slab");
        GameRegistry.registerBlock(mangroveDoubleSlab, null, "mangrove_double_slab");
        GameRegistry.registerItem(
            new net.minecraft.item.ItemSlab(
                mangroveSlab,
                (net.minecraft.block.BlockSlab) mangroveSlab,
                (net.minecraft.block.BlockSlab) mangroveDoubleSlab,
                false),
            "mangrove_slab");

        mangroveFence = new net.minecraft.block.BlockFence(
            "retromcrenewed:mangrove_planks",
            net.minecraft.block.material.Material.wood).setHardness(2.0F)
                .setResistance(5.0F)
                .setStepSound(Block.soundTypeWood)
                .setBlockName("mangrove_fence")
                .setCreativeTab(CreativeTabs.tabDecorations);
        GameRegistry.registerBlock(mangroveFence, "mangrove_fence");

        mangroveFenceGate = new BlockMangroveFenceGate().setBlockName("mangrove_fence_gate");
        GameRegistry.registerBlock(mangroveFenceGate, "mangrove_fence_gate");

        mangroveDoor = new BlockMangroveDoor();
        GameRegistry.registerBlock(mangroveDoor, null, "mangrove_door");

        mangroveTrapdoor = new BlockMangroveTrapdoor().setBlockName("mangrove_trapdoor");
        GameRegistry.registerBlock(mangroveTrapdoor, "mangrove_trapdoor");
    }
}
