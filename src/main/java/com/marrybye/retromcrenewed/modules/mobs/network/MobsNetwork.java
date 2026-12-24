package com.marrybye.retromcrenewed.modules.mobs.network;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

/** The messages of this module. */
public final class MobsNetwork {

    public static final ModuleChannel INSTANCE = ModuleChannel.create("mobs");

    private MobsNetwork() {}

    public static void register() {
        INSTANCE.toClient(PacketEntityLook.Handler.class, PacketEntityLook.class);
    }
}
