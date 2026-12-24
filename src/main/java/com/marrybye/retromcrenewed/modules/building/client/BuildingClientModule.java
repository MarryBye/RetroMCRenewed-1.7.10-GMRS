package com.marrybye.retromcrenewed.modules.building.client;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;

import com.marrybye.retromcrenewed.common.client.model.ModelBlockRenderer;
import com.marrybye.retromcrenewed.common.client.render.BedItemRenderer;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.building.BuildingConfig;
import com.marrybye.retromcrenewed.modules.building.BuildingModule;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.TileEntityCampfire;
import com.marrybye.retromcrenewed.modules.building.block.TileEntityModernSign;
import com.marrybye.retromcrenewed.modules.building.item.ItemModernBed;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class BuildingClientModule extends BuildingModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new OptionScreen(BuildingConfig.FILE, UiIcons.BUILD));
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ModernBlocks.modelRenderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new ModelBlockRenderer(ModernBlocks.modelRenderId));
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCampfire.class, new TileEntityCampfireRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityModernSign.class, new TileEntityModernSignRenderer());
        BedItemRenderer bedRenderer = new BedItemRenderer() {

            @Override
            protected String getModel(ItemStack item, boolean head) {
                return ((ItemModernBed) item.getItem()).getBed()
                    .getName() + (head ? "_head" : "_foot");
            }
        };
        for (Item bed : ModernBlocks.getBeds()) {
            MinecraftForgeClient.registerItemRenderer(bed, bedRenderer);
        }
    }
}
