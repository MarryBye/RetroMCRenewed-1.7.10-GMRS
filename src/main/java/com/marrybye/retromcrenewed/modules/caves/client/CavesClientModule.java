package com.marrybye.retromcrenewed.modules.caves.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.caves.CavesConfig;
import com.marrybye.retromcrenewed.modules.caves.CavesModule;
import com.marrybye.retromcrenewed.modules.caves.block.CaveRenderTypes;
import com.marrybye.retromcrenewed.modules.caves.client.particle.ParticleGeyser;
import com.marrybye.retromcrenewed.modules.caves.client.particle.ParticleNoxiousCloud;
import com.marrybye.retromcrenewed.modules.caves.client.particle.ParticleSpore;
import com.marrybye.retromcrenewed.modules.caves.client.particle.ParticleSulfurBubble;
import com.marrybye.retromcrenewed.modules.caves.client.render.CaveModels;
import com.marrybye.retromcrenewed.modules.caves.client.render.RenderAxolotl;
import com.marrybye.retromcrenewed.modules.caves.client.render.RenderCaveModel;
import com.marrybye.retromcrenewed.modules.caves.client.render.RenderFallingStalactite;
import com.marrybye.retromcrenewed.modules.caves.entity.EntityAxolotl;
import com.marrybye.retromcrenewed.modules.caves.entity.EntityFallingStalactite;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CavesClientModule extends CavesModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new OptionScreen(CavesConfig.FILE, UiIcons.TERRAIN));
        CaveRenderTypes.caveModel = RenderingRegistry.getNextAvailableRenderId();
        CaveRenderTypes.caveModelFlatItem = RenderingRegistry.getNextAvailableRenderId();
        RenderingRegistry.registerBlockHandler(new RenderCaveModel(CaveRenderTypes.caveModel, true));
        RenderingRegistry.registerBlockHandler(new RenderCaveModel(CaveRenderTypes.caveModelFlatItem, false));
        RenderingRegistry.registerEntityRenderingHandler(EntityFallingStalactite.class, new RenderFallingStalactite());
        RenderingRegistry.registerEntityRenderingHandler(EntityAxolotl.class, new RenderAxolotl());
        MinecraftForge.EVENT_BUS.register(new CaveModels.Loader());
        SulfurWater sulfurWater = new SulfurWater();
        MinecraftForge.EVENT_BUS.register(sulfurWater);
        FMLCommonHandler.instance()
            .bus()
            .register(sulfurWater);
    }

    @Override
    public void spawnSpore(World world, double x, double y, double z, boolean falling) {
        if (!falling && !ParticleSpore.canAddFloating(world)) return;
        Minecraft.getMinecraft().effectRenderer.addEffect(new ParticleSpore(world, x, y, z, falling));
    }

    @Override
    public void spawnGeyser(World world, double x, double y, double z, int water) {
        addNearby(new ParticleGeyser(world, x, y, z, water), 64.0D);
    }

    @Override
    public void spawnNoxiousGasCloud(World world, int x, int y, int z) {
        addNearby(new ParticleNoxiousCloud(world, x, y, z), 32.0D);
    }

    @Override
    public void spawnSulfurBubble(World world, double x, double y, double z) {
        addNearby(new ParticleSulfurBubble(world, x, y, z), 32.0D);
    }

    /** Same limit as for the particles the game spawns itself: 26.4 shows them up to 32 blocks away. */
    private static void addNearby(EntityFX particle, double range) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.renderViewEntity == null) return;
        if (minecraft.renderViewEntity.getDistanceSqToEntity(particle) > range * range) return;
        minecraft.effectRenderer.addEffect(particle);
    }
}
