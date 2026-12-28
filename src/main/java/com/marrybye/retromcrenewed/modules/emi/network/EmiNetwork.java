package com.marrybye.retromcrenewed.modules.emi.network;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

public final class EmiNetwork {

    public static final ModuleChannel CHANNEL = ModuleChannel.create("emi");

    private EmiNetwork() {}

    public static void init() {
        CHANNEL.toServer(FillRecipeMessage.Handler.class, FillRecipeMessage.class)
            .toServer(CreateItemMessage.Handler.class, CreateItemMessage.class)
            .toClient(PingMessage.Handler.class, PingMessage.class)
            .toClient(ViewMessage.Handler.class, ViewMessage.class);
    }
}
