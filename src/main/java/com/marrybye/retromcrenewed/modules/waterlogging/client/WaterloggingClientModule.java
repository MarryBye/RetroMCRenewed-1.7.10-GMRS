package com.marrybye.retromcrenewed.modules.waterlogging.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.waterlogging.FluidlogManager;
import com.marrybye.retromcrenewed.modules.waterlogging.WaterloggingConfig;
import com.marrybye.retromcrenewed.modules.waterlogging.WaterloggingModule;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class WaterloggingClientModule extends WaterloggingModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(
            OptionGroup.BLOCKS,
            new OptionScreen(WaterloggingConfig.FILE, UiIcons.BUCKET_WATER).onSave(FluidlogManager::resetExtras));
    }

    @Override
    public World getClientWorld() {
        return Minecraft.getMinecraft().theWorld;
    }
}
