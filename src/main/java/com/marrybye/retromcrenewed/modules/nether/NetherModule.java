package com.marrybye.retromcrenewed.modules.nether;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.nether.world.NetherBiomes;
import com.marrybye.retromcrenewed.modules.nether.world.NetherFeatures;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** The Nether as it became with 1.16. */
public class NetherModule extends Module {

    private static NetherModule instance;

    public NetherModule() {
        super("nether");
        instance = this;
    }

    public static NetherModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        NetherConfig.FILE.load(event.getModConfigurationDirectory());
        NetherBlocks.init();
        NetherBiomes.init();
        VanillaSounds.init();
        MinecraftForge.EVENT_BUS.register(new AnchorRespawn());
        MinecraftForge.EVENT_BUS.register(new NetherrackBonemeal());
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        NetherBiomes.checkIds();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        NetherRecipes.init();
        GameRegistry.registerWorldGenerator(new NetherFeatures(), 0);
    }

    /** The particle soul_fire_flame; like the others only on the client. */
    public void showSoulFlame(World world, double x, double y, double z) {}

    /** The particle dripping_obsidian_tear. */
    public void showTear(World world, double x, double y, double z) {}

    /** The particle reverse_portal, which rises. */
    public void showReversePortal(World world, double x, double y, double z, double speed) {}

    /** Who looks at the screen, or null. */
    public Entity getViewer() {
        return null;
    }

    /** Where the needle of a compass without a target points, from 0 to 1. */
    public double getSpin() {
        return 0;
    }
}
