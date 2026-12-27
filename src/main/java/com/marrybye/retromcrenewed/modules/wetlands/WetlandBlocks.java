package com.marrybye.retromcrenewed.modules.wetlands;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.block.BeeFlowers;
import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockFrogspawn;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangroveLeaves;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangroveLog;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangrovePropagule;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMangroveRoots;
import com.marrybye.retromcrenewed.modules.wetlands.block.BlockMud;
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
    public static Block mangroveLog;
    public static Block strippedMangroveLog;
    public static ItemStack mangrovePlanks;
    public static Block mangroveLeaves;
    public static Block mangroveRoots;
    public static Block muddyMangroveRoots;
    public static Block mangrovePropagule;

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

        mangrovePlanks = BlockCubes.add("mangrove_planks", 2, 3, Block.soundTypeWood);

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
        BeeFlowers.add(mangrovePropagule);
        GameRegistry.registerBlock(mangrovePropagule, "mangrove_propagule");
    }
}
