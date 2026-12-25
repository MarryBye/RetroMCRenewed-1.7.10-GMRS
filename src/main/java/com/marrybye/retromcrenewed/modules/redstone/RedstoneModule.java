package com.marrybye.retromcrenewed.modules.redstone;

import net.minecraft.entity.player.InventoryPlayer;

import com.marrybye.retromcrenewed.common.registry.ModGuis;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.redstone.crafter.BlockCrafter;
import com.marrybye.retromcrenewed.modules.redstone.crafter.CrafterGuis;
import com.marrybye.retromcrenewed.modules.redstone.crafter.TileEntityCrafter;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Observers, targets, slime blocks and what pistons do with them. */
public class RedstoneModule extends Module {

    public RedstoneModule() {
        super("redstone");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        RedstoneConfig.FILE.load(event.getModConfigurationDirectory());
        RedstoneBlocks.init();
        ModGuis.register(BlockCrafter.GUI, BlockCrafter.GUI, new CrafterGuis(this));
    }

    /** Overridden by the client. */
    public Object createCrafterScreen(InventoryPlayer player, TileEntityCrafter crafter) {
        return null;
    }

    @Override
    public void init(FMLInitializationEvent event) {
        RedstoneBlocks.addRecipes();
    }
}
