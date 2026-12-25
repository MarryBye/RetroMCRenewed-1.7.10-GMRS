package com.marrybye.retromcrenewed.modules.commands;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.chat.ClickActions;
import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.commands.network.CommandsNetwork;
import com.marrybye.retromcrenewed.modules.commands.spectator.Cameras;
import com.marrybye.retromcrenewed.modules.commands.spectator.Spectators;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Commands as in 26.4: their arguments, suggestions, errors and clickable answers. */
public class CommandsModule extends Module {

    public static final Logger LOG = LogManager.getLogger("RetroMC Commands");

    private static CommandsModule instance;

    public CommandsModule() {
        super("commands");
        instance = this;
    }

    public static CommandsModule getInstance() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        CommandsConfig.FILE.load(event.getModConfigurationDirectory());
        CommandSyntaxException.BUILT_IN_EXCEPTIONS = new ParserErrors();
        ClickActions.init();
        GameModes.init();
        CommandsNetwork.init();
        FMLCommonHandler.instance()
            .bus()
            .register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(createSpectators());
    }

    protected Spectators createSpectators() {
        return new Spectators();
    }

    @Override
    public void serverStarted(FMLServerStartedEvent event) {
        if (CommandsConfig.modernCommands) Commands.start(MinecraftServer.getServer());
    }

    @Override
    public void serverStopped(FMLServerStoppedEvent event) {
        CommandsNetwork.runTasks(true);
        Commands.stop();
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        CommandsNetwork.runTasks(false);
        Cameras.tick();
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (CommandsConfig.modernCommands && event.player instanceof EntityPlayerMP player) Commands.sendTree(player);
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Commands.forget(event.player);
        if (event.player instanceof EntityPlayerMP player) Cameras.forget(player);
    }

    /** How long a message may be that this side sends. */
    public int getMaxMessage() {
        return 256;
    }

    /** The commands that the server offers this client. Does nothing on a server. */
    public void receiveTree(byte[] tree) {}

    /** The entity through whose eyes the own player looks. Does nothing on a server. */
    public void receiveCamera(int entity) {}

    /** The answer to a request for suggestions. Does nothing on a server. */
    public void receiveSuggestions(int id, Suggestions suggestions) {}
}
