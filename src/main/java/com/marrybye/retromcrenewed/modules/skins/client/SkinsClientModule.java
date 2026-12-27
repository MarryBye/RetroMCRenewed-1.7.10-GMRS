package com.marrybye.retromcrenewed.modules.skins.client;

import java.net.Proxy;

import net.minecraft.client.Minecraft;

import com.marrybye.retromcrenewed.common.client.animation.BipedAnimations;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.modules.skins.SkinsModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class SkinsClientModule extends SkinsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        BipedAnimations.register(BipedAnimations.Order.MODEL, new ModernPoseAnimation());
        MbUiRegistry.register(OptionGroup.INTERFACE, new SkinsConfigProvider());
    }

    @Override
    public Proxy networkProxy() {
        return Minecraft.getMinecraft()
            .getProxy();
    }
}
