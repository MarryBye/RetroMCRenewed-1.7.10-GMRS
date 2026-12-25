package com.marrybye.retromcrenewed.modules.armorstand.client;

import com.marrybye.retromcrenewed.modules.armorstand.ArmorStandModule;
import com.marrybye.retromcrenewed.modules.armorstand.EntityArmorStand;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class ArmorStandClientModule extends ArmorStandModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        RenderingRegistry.registerEntityRenderingHandler(EntityArmorStand.class, new RenderArmorStand());
    }
}
