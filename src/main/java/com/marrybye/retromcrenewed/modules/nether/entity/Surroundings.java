package com.marrybye.retromcrenewed.modules.nether.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import com.marrybye.retromcrenewed.common.entity.GameModes;

/** What the sensors of 26.4 tell a mob about the creatures around it. */
final class Surroundings {

    static final double REACH = 16;

    private Surroundings() {}

    static <T extends EntityLivingBase> List<T> find(EntityLiving mob, Class<T> type, boolean visible,
        Predicate<T> wanted) {
        List<T> found = new ArrayList<>();
        for (Object object : mob.worldObj.getEntitiesWithinAABB(type, mob.boundingBox.expand(REACH, REACH, REACH))) {
            T entity = type.cast(object);
            if (entity != mob && entity.isEntityAlive()
                && wanted.test(entity)
                && (!visible || mob.getEntitySenses()
                    .canSee(entity)))
                found.add(entity);
        }
        return found;
    }

    static <T extends EntityLivingBase> T nearest(EntityLiving mob, Class<T> type, Predicate<T> wanted) {
        T nearest = null;
        for (T entity : find(mob, type, true, wanted)) {
            if (nearest == null || mob.getDistanceSqToEntity(entity) < mob.getDistanceSqToEntity(nearest))
                nearest = entity;
        }
        return nearest;
    }

    static boolean canAttack(EntityLivingBase target) {
        if (target == null || !target.isEntityAlive()) return false;
        return !(target instanceof EntityPlayer player) || !player.capabilities.disableDamage && !isSpectator(player);
    }

    static boolean isSpectator(EntityPlayer player) {
        return GameModes.isSpectator(player);
    }

    static EntityPlayer nearestPlayer(EntityLiving mob, Predicate<EntityPlayer> wanted) {
        return nearest(mob, EntityPlayer.class, player -> canAttack(player) && wanted.test(player));
    }

    /** The nearer one of two, of which one may be missing. */
    static EntityLivingBase nearer(EntityLiving mob, EntityLivingBase first, EntityLivingBase second) {
        if (first == null) return second;
        if (second == null) return first;
        return mob.getDistanceSqToEntity(first) <= mob.getDistanceSqToEntity(second) ? first : second;
    }
}
