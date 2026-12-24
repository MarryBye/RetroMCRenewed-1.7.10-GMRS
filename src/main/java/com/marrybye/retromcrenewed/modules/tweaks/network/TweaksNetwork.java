package com.marrybye.retromcrenewed.modules.tweaks.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

import cpw.mods.fml.relauncher.Side;

/** Registers the TweaksModule network channel and sends the server configuration to clients. */
public final class TweaksNetwork {

    public static final ModuleChannel INSTANCE = ModuleChannel.create("tweaks");

    private TweaksNetwork() {}

    public static void init() {
        INSTANCE.registerMessage(PacketSyncConfig.Handler.class, PacketSyncConfig.class, 0, Side.CLIENT);
    }

    public static void sendConfig(EntityPlayerMP player, int mask) {
        INSTANCE.sendTo(new PacketSyncConfig(mask), player);
    }
}
