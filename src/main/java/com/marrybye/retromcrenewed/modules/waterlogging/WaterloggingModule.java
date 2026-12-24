package com.marrybye.retromcrenewed.modules.waterlogging;

import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.waterlogging.network.WaterloggingNetwork;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;

/** Blocks that hold water. */
public class WaterloggingModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("waterlogging", () -> WaterloggingConfig.debugLogging);

    private static WaterloggingModule instance;

    public WaterloggingModule() {
        super("waterlogging");
        instance = this;
    }

    public static WaterloggingModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        WaterloggingConfig.FILE.load(event.getModConfigurationDirectory());
        WaterloggingNetwork.register();
        FluidlogEventHandler handler = new FluidlogEventHandler();
        MinecraftForge.EVENT_BUS.register(handler);
        FMLCommonHandler.instance()
            .bus()
            .register(handler);
    }

    @Override
    public void serverStopping(FMLServerStoppingEvent event) {
        FluidlogManager.clearServerState();
    }

    /** Client only, null on a dedicated server. Safe to call from the threads that build chunks. */
    public World getClientWorld() {
        return null;
    }
}
