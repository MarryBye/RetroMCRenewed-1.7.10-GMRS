package com.marrybye.retromcrenewed.modules.accessories.network;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

public final class AccessoriesNetwork {

    public static final ModuleChannel INSTANCE = ModuleChannel.create("accessories");

    private AccessoriesNetwork() {}

    public static void init() {
        INSTANCE.toClient(WornItems.Handler.class, WornItems.class);
        INSTANCE.toServer(HidePlace.Handler.class, HidePlace.class);
        INSTANCE.toServer(UseSpyglass.Handler.class, UseSpyglass.class);
        INSTANCE.toServer(OpenSatchelStation.Handler.class, OpenSatchelStation.class);
    }
}
