package com.marrybye.retromcrenewed.modules.caves.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.client.model.PlacedModels;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.caves.CavesConfig;
import com.marrybye.retromcrenewed.modules.caves.CavesModule;
import com.marrybye.retromcrenewed.modules.caves.client.particle.ParticleGeyser;
import com.marrybye.retromcrenewed.modules.caves.client.particle.ParticleNoxiousCloud;
import com.marrybye.retromcrenewed.modules.caves.client.particle.ParticleSpore;
import com.marrybye.retromcrenewed.modules.caves.client.particle.ParticleSulfurBubble;
import com.marrybye.retromcrenewed.modules.caves.client.render.RenderAxolotl;
import com.marrybye.retromcrenewed.modules.caves.client.render.RenderFallingStalactite;
import com.marrybye.retromcrenewed.modules.caves.entity.EntityAxolotl;
import com.marrybye.retromcrenewed.modules.caves.entity.EntityFallingStalactite;
import com.marrybye.retromcrenewed.modules.ocean.client.render.WaterTints;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CavesClientModule extends CavesModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.WORLD, new OptionScreen(CavesConfig.FILE, UiIcons.TERRAIN));
        addModels();
        RenderingRegistry.registerEntityRenderingHandler(EntityFallingStalactite.class, new RenderFallingStalactite());
        RenderingRegistry.registerEntityRenderingHandler(EntityAxolotl.class, new RenderAxolotl());
        SulfurWater sulfurWater = new SulfurWater();
        WaterTints.register(sulfurWater);
        MinecraftForge.EVENT_BUS.register(sulfurWater);
        FMLCommonHandler.instance()
            .bus()
            .register(sulfurWater);
    }

    private static void addModels() {
        PlacedModels.add(
            "azalea",
            "flowering_azalea",
            "big_dripleaf",
            "big_dripleaf_partial_tilt",
            "big_dripleaf_full_tilt",
            "big_dripleaf_stem",
            "small_dripleaf_bottom",
            "small_dripleaf_top",
            "spore_blossom",
            "hanging_roots",
            "ice_crystal",
            "ember_crystal",
            "sulfur_crystal",
            "cave_vines",
            "cave_vines_lit",
            "cave_vines_plant",
            "cave_vines_plant_lit");
        for (String thickness : new String[] { "tip", "tip_merge", "frustum", "middle", "base" }) {
            PlacedModels.add(
                "pointed_dripstone_up_" + thickness,
                "pointed_dripstone_down_" + thickness,
                "pointed_red_dripstone_up_" + thickness,
                "pointed_red_dripstone_down_" + thickness,
                "icicle_" + thickness,
                "icicle_base_" + thickness,
                "sulfur_spike_up_" + thickness,
                "sulfur_spike_down_" + thickness);
        }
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
