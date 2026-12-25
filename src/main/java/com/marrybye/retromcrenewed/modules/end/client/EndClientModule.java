package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.tileentity.TileEntityEndPortal;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSpriteBatch;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.end.EndConfig;
import com.marrybye.retromcrenewed.modules.end.EndModule;
import com.marrybye.retromcrenewed.modules.end.dragon.EntityDragonFireball;
import com.marrybye.retromcrenewed.modules.end.dragon.EntityModernDragon;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityEndGateway;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class EndClientModule extends EndModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new OptionScreen(EndConfig.FILE, UiIcons.TERRAIN));
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityEndGateway.class, new EndGatewayRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityEndPortal.class, new EndPortalRenderer());
        RenderingRegistry.registerEntityRenderingHandler(EntityModernDragon.class, new RenderModernDragon());
        RenderingRegistry.registerEntityRenderingHandler(EntityDragonFireball.class, new RenderDragonFireball());
        PlacedModels.add(
            "chorus_plant",
            "chorus_plant_side",
            "chorus_plant_noside",
            "chorus_plant_noside1",
            "chorus_plant_noside2",
            "chorus_plant_noside3",
            "chorus_flower",
            "chorus_flower_dead",
            "end_rod");
    }

    @Override
    public void showEndRod(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
        if (!ParticleSpriteBatch.isHidden(world))
            ParticleSpriteBatch.add(new EndRodParticle(world, x, y, z, motionX, motionY, motionZ));
    }
}
