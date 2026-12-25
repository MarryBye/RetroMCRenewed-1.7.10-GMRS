package com.marrybye.retromcrenewed.common.entity;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/**
 * Spawns mobs around the players of one dimension that the spawner of 1.7.10 cannot place, such as mobs in water. Has
 * to
 * be registered on the FML bus.
 */
public abstract class PlayerAreaSpawner {

    /** Length of a cycle. The spawners use different ticks of it. */
    protected static final int CYCLE_TICKS = 100;

    /** @param phase the tick of the current cycle, from 0 to {@link #CYCLE_TICKS} */
    protected abstract void spawn(World world, List<EntityPlayer> players, int phase);

    protected int getDimension() {
        return 0;
    }

    @SuppressWarnings("unchecked")
    @SubscribeEvent
    public final void onWorldTick(TickEvent.WorldTickEvent event) {
        World world = event.world;
        if (event.phase != TickEvent.Phase.END || world == null
            || world.isRemote
            || world.provider.dimensionId != this.getDimension()
            || world.playerEntities.isEmpty()
            || !world.getGameRules()
                .getGameRuleBooleanValue("doMobSpawning"))
            return;
        spawn(world, world.playerEntities, (int) (world.getTotalWorldTime() % CYCLE_TICKS));
    }

    /** Collision check plus Forge's spawn event, so mods that restrict spawning also control ours. */
    protected static boolean canPlace(World world, EntityLiving entity) {
        return world.checkNoEntityCollision(entity.boundingBox)
            && world.getCollidingBoundingBoxes(entity, entity.boundingBox)
                .isEmpty()
            && ForgeEventFactory
                .canEntitySpawn(entity, world, (float) entity.posX, (float) entity.posY, (float) entity.posZ)
                != Event.Result.DENY;
    }

    protected static boolean place(World world, EntityLiving mob, int x, int y, int z, Random rand) {
        mob.setLocationAndAngles(x + 0.5D, y, z + 0.5D, rand.nextFloat() * 360.0F, 0.0F);
        return canPlace(world, mob) && world.spawnEntityInWorld(mob);
    }
}
