package com.marrybye.retromcrenewed.modules.trees.client;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.trees.BlockChoppedLog;
import com.marrybye.retromcrenewed.modules.trees.EntityFallingTree;
import com.marrybye.retromcrenewed.modules.trees.TreesConfig;
import com.marrybye.retromcrenewed.modules.trees.TreesModule;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class TreesClientModule extends TreesModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        BlockChoppedLog.renderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new RenderChoppedLog());
        RenderingRegistry.registerEntityRenderingHandler(EntityFallingTree.class, new RenderFallingTree());
        MbUiRegistry.register(OptionGroup.WORLD, new OptionScreen(TreesConfig.FILE, UiIcons.SAPLING));
    }
}
