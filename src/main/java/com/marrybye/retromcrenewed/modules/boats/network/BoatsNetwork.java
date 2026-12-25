package com.marrybye.retromcrenewed.modules.boats.network;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

/** The messages of this module. */
public final class BoatsNetwork {

    public static final ModuleChannel INSTANCE = ModuleChannel.create("boats");

    private BoatsNetwork() {}

    public static void register() {
        INSTANCE.toServer(MoveBoat.Handler.class, MoveBoat.class);
        INSTANCE.toClient(CorrectBoat.Handler.class, CorrectBoat.class);
        INSTANCE.toServer(OpenChest.Handler.class, OpenChest.class);
    }
}
