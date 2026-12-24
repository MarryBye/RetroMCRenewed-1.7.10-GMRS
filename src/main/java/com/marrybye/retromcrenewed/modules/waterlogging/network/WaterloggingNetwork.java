package com.marrybye.retromcrenewed.modules.waterlogging.network;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

/** The messages of this module. */
public final class WaterloggingNetwork {

    public static final ModuleChannel INSTANCE = ModuleChannel.create("waterlogging");

    private WaterloggingNetwork() {}

    public static void register() {
        INSTANCE.toClient(PacketFluidlog.Handler.class, PacketFluidlog.class);
    }
}
