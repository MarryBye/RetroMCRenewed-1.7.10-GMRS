package com.marrybye.retromcrenewed.modules.mobs.client;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.mobs.MobsConfig;
import com.marrybye.retromcrenewed.modules.mobs.MobsModule;
import com.marrybye.retromcrenewed.modules.mobs.client.render.AnimalLooks;
import com.marrybye.retromcrenewed.modules.mobs.client.render.BiomeMobRenderers;
import com.marrybye.retromcrenewed.modules.mobs.client.render.EntityTextures;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;

public class MobsClientModule extends MobsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.MOBS, new OptionScreen(MobsConfig.FILE, UiIcons.PORKCHOP));
        BiomeMobRenderers.register();
        AnimalLooks.register();
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    @Override
    public void onEntityLook(int entityId, int look) {
        EntityTextures.receive(entityId, look);
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        EntityTextures.clear();
    }
}
