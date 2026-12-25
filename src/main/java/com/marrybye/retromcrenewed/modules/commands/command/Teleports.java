package com.marrybye.retromcrenewed.modules.commands.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.modules.commands.EntityAnchor;
import com.marrybye.retromcrenewed.modules.commands.Vec2;

/** Moves entities, also to other dimensions. */
public final class Teleports {

    /** Leaves out the search for a portal. */
    private static final class NoPortal extends Teleporter {

        NoPortal(WorldServer world) {
            super(world);
        }

        @Override
        public void placeInPortal(Entity entity, double x, double y, double z, float yaw) {}

        @Override
        public boolean placeInExistingPortal(Entity entity, double x, double y, double z, float yaw) {
            return true;
        }

        @Override
        public boolean makePortal(Entity entity) {
            return true;
        }

        @Override
        public void removeStalePortalLocations(long time) {}
    }

    private Teleports() {}

    /** Returns the entity at the new place: in another dimension it is a new one, unless it is a player. */
    public static Entity teleport(Entity entity, WorldServer world, double x, double y, double z, float yaw,
        float pitch) {
        yaw = MathHelper.wrapAngleTo180_float(yaw);
        pitch = MathHelper.wrapAngleTo180_float(pitch);
        entity.mountEntity(null);
        if (entity instanceof EntityPlayerMP player) {
            if (player.isPlayerSleeping()) player.wakeUpPlayer(true, true, false);
            if (player.worldObj != world) player.mcServer.getConfigurationManager()
                .transferPlayerToDimension(player, world.provider.dimensionId, new NoPortal(world));
            player.playerNetServerHandler.setPlayerLocation(x, y, z, yaw, pitch);
            player.rotationYawHead = yaw;
            land(player);
            return player;
        }
        if (entity.worldObj != world) {
            Entity moved = EntityList.createEntityByName(EntityList.getEntityString(entity), world);
            if (moved == null) return entity;
            moved.copyDataFrom(entity, true);
            moved.dimension = world.provider.dimensionId;
            entity.setDead();
            moved.setLocationAndAngles(x, y, z, yaw, pitch);
            moved.forceSpawn = true;
            world.spawnEntityInWorld(moved);
            moved.forceSpawn = false;
            entity = moved;
        }
        entity.setLocationAndAngles(x, y, z, yaw, pitch);
        turnHead(entity, yaw);
        land(entity);
        if (entity instanceof EntityLiving mob) mob.getNavigator()
            .clearPathEntity();
        return entity;
    }

    /** The method of the game for it is only there on the client. */
    private static void turnHead(Entity entity, float yaw) {
        if (entity instanceof EntityLivingBase living) living.rotationYawHead = yaw;
    }

    private static void land(Entity entity) {
        entity.motionY = 0.0;
        entity.onGround = true;
        entity.fallDistance = 0.0F;
    }

    static void rotate(Entity entity, float yaw, float pitch) {
        yaw = MathHelper.wrapAngleTo180_float(yaw);
        pitch = MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(pitch), -90.0F, 90.0F);
        if (entity instanceof EntityPlayerMP player) {
            player.playerNetServerHandler.setPlayerLocation(player.posX, player.posY, player.posZ, yaw, pitch);
        } else {
            entity.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, yaw, pitch);
        }
        turnHead(entity, yaw);
    }

    static void lookAt(Entity entity, Vec3 target) {
        Vec2 rotation = EntityAnchor.lookAt(EntityAnchor.EYES.apply(entity), target);
        rotate(entity, rotation.y, rotation.x);
    }
}
