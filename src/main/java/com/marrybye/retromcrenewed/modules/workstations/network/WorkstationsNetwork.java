package com.marrybye.retromcrenewed.modules.workstations.network;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

import cpw.mods.fml.common.network.NetworkRegistry;

/** The messages of this module. */
public final class WorkstationsNetwork {

    public static final ModuleChannel INSTANCE = ModuleChannel.create("workstations");

    /** Distance at which clients still know raiders. */
    private static final double GLOW_RANGE = 128.0D;

    private WorkstationsNetwork() {}

    public static void register() {
        INSTANCE.toServer(PacketSelectStationRecipe.Handler.class, PacketSelectStationRecipe.class);
        INSTANCE.toClient(PacketGlow.Handler.class, PacketGlow.class);
        INSTANCE.toServer(PacketRepairPoints.Handler.class, PacketRepairPoints.class);
    }

    /** Outlines the entities for everyone near the block. */
    public static void sendGlow(TileEntity source, List<? extends Entity> entities, int ticks) {
        int[] ids = entities.stream()
            .mapToInt(Entity::getEntityId)
            .toArray();
        INSTANCE.sendToAllAround(
            new PacketGlow(ids, ticks),
            new NetworkRegistry.TargetPoint(
                source.getWorldObj().provider.dimensionId,
                source.xCoord,
                source.yCoord,
                source.zCoord,
                GLOW_RANGE));
    }

    public static void sendSelectStationRecipe(int recipeIndex) {
        INSTANCE.sendToServer(new PacketSelectStationRecipe(recipeIndex));
    }
}
