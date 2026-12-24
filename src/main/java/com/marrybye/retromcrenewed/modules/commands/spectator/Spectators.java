package com.marrybye.retromcrenewed.modules.commands.spectator;

import java.util.List;

import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.mixins.early.common.EntityTrackerAccessor;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** What players do and do not do in spectator mode. */
public class Spectators {

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START && isSpectator(event.player)) keepFloating(event.player);
    }

    /** The client knows it only of its own player. */
    protected boolean isSpectator(EntityPlayer player) {
        return GameModes.isSpectator(player);
    }

    private static void keepFloating(EntityPlayer player) {
        player.noClip = true;
        player.onGround = false;
        player.preventEntitySpawning = false;
        player.capabilities.isFlying = true;
        if (!player.isInvisible()) player.setInvisible(true);
    }

    /** Called when the mode of a player changes from or to the spectator mode. */
    public static void changed(EntityPlayer player, boolean spectator) {
        if (spectator) {
            if (player.ridingEntity != null) player.mountEntity(null);
            keepFloating(player);
        } else {
            player.noClip = false;
            player.preventEntitySpawning = true;
            player.setInvisible(player.isPotionActive(Potion.invisibility));
        }
        if (player instanceof EntityPlayerMP playerMP) updateVisibility(playerMP);
    }

    private static void updateVisibility(EntityPlayerMP changed) {
        WorldServer world = changed.getServerForPlayer();
        EntityTracker tracker = world.getEntityTracker();
        for (Object player : world.playerEntities) {
            EntityTrackerEntry entry = (EntityTrackerEntry) ((EntityTrackerAccessor) tracker).getTrackedEntityIDs()
                .lookup(((EntityPlayer) player).getEntityId());
            if (entry == null) continue;
            if (player == changed) entry.sendEventsToPlayers(world.playerEntities);
            else entry.tryStartWachingThis(changed);
        }
    }

    /** Spectators are seen only by each other. */
    public static boolean isHidden(Object entity, EntityPlayerMP viewer) {
        return GameModes.isSpectator(entity) && !GameModes.isSpectator(viewer);
    }

    /** The closest player that is not a spectator, or null. */
    public static EntityPlayer getClosest(List<EntityPlayer> players, double x, double y, double z, double distance) {
        double best = distance < 0.0D ? Double.MAX_VALUE : distance * distance;
        EntityPlayer closest = null;
        for (EntityPlayer player : players) {
            double squared = player.getDistanceSq(x, y, z);
            if (squared >= best || GameModes.isSpectator(player)) continue;
            best = squared;
            closest = player;
        }
        return closest;
    }
}
