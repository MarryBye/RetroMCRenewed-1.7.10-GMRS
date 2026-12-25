package com.marrybye.retromcrenewed.modules.storage.client;

import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;

import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.modules.storage.BlockShelf;
import com.marrybye.retromcrenewed.modules.storage.StorageBlocks;
import com.marrybye.retromcrenewed.modules.storage.StorageModule;
import com.marrybye.retromcrenewed.modules.storage.TileEntityDecoratedPot;
import com.marrybye.retromcrenewed.modules.storage.TileEntityShelf;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class StorageClientModule extends StorageModule {

    private static final String[] SHELF_PARTS = { "", "_unpowered", "_unconnected", "_left", "_center", "_right",
        "_inventory" };

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        PlacedModels.add("chiseled_bookshelf", "chiseled_bookshelf_inventory");
        for (String slot : new String[] { "top_left", "top_mid", "top_right", "bottom_left", "bottom_mid",
            "bottom_right" })
            PlacedModels.add("chiseled_bookshelf_empty_slot_" + slot, "chiseled_bookshelf_occupied_slot_" + slot);
        for (String wood : BlockShelf.WOODS) for (String part : SHELF_PARTS) PlacedModels.add(wood + "_shelf" + part);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityShelf.class, new ShelfRenderer());
        DecoratedPotRenderer pots = new DecoratedPotRenderer();
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDecoratedPot.class, pots);
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(StorageBlocks.decoratedPot), pots);
    }
}
