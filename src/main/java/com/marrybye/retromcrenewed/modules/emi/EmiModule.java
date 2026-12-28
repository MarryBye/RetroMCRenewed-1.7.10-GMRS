package com.marrybye.retromcrenewed.modules.emi;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.emi.network.EmiNetwork;
import com.marrybye.retromcrenewed.modules.emi.network.PingMessage;
import com.marrybye.retromcrenewed.modules.emi.network.ViewMessage;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;

/**
 * EMI, the viewer for items and recipes: a port of retroEMI-Forge, see NOTICE.md. It knows no content but that of the
 * game; what other modules add is explained to it by {@code modules.emisupport}, and other mods use {@code api.emi}.
 */
public class EmiModule extends Module {

    private static EmiModule instance;

    public EmiModule() {
        super("emi");
        instance = this;
    }

    public static EmiModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        EmiNetwork.init();
        FMLCommonHandler.instance()
            .bus()
            .register(new Players());
    }

    @Override
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandEmi());
    }

    /** The server of this client can fill recipes. */
    public void onServerFound() {}

    /** Opens something for the player at this computer. */
    public void view(ViewMessage.View view, ResourceLocation recipe) {}

    public static final class Players {

        @SubscribeEvent
        public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.player instanceof EntityPlayerMP player) EmiNetwork.CHANNEL.sendTo(new PingMessage(), player);
        }
    }
}
