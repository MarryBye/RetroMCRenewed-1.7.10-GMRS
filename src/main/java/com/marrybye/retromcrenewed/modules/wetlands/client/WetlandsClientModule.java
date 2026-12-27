package com.marrybye.retromcrenewed.modules.wetlands.client;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.client.Minecraft;

import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandsConfig;
import com.marrybye.retromcrenewed.modules.wetlands.WetlandsModule;
import com.marrybye.retromcrenewed.modules.wetlands.client.render.RenderFrog;
import com.marrybye.retromcrenewed.modules.wetlands.client.render.RenderTadpole;
import com.marrybye.retromcrenewed.modules.wetlands.entity.EntityFrog;
import com.marrybye.retromcrenewed.modules.wetlands.entity.EntityTadpole;
import com.marrybye.retromcrenewed.modules.wetlands.world.WetlandBiomes;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class WetlandsClientModule extends WetlandsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(
            OptionGroup.WORLD,
            new OptionScreen(WetlandsConfig.FILE, UiIcons.ECO).onSave(WetlandBiomes::updateForgeList));
        PlacedModels.add("frogspawn");
        RenderingRegistry.registerEntityRenderingHandler(EntityFrog.class, new RenderFrog());
        RenderingRegistry.registerEntityRenderingHandler(EntityTadpole.class, new RenderTadpole());
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
        updateLeafGraphics();
    }

    /** The game passes the graphics setting on to its own leaves only. */
    public static void updateLeafGraphics() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null || minecraft.gameSettings == null) return;
        for (Object block : Block.blockRegistry) {
            if (block instanceof BlockLeaves leaves) leaves.setGraphicsLevel(minecraft.gameSettings.fancyGraphics);
        }
    }
}
