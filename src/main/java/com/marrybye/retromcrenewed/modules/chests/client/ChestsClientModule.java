package com.marrybye.retromcrenewed.modules.chests.client;

import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.gui.GuiWideChest;
import com.marrybye.retromcrenewed.modules.chests.ChestsModule;
import com.marrybye.retromcrenewed.modules.chests.block.TileEntityMetalChest;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ChestsClientModule extends ChestsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MetalChestRenderer renderer = new MetalChestRenderer();
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityMetalChest.class, renderer);
        MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(chest), renderer);
        MinecraftForge.EVENT_BUS.register(new GuiWideChest.Opener());
        MinecraftForge.EVENT_BUS.register(new ChestTooltip());
    }
}
