package com.marrybye.retromcrenewed.modules.workstations;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.api.carry.CarriableBlocks;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockBarrel;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockBell;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockBlastFurnace;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockCartographyTable;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockComposter;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockFletchingTable;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockGrindstone;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockLectern;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockLoom;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockSmithingTable;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockSmoker;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockStonecutter;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityBarrel;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityBell;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityGrindstone;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityLectern;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityMachineFurnace;

import cpw.mods.fml.common.registry.GameRegistry;

public class WorkstationBlocks {

    public static BlockLectern lectern;
    public static BlockGrindstone grindstone;
    public static BlockComposter composter;
    public static BlockBlastFurnace blastFurnace;
    public static BlockSmoker smoker;
    public static BlockBarrel barrel;
    public static BlockStonecutter stonecutter;
    public static BlockCartographyTable cartographyTable;
    public static BlockLoom loom;
    public static BlockSmithingTable smithingTable;
    public static BlockFletchingTable fletchingTable;
    public static BlockBell bell;

    public static void init() {
        if (WorkstationsConfig.enableLectern) {
            lectern = new BlockLectern();
            GameRegistry.registerBlock(lectern, "lectern");
            GameRegistry.registerTileEntity(TileEntityLectern.class, "vtb_lectern");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(lectern),
                    "SSS",
                    " B ",
                    " S ",
                    'S',
                    "slabWood",
                    'B',
                    Blocks.bookshelf));
        }

        if (WorkstationsConfig.enableGrindstone) {
            grindstone = new BlockGrindstone();
            GameRegistry.registerBlock(grindstone, "grindstone");
            GameRegistry.registerTileEntity(TileEntityGrindstone.class, "vtb_grindstone");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(grindstone),
                    "I-I",
                    "# #",
                    'I',
                    Items.stick,
                    '-',
                    new ItemStack(Blocks.stone_slab, 1, 0),
                    '#',
                    "plankWood"));
        }

        if (WorkstationsConfig.enableComposter) {
            composter = new BlockComposter();
            GameRegistry.registerBlock(composter, "composter");
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(composter), "# #", "# #", "###", '#', "slabWood"));
        }

        if (WorkstationsConfig.enableBlastFurnace) {
            blastFurnace = new BlockBlastFurnace();
            GameRegistry.registerBlock(blastFurnace, "blast_furnace");
            CarriableBlocks.add(blastFurnace);
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(blastFurnace),
                    "III",
                    "IXI",
                    "###",
                    'I',
                    Items.iron_ingot,
                    'X',
                    Blocks.furnace,
                    '#',
                    Blocks.stone));
        }

        if (WorkstationsConfig.enableSmoker) {
            smoker = new BlockSmoker();
            GameRegistry.registerBlock(smoker, "smoker");
            CarriableBlocks.add(smoker);
            GameRegistry.addRecipe(
                new ShapedOreRecipe(new ItemStack(smoker), " # ", "#X#", " # ", '#', "logWood", 'X', Blocks.furnace));
        }

        if (blastFurnace != null || smoker != null) {
            GameRegistry.registerTileEntity(TileEntityMachineFurnace.class, "vtb_machine_furnace");
        }

        if (WorkstationsConfig.enableBarrel) {
            barrel = new BlockBarrel();
            GameRegistry.registerBlock(barrel, "barrel");
            CarriableBlocks.add(barrel);
            GameRegistry.registerTileEntity(TileEntityBarrel.class, "vtb_barrel");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(new ItemStack(barrel), "PSP", "P P", "PSP", 'P', "plankWood", 'S', "slabWood"));
        }

        if (WorkstationsConfig.enableStonecutter) {
            stonecutter = new BlockStonecutter();
            GameRegistry.registerBlock(stonecutter, ItemBlockVariants.class, "stonecutter");
            MergedBlocks.add("sawmill", stonecutter, BlockStonecutter.SAWMILL, 3);
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(stonecutter, 1, BlockStonecutter.SAWMILL),
                    " I ",
                    "###",
                    'I',
                    Items.iron_ingot,
                    '#',
                    "plankWood"));
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(stonecutter),
                    " I ",
                    "###",
                    'I',
                    Items.iron_ingot,
                    '#',
                    Blocks.stone));
        }

        if (WorkstationsConfig.enableCartographyTable) {
            cartographyTable = new BlockCartographyTable();
            GameRegistry.registerBlock(cartographyTable, "cartography_table");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(cartographyTable),
                    "@@",
                    "##",
                    "##",
                    '@',
                    Items.paper,
                    '#',
                    "plankWood"));
        }

        if (WorkstationsConfig.enableLoom) {
            loom = new BlockLoom();
            GameRegistry.registerBlock(loom, "loom");
            GameRegistry
                .addRecipe(new ShapedOreRecipe(new ItemStack(loom), "@@", "##", '@', Items.string, '#', "plankWood"));
        }

        if (WorkstationsConfig.enableSmithingTable) {
            smithingTable = new BlockSmithingTable();
            GameRegistry.registerBlock(smithingTable, "smithing_table");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(smithingTable),
                    "@@",
                    "##",
                    "##",
                    '@',
                    Items.iron_ingot,
                    '#',
                    "plankWood"));
        }

        if (WorkstationsConfig.enableFletchingTable) {
            fletchingTable = new BlockFletchingTable();
            GameRegistry.registerBlock(fletchingTable, "fletching_table");
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(fletchingTable),
                    "@@",
                    "##",
                    "##",
                    '@',
                    Items.flint,
                    '#',
                    "plankWood"));
        }

        // Like in 26.4 there is no recipe, bells come from villagers.
        if (WorkstationsConfig.enableBell) {
            bell = new BlockBell();
            GameRegistry.registerBlock(bell, "bell");
            GameRegistry.registerTileEntity(TileEntityBell.class, "vtb_bell");
        }

    }

    public static boolean isOwnBlock(Block block) {
        if (block == null) {
            return false;
        }
        return block == lectern || block == grindstone
            || block == composter
            || block == blastFurnace
            || block == smoker
            || block == barrel
            || block == stonecutter
            || block == cartographyTable
            || block == loom
            || block == smithingTable
            || block == fletchingTable;
    }

}
