package com.marrybye.retromcrenewed.modules.building;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingFallEvent;

import com.marrybye.retromcrenewed.common.block.IBouncyBlock;
import com.marrybye.retromcrenewed.modules.building.block.BlockStrawBed;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Beds and slime throw back what falls on them: Entity.restituteMovementAfterCollisions of 26.4. */
public final class BouncyBeds {

    private static final double RESTITUTION = 0.75D;
    /** Of everything that is no mob. */
    private static final double DEAD_FACTOR = 0.8D;
    private static final double GRAVITY = 0.08D;
    private static final double DEAD_GRAVITY = 0.04D;
    private static final double DRAG = 0.98D;
    /** Walking on slime. */
    private static final double WALK_FACTOR = 0.4D;
    private static final float FALL_REDUCTION = 0.5F;

    private static Block getGround(Entity entity) {
        return entity.worldObj.getBlock(
            MathHelper.floor_double(entity.posX),
            MathHelper.floor_double(entity.boundingBox.minY - 0.2D),
            MathHelper.floor_double(entity.posZ));
    }

    private static boolean isBouncyBed(Block block) {
        return block instanceof BlockBed && !(block instanceof BlockStrawBed);
    }

    private static double getRestitution(Block ground) {
        if (ground instanceof IBouncyBlock bouncy) return bouncy.getRestitution();
        return BuildingConfig.bouncyBeds && isBouncyBed(ground) ? RESTITUTION : 0;
    }

    /** {@code SlimeBlock.stepOn}. */
    private static void slowDown(Entity entity) {
        if (entity.isSneaking() || !(getGround(entity) instanceof IBouncyBlock bouncy) || !bouncy.isSticky()) return;
        entity.motionX *= WALK_FACTOR;
        entity.motionZ *= WALK_FACTOR;
    }

    /**
     * @param wanted the vertical speed
     * @param moved  how far the entity came with it before it met something
     * @return the speed after that
     */
    public static double bounce(Entity entity, double wanted, double moved) {
        boolean living = entity instanceof EntityLivingBase;
        double gravity = living ? GRAVITY : DEAD_GRAVITY;
        if (-wanted <= gravity) {
            slowDown(entity);
            return 0;
        }
        double restitution = entity.isSneaking() ? 0 : getRestitution(getGround(entity));
        return restitution == 0 ? 0
            : getSpeed(wanted, moved, gravity, living ? restitution : restitution * DEAD_FACTOR);
    }

    static double getSpeed(double wanted, double moved, double gravity, double restitution) {
        double portion = moved / wanted;
        return (portion * gravity - wanted) * (1 + portion * (DRAG - 1)) * restitution;
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        Block ground = getGround(event.entity);
        if (ground instanceof IBouncyBlock bouncy) {
            if (event.entity.isSneaking()) return;
            event.distance *= 1 - bouncy.getFallReduction();
            if (bouncy.getBounceSound() != null) event.entity.playSound(bouncy.getBounceSound(), 1, 1);
        } else if (BuildingConfig.bouncyBeds && isBouncyBed(ground)) event.distance *= 1 - FALL_REDUCTION;
    }
}
