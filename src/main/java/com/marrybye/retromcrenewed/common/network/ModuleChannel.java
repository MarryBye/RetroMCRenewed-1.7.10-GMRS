package com.marrybye.retromcrenewed.common.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/** Messages of one module. Both sides have to register them in the same order. */
public final class ModuleChannel extends SimpleNetworkWrapper {

    private int nextId;

    private ModuleChannel(String name) {
        super(name);
    }

    public static String name(String module) {
        String name = "retromc|" + module;
        // The game refuses longer channel names.
        if (name.length() > 20) throw new IllegalArgumentException(name);
        return name;
    }

    public static ModuleChannel create(String module) {
        return new ModuleChannel(name(module));
    }

    public <T extends IMessage> ModuleChannel toClient(Class<? extends IMessageHandler<T, IMessage>> handler,
        Class<T> message) {
        registerMessage(handler, message, this.nextId++, Side.CLIENT);
        return this;
    }

    public <T extends IMessage> ModuleChannel toServer(Class<? extends IMessageHandler<T, IMessage>> handler,
        Class<T> message) {
        registerMessage(handler, message, this.nextId++, Side.SERVER);
        return this;
    }

    /** To a player and to everybody who sees them. */
    public void sendToWatchers(IMessage message, EntityPlayerMP player) {
        ((WorldServer) player.worldObj).getEntityTracker()
            .func_151248_b(player, getPacketFrom(message));
    }
}
