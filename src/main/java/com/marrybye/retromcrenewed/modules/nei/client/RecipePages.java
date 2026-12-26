package com.marrybye.retromcrenewed.modules.nei.client;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.nei.client.original.api.API;
import com.marrybye.retromcrenewed.modules.nei.client.original.recipe.DefaultOverlayHandler;
import com.marrybye.retromcrenewed.modules.redstone.RedstoneBlocks;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationBlocks;

import cpw.mods.fml.common.event.FMLInterModComms;

/** Gives Not Enough Items a tab for each station. Only loaded if that mod is installed. */
final class RecipePages {

    private static final String NEI = "NotEnoughItems";

    private RecipePages() {}

    public static class Stonecutter extends StationHandler {

        @Override
        Station station() {
            return Stations.STONECUTTER;
        }
    }

    public static class Sawmill extends StationHandler {

        @Override
        Station station() {
            return Stations.SAWMILL;
        }
    }

    public static class Smithing extends StationHandler {

        @Override
        Station station() {
            return Stations.SMITHING;
        }
    }

    public static class Fletching extends StationHandler {

        @Override
        Station station() {
            return Stations.FLETCHING;
        }
    }

    public static class Loom extends StationHandler {

        @Override
        Station station() {
            return Stations.LOOM;
        }
    }

    public static class Cartography extends StationHandler {

        @Override
        Station station() {
            return Stations.CARTOGRAPHY;
        }
    }

    public static class Smoker extends StationHandler {

        @Override
        Station station() {
            return Stations.SMOKER;
        }
    }

    public static class BlastFurnace extends StationHandler {

        @Override
        Station station() {
            return Stations.BLAST_FURNACE;
        }
    }

    public static class Campfire extends StationHandler {

        @Override
        Station station() {
            return Stations.CAMPFIRE;
        }
    }

    public static class Composter extends StationHandler {

        @Override
        Station station() {
            return Stations.COMPOSTER;
        }
    }

    public static class Brewing extends StationHandler {

        @Override
        Station station() {
            return Stations.BREWING;
        }
    }

    public static class Crafting extends StationHandler {

        @Override
        Station station() {
            return SpecialCrafting.STATION;
        }
    }

    /** The version of GT New Horizons gets icons for the tabs, heights and the blocks beside a page by message. */
    static void sendIcons() {
        describe(new Stonecutter(), Stations.getStonecutter());
        describe(new Sawmill(), Stations.getSawmill());
        describe(new Smithing(), new ItemStack(WorkstationBlocks.smithingTable));
        describe(new Fletching(), new ItemStack(WorkstationBlocks.fletchingTable));
        describe(new Loom(), new ItemStack(WorkstationBlocks.loom));
        describe(new Cartography(), new ItemStack(WorkstationBlocks.cartographyTable));
        describe(new Smoker(), new ItemStack(WorkstationBlocks.smoker));
        describe(new BlastFurnace(), new ItemStack(WorkstationBlocks.blastFurnace));
        describe(new Campfire(), ModernBlocks.getStack("campfire", 1), ModernBlocks.getStack("soul_campfire", 1));
        describe(new Composter(), new ItemStack(WorkstationBlocks.composter));
        describe(new Brewing(), new ItemStack(Items.brewing_stand));
        describe(new Crafting(), new ItemStack(Blocks.crafting_table), getStack(RedstoneBlocks.crafter));
    }

    private static ItemStack getStack(Block block) {
        return block == null ? null : new ItemStack(block);
    }

    private static void describe(StationHandler handler, ItemStack... blocks) {
        Station station = handler.station();
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString(
            "handler",
            handler.getClass()
                .getName());
        tag.setString("modName", RetroMCRenewed.NAME);
        tag.setString("modId", RetroMCRenewed.MODID);
        tag.setBoolean("modRequired", true);
        tag.setString("itemName", getName(blocks[0]));
        tag.setInteger("handlerHeight", station.getHeight());
        tag.setBoolean("multipleWidgetsAllowed", true);
        FMLInterModComms.sendMessage(NEI, "registerHandlerInfo", tag);
        for (ItemStack block : blocks) {
            // The blocks of 1.7.10 are there already.
            if (block == null || block.getItem() == Items.brewing_stand
                || block.getItem() == Item.getItemFromBlock(Blocks.crafting_table)) continue;
            NBTTagCompound catalyst = new NBTTagCompound();
            catalyst.setString("handlerID", station.id);
            catalyst.setString("itemName", getName(block));
            FMLInterModComms.sendMessage(NEI, "registerCatalystInfo", catalyst);
        }
    }

    private static String getName(ItemStack stack) {
        return Item.itemRegistry.getNameForObject(stack.getItem()) + ":" + stack.getItemDamage();
    }

    static void register() {
        for (StationHandler handler : new StationHandler[] { new Stonecutter(), new Sawmill(), new Smithing(),
            new Fletching(), new Loom(), new Cartography(), new Smoker(), new BlastFurnace(), new Campfire(),
            new Composter(), new Brewing(), new Crafting() }) {
            API.registerRecipeHandler(handler);
            API.registerUsageHandler(handler);
            Station station = handler.station();
            if (station.screen == null) continue;
            API.registerGuiOverlay(station.screen, station.id, station.screenX, station.screenY);
            API.registerGuiOverlayHandler(
                station.screen,
                new DefaultOverlayHandler(station.screenX, station.screenY),
                station.id);
        }
    }
}
