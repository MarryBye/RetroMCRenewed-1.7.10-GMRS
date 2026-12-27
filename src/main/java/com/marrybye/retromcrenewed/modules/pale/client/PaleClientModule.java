package com.marrybye.retromcrenewed.modules.pale.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSpriteBatch;
import com.marrybye.retromcrenewed.common.client.particle.ParticleSprites;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.nature.client.NatureClientModule;
import com.marrybye.retromcrenewed.modules.pale.PaleBlocks;
import com.marrybye.retromcrenewed.modules.pale.PaleConfig;
import com.marrybye.retromcrenewed.modules.pale.PaleModule;
import com.marrybye.retromcrenewed.modules.pale.entity.EntityCreaking;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class PaleClientModule extends PaleModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.WORLD, new OptionScreen(PaleConfig.FILE, UiIcons.ECO));
        PlacedModels.add(
            "pale_oak_sapling",
            "pale_moss_carpet",
            "pale_moss_carpet_side_small",
            "pale_moss_carpet_side_tall",
            "pale_hanging_moss",
            "pale_hanging_moss_tip",
            "closed_eyeblossom",
            "open_eyeblossom",
            "resin_clump");
        RenderingRegistry.registerEntityRenderingHandler(EntityCreaking.class, new RenderCreaking());
        NatureClientModule.addLeaf(PaleBlocks.leaves, ParticleSprites.PALE_OAK_LEAF);
        MinecraftForge.EVENT_BUS.register(new PaleFog());
    }

    @Override
    public void showTrail(double x, double y, double z, double toX, double toY, double toZ, int color, int ticks) {
        World world = Minecraft.getMinecraft().theWorld;
        if (world != null) ParticleSpriteBatch.add(new TrailParticle(world, x, y, z, toX, toY, toZ, color, ticks));
    }
}
