package com.marrybye.retromcrenewed.modules.survey;

import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;

/** The server finds out where the ores of all mods are, and tells the players. */
public class SurveyModule extends Module {

    private final ChunkSurveyor surveyor = new ChunkSurveyor();

    public SurveyModule() {
        super("survey");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        SurveyConfig.FILE.load(event.getModConfigurationDirectory());
        SurveyNetwork.init();
        MinecraftForge.EVENT_BUS.register(this.surveyor);
        FMLCommonHandler.instance()
            .bus()
            .register(this.surveyor);
    }

    @Override
    public void serverStarted(FMLServerStartedEvent event) {
        this.surveyor.start(net.minecraft.server.MinecraftServer.getServer());
    }

    @Override
    public void serverStopping(FMLServerStoppingEvent event) {
        this.surveyor.stop();
    }

    @Override
    public void serverStopped(FMLServerStoppedEvent event) {
        this.surveyor.stop();
    }
}
