package com.marrybye.retromcrenewed.modules.village.network;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

import cpw.mods.fml.relauncher.Side;

public class VillageNetwork {

    public static final ModuleChannel INSTANCE = ModuleChannel.create("village");

    private static int packetId = 0;

    public static void init() {
        INSTANCE.registerMessage(PacketSelectTrade.Handler.class, PacketSelectTrade.class, packetId++, Side.SERVER);
        INSTANCE
            .registerMessage(PacketSyncTradeState.Handler.class, PacketSyncTradeState.class, packetId++, Side.CLIENT);
        INSTANCE.registerMessage(
            PacketSyncVillagerData.Handler.class,
            PacketSyncVillagerData.class,
            packetId++,
            Side.CLIENT);
        INSTANCE.registerMessage(PacketSyncRaidBar.Handler.class, PacketSyncRaidBar.class, packetId++, Side.CLIENT);
        INSTANCE.registerMessage(PacketTotemUsed.Handler.class, PacketTotemUsed.class, packetId++, Side.CLIENT);
    }

    public static void sendRaidBar(EntityPlayerMP player, PacketSyncRaidBar message) {
        INSTANCE.sendTo(message, player);
    }

    /** Shows the totem effect to everyone who sees the entity, and to the entity itself. */
    public static void sendTotemUsed(Entity entity, ItemStack totem) {
        Packet packet = INSTANCE.getPacketFrom(new PacketTotemUsed(entity.getEntityId(), totem));
        ((WorldServer) entity.worldObj).getEntityTracker()
            .func_151248_b(entity, packet);
    }

    public static void sendSelectTrade(int tradeIndex) {
        INSTANCE.sendToServer(new PacketSelectTrade(tradeIndex));
    }

    public static void sendSelectTrade(int tradeIndex, boolean shiftClick) {
        INSTANCE.sendToServer(new PacketSelectTrade(tradeIndex, shiftClick));
    }

    public static void sendSyncTradeState(EntityPlayerMP player, PacketSyncTradeState message) {
        INSTANCE.sendTo(message, player);
    }

    public static void sendVillagerData(EntityPlayerMP player, PacketSyncVillagerData message) {
        INSTANCE.sendTo(message, player);
    }
}
