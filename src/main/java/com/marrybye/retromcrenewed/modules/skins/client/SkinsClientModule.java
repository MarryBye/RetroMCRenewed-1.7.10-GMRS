package com.marrybye.retromcrenewed.modules.skins.client;

import java.net.Proxy;

import net.minecraft.client.Minecraft;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.modules.skins.SkinsModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class SkinsClientModule extends SkinsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new SkinsConfigProvider());
    }

    @Override
    public Proxy networkProxy() {
        return Minecraft.getMinecraft()
            .getProxy();
    }
}
