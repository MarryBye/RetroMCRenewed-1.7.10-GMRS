package com.marrybye.retromcrenewed.modules.ocean.network;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

/** The messages of this module. */
public final class OceanNetwork {

    public static final ModuleChannel INSTANCE = ModuleChannel.create("ocean");

    private OceanNetwork() {}

    public static void register() {
        INSTANCE.toClient(PacketElderGuardianEffect.Handler.class, PacketElderGuardianEffect.class);
        INSTANCE.toClient(PacketSwimSync.Handler.class, PacketSwimSync.class);
    }
}
