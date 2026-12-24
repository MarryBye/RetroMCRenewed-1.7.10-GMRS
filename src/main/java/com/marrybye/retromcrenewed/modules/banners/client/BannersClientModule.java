package com.marrybye.retromcrenewed.modules.banners.client;

import net.minecraftforge.client.MinecraftForgeClient;

import com.marrybye.retromcrenewed.modules.banners.Banners;
import com.marrybye.retromcrenewed.modules.banners.BannersModule;
import com.marrybye.retromcrenewed.modules.banners.TileEntityBanner;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class BannersClientModule extends BannersModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityBanner.class, new TileEntityBannerRenderer());
        MinecraftForgeClient.registerItemRenderer(Banners.getItem(), new ItemRenderBanner());
    }
}
