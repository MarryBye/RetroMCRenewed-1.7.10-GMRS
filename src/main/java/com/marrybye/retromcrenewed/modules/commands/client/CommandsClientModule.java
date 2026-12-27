package com.marrybye.retromcrenewed.modules.commands.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraftforge.common.MinecraftForge;

import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.commands.CommandsConfig;
import com.marrybye.retromcrenewed.modules.commands.CommandsModule;
import com.marrybye.retromcrenewed.modules.commands.spectator.Spectators;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;

public class CommandsClientModule extends CommandsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(OptionGroup.GENERAL, new OptionScreen(CommandsConfig.FILE, UiIcons.TUNE));
        // The command tells the player about the new mode itself, as in 26.4.
        if (CommandsConfig.modernCommands) S2BPacketChangeGameState.field_149142_a[3] = null;
        FMLCommonHandler.instance()
            .bus()
            .register(new GameModeKeys());
    }

    @Override
    protected Spectators createSpectators() {
        ClientSpectators spectators = new ClientSpectators();
        MinecraftForge.EVENT_BUS.register(spectators);
        return spectators;
    }

    @Override
    public int getMaxMessage() {
        return ClientCommands.getMaxMessage();
    }

    @Override
    public void receiveTree(byte[] tree) {
        Minecraft.getMinecraft()
            .func_152344_a(() -> ClientCommands.receive(tree));
    }

    @Override
    public void receiveSuggestions(int id, Suggestions suggestions) {
        Minecraft.getMinecraft()
            .func_152344_a(() -> ClientCommands.receive(id, suggestions));
    }

    @Override
    public void receiveCamera(int entity) {
        Minecraft.getMinecraft()
            .func_152344_a(() -> ClientCamera.set(entity));
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        Minecraft.getMinecraft()
            .func_152344_a(() -> {
                ClientCommands.forget();
                ClientCamera.stop();
                SpectatorHud.close();
            });
    }
}
