package com.marrybye.retromcrenewed.modules.commands.spectator;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecartContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.modules.commands.command.Teleports;
import com.marrybye.retromcrenewed.modules.commands.network.SpectatorAction;

/** What the server does for spectators. */
public final class SpectatorActions {

    /** Range of a player plus the three blocks that 26.4 allows. */
    private static final double REACH = 8.0D;

    private SpectatorActions() {}

    public static void handle(EntityPlayerMP player, SpectatorAction action) {
        if (!GameModes.isSpectator(player)) return;
        int[] target = action.target;
        switch (action.type) {
            case WATCH -> {
                Entity entity = player.worldObj.getEntityByID(target[0]);
                if (isNear(player, entity) && !GameModes.isSpectator(entity)) Cameras.set(player, entity);
            }
            case STOP -> Cameras.set(player, null);
            case TELEPORT -> teleport(player, action.name);
            case OPEN_BLOCK -> open(player, target[0], target[1], target[2]);
            case OPEN_ENTITY -> {
                Entity entity = player.worldObj.getEntityByID(target[0]);
                if (isNear(player, entity) && entity instanceof EntityMinecartContainer cart)
                    cart.interactFirst(player);
            }
        }
    }

    private static boolean isNear(EntityPlayer player, Entity entity) {
        return entity != null && entity != player
            && entity.isEntityAlive()
            && player.getDistanceSqToEntity(entity) < REACH * REACH;
    }

    private static void teleport(EntityPlayerMP player, String name) {
        EntityPlayerMP target = player.mcServer.getConfigurationManager()
            .func_152612_a(name);
        if (target == null || target == player) return;
        Cameras.set(player, null);
        Teleports.teleport(
            player,
            target.getServerForPlayer(),
            target.posX,
            target.posY,
            target.posZ,
            target.rotationYaw,
            target.rotationPitch);
    }

    /** Blocks do not know spectators, so the hand has to be empty for them. */
    private static void open(EntityPlayerMP player, int x, int y, int z) {
        World world = player.worldObj;
        if (player.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D) >= REACH * REACH || !world.blockExists(x, y, z)
            || !Spectators.canOpen(world, x, y, z)) return;
        ItemStack[] items = player.inventory.mainInventory;
        int slot = player.inventory.currentItem;
        ItemStack held = items[slot];
        items[slot] = null;
        try {
            world.getBlock(x, y, z)
                .onBlockActivated(world, x, y, z, player, 1, 0.5F, 0.5F, 0.5F);
        } finally {
            items[slot] = held;
        }
    }
}
