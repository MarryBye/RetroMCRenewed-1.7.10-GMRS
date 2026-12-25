package com.marrybye.retromcrenewed.modules.commands.spectator;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.modules.commands.command.Teleports;
import com.marrybye.retromcrenewed.modules.commands.network.CameraMessage;
import com.marrybye.retromcrenewed.modules.commands.network.CommandsNetwork;

/** The entities through whose eyes spectators look: ServerPlayer.setCamera of 26.4. */
public final class Cameras {

    private static final Map<EntityPlayerMP, EntityLivingBase> CAMERAS = new WeakHashMap<>();

    private Cameras() {}

    public static boolean isWatching(EntityPlayerMP player) {
        return CAMERAS.containsKey(player);
    }

    /** The camera of 1.7.10 can only be a living being. */
    public static boolean canWatch(Entity entity) {
        return entity instanceof EntityLivingBase;
    }

    /** @param target null for the player's own eyes */
    public static void set(EntityPlayerMP player, Entity target) {
        if (target == null) {
            EntityLivingBase camera = CAMERAS.remove(player);
            if (camera == null) return;
            player.playerNetServerHandler
                .setPlayerLocation(player.posX, player.posY, player.posZ, camera.rotationYawHead, camera.rotationPitch);
            CommandsNetwork.INSTANCE.sendTo(new CameraMessage(player.getEntityId()), player);
        } else if (target instanceof EntityLivingBase camera && CAMERAS.get(player) != camera) {
            Teleports.teleport(
                player,
                (WorldServer) camera.worldObj,
                camera.posX,
                camera.posY,
                camera.posZ,
                camera.rotationYawHead,
                camera.rotationPitch);
            CAMERAS.put(player, camera);
            CommandsNetwork.INSTANCE.sendTo(new CameraMessage(camera.getEntityId()), player);
        }
    }

    /** Called every tick of the server, since players only tick with the movements that are ignored meanwhile. */
    public static void tick() {
        if (!CAMERAS.isEmpty()) new ArrayList<>(CAMERAS.keySet()).forEach(Cameras::follow);
    }

    /** The player moves with the entity, so that the world around it is sent. */
    private static void follow(EntityPlayerMP player) {
        EntityLivingBase camera = CAMERAS.get(player);
        if (camera == null) return;
        if (player.isSneaking() || !camera.isEntityAlive()
            || camera.worldObj != player.worldObj
            || !GameModes.isSpectator(player)) {
            set(player, null);
            return;
        }
        player
            .setLocationAndAngles(camera.posX, camera.posY, camera.posZ, camera.rotationYawHead, camera.rotationPitch);
        player.getServerForPlayer()
            .getPlayerManager()
            .updatePlayerPertinentChunks(player);
    }

    public static void forget(EntityPlayerMP player) {
        CAMERAS.remove(player);
    }
}
