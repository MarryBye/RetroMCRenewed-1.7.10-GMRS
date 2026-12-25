package com.marrybye.retromcrenewed.modules.building;

import net.minecraft.block.BlockBed;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingFallEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Beds throw back what falls on them: Entity.restituteMovementAfterCollisions of 26.4. */
public final class BouncyBeds {

    private static final double RESTITUTION = 0.75D;
    /** Of everything that is no mob. */
    private static final double DEAD_FACTOR = 0.8D;
    private static final double GRAVITY = 0.08D;
    private static final double DEAD_GRAVITY = 0.04D;
    private static final double DRAG = 0.98D;
    private static final float FALL_REDUCTION = 0.5F;

    private static boolean isOnBed(Entity entity) {
        return entity.worldObj.getBlock(
            MathHelper.floor_double(entity.posX),
            MathHelper.floor_double(entity.boundingBox.minY - 0.2D),
            MathHelper.floor_double(entity.posZ)) instanceof BlockBed;
    }

    /**
     * @param wanted the vertical speed
     * @param moved  how far the entity came with it before it met something
     * @return the speed after that
     */
    public static double bounce(Entity entity, double wanted, double moved) {
        boolean living = entity instanceof EntityLivingBase;
        double gravity = living ? GRAVITY : DEAD_GRAVITY;
        if (!BuildingConfig.bouncyBeds || -wanted <= gravity || entity.isSneaking() || !isOnBed(entity)) return 0;
        return getSpeed(wanted, moved, gravity, living ? RESTITUTION : RESTITUTION * DEAD_FACTOR);
    }

    static double getSpeed(double wanted, double moved, double gravity, double restitution) {
        double portion = moved / wanted;
        return (portion * gravity - wanted) * (1 + portion * (DRAG - 1)) * restitution;
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        if (BuildingConfig.bouncyBeds && isOnBed(event.entity)) event.distance *= 1 - FALL_REDUCTION;
    }
}
