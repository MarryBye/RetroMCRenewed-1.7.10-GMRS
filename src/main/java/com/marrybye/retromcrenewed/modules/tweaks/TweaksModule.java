package com.marrybye.retromcrenewed.modules.tweaks;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.util.ModuleLogger;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.tweaks.debug.CommandTweaksDebug;
import com.marrybye.retromcrenewed.modules.tweaks.debug.DebugEventHandler;
import com.marrybye.retromcrenewed.modules.tweaks.debug.DebugSpeed;
import com.marrybye.retromcrenewed.modules.tweaks.network.TweaksNetwork;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;

/** Small changes of placement, plants, chests and commands. */
public class TweaksModule extends Module {

    public static final ModuleLogger LOG = new ModuleLogger("tweaks", () -> TweaksConfig.debugLogging);

    public TweaksModule() {
        super("tweaks");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        TweaksConfig.synchronizeConfiguration(configFile(event, "easytweaks"));
        TweaksNetwork.init();
        FMLCommonHandler.instance()
            .bus()
            .register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(new DebugEventHandler());
        if (Loader.isModLoaded("Thaumcraft")) MinecraftForge.EVENT_BUS.register(new ThaumcraftMobs());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        if (Loader.isModLoaded("Thaumcraft")) ThaumcraftAspects.registerBase();
    }

    @Override
    public void loadComplete(FMLLoadCompleteEvent event) {
        if (Loader.isModLoaded("Thaumcraft")) ThaumcraftAspects.registerAll();
    }

    @Override
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandSleepPercentage());
        DebugSpeed.reset();
        event.registerServerCommand(new CommandTweaksDebug());
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.player instanceof EntityPlayerMP player) || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || !server.isDedicatedServer()) return;
        TweaksNetwork.sendConfig(player, TweaksConfig.getSyncMask());
    }
}
