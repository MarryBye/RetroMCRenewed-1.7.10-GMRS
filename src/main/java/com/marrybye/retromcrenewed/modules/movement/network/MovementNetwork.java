package com.marrybye.retromcrenewed.modules.movement.network;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

/** The messages of this module. */
public final class MovementNetwork {

    public static final ModuleChannel INSTANCE = ModuleChannel.create("movement");

    private MovementNetwork() {}

    public static void register() {
        INSTANCE.toServer(PacketSendKey.Handler.class, PacketSendKey.class);
        INSTANCE.toClient(PacketSpinAttack.Handler.class, PacketSpinAttack.class);
    }
}
