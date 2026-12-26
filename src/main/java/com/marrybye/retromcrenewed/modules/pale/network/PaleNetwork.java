package com.marrybye.retromcrenewed.modules.pale.network;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;

public final class PaleNetwork {

    private static final ModuleChannel INSTANCE = ModuleChannel.create("pale");
    private static final double RANGE = 64;

    private PaleNetwork() {}

    public static void init() {
        INSTANCE.toClient(TrailMessage.Handler.class, TrailMessage.class);
    }

    /** A particle that flies from one place to another. */
    public static void showTrail(World world, double x, double y, double z, double toX, double toY, double toZ,
        int color, int ticks) {
        INSTANCE.sendToAllAround(
            new TrailMessage(new double[] { x, y, z, toX, toY, toZ }, color, ticks),
            new TargetPoint(world.provider.dimensionId, x, y, z, RANGE));
    }
}
