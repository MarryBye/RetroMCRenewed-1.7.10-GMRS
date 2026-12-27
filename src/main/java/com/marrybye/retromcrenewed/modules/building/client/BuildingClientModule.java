package com.marrybye.retromcrenewed.modules.building.client;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.MinecraftForgeClient;

import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.client.model.ModelBlockRenderer;
import com.marrybye.retromcrenewed.common.client.render.BedItemRenderer;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.building.BuildingConfig;
import com.marrybye.retromcrenewed.modules.building.BuildingModule;
import com.marrybye.retromcrenewed.modules.building.block.BlockModernBed;
import com.marrybye.retromcrenewed.modules.building.block.TileEntityCampfire;
import com.marrybye.retromcrenewed.modules.building.entity.EntityCushion;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class BuildingClientModule extends BuildingModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.BLOCKS, new OptionScreen(BuildingConfig.FILE, UiIcons.BUILD));
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ModernBlocks.modelRenderId = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new ModelBlockRenderer(ModernBlocks.modelRenderId));
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCampfire.class, new TileEntityCampfireRenderer());
        BedItemRenderer bedRenderer = new BedItemRenderer() {

            @Override
            protected String getModel(ItemStack item, boolean head) {
                return BlockModernBed.getName(item.getItemDamage()) + (head ? "_head" : "_foot");
            }
        };
        Item bed = ModernBlocks.getItem("white_bed");
        if (bed != null) MinecraftForgeClient.registerItemRenderer(bed, bedRenderer);
        Item straw = ModernBlocks.getItem("straw_bed");
        if (straw != null) MinecraftForgeClient.registerItemRenderer(straw, new BedItemRenderer() {

            @Override
            protected String getModel(ItemStack item, boolean head) {
                return head ? "straw_bed_head" : "straw_bed_foot";
            }

            @Override
            protected int getRotation() {
                return 2;
            }
        });
        RenderingRegistry.registerEntityRenderingHandler(EntityCushion.class, new RenderCushion());
    }
}
