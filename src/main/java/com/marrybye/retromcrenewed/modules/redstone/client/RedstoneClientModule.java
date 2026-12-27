package com.marrybye.retromcrenewed.modules.redstone.client;

import net.minecraft.entity.player.InventoryPlayer;

import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.redstone.RedstoneConfig;
import com.marrybye.retromcrenewed.modules.redstone.RedstoneModule;
import com.marrybye.retromcrenewed.modules.redstone.crafter.TileEntityCrafter;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class RedstoneClientModule extends RedstoneModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.BLOCKS, new OptionScreen(RedstoneConfig.FILE, UiIcons.BUILD));
        PlacedModels.add("observer", "observer_on");
        PlacedModels.add("crafter", "crafter_crafting", "crafter_triggered", "crafter_crafting_triggered");
    }

    @Override
    public Object createCrafterScreen(InventoryPlayer player, TileEntityCrafter crafter) {
        return new GuiCrafter(player, crafter);
    }
}
