package com.marrybye.retromcrenewed.modules.skins;

import java.io.File;
import java.net.Proxy;

import net.minecraft.server.MinecraftServer;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;

/** Skins and capes of licensed and offline players with the layers of 1.8. */
public class SkinsModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("skins", () -> SkinsConfig.debugLogging);

    private static SkinsModule instance;

    public SkinsModule() {
        super("skins");
        instance = this;
    }

    public static SkinsModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        SkinsConfig.synchronizeConfiguration(configFile(event, "skinrestorerretro"));
        File gameDir = event.getModConfigurationDirectory()
            .getParentFile();
        SkinLookup.init(new File(gameDir, "cache/retromcrenewed/profiles.json"));
        FMLCommonHandler.instance()
            .bus()
            .register(new ServerSkins());
    }

    @Override
    public void serverStopped(FMLServerStoppedEvent event) {
        ServerSkins.clear();
    }

    /** The proxy the game was started with. */
    public Proxy networkProxy() {
        MinecraftServer server = MinecraftServer.getServer();
        return server == null ? Proxy.NO_PROXY : server.getServerProxy();
    }
}
