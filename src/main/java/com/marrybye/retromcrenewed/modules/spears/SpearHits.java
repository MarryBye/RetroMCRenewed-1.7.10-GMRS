package com.marrybye.retromcrenewed.modules.spears;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

import com.marrybye.retromcrenewed.api.combat.ICombatPlayer;
import com.marrybye.retromcrenewed.common.entity.EntitySeat;
import com.marrybye.retromcrenewed.common.entity.GameModes;

/** ProjectileUtil.getHitEntitiesAlong and LivingEntity.stabAttack of 26.4 with the attack range of spears. */
final class SpearHits {

    /** Only of charges. In 26.4 stabs miss whoever is closer as well, here they hit up to the eyes of the player. */
    private static final double MIN_REACH = 2;
    private static final double MAX_REACH = 4.5D;
    private static final double CREATIVE_REACH = 6.5D;
    private static final double MARGIN = 0.125D;
    private static final double MOB_FACTOR = 0.5D;
    private static final float KNOCKBACK = 0.4F;
    /** Of the attacker, for every push. */
    private static final double SLOWDOWN = 0.6D;
    private static final float EXHAUSTION = 0.1F;

    private SpearHits() {}

    /**
     * Everything in the way of the point.
     *
     * @param speed   how fast the attacker moves in the direction it looks, in blocks a tick
     * @param charges with a lowered spear, not with a left click
     */
    static List<Entity> find(EntityLivingBase attacker, Vec3 look, double speed, boolean charges) {
        List<Entity> hits = new ArrayList<>();
        double min = getMinReach(attacker instanceof EntityPlayer, charges);
        double max = MAX_REACH;
        if (attacker instanceof EntityPlayer player) {
            if (player.capabilities.isCreativeMode) max = CREATIVE_REACH;
        } else {
            max *= MOB_FACTOR;
        }
        max += Math.max(0, speed);
        double eyes = attacker.posY + attacker.getEyeHeight();
        Vec3 eye = vec(attacker.posX, eyes, attacker.posZ);
        Vec3 from = eye.addVector(look.xCoord * min, look.yCoord * min, look.zCoord * min);
        Vec3 to = eye.addVector(look.xCoord * max, look.yCoord * max, look.zCoord * max);
        Vec3 wall = findWall(attacker, eye, to);
        if (wall != null) {
            to = wall;
            if (eye.squareDistanceTo(to) < eye.squareDistanceTo(from)) return hits;
        }
        AxisAlignedBB area = AxisAlignedBB
            .getBoundingBox(
                Math.min(from.xCoord, to.xCoord),
                Math.min(from.yCoord, to.yCoord),
                Math.min(from.zCoord, to.zCoord),
                Math.max(from.xCoord, to.xCoord),
                Math.max(from.yCoord, to.yCoord),
                Math.max(from.zCoord, to.zCoord))
            .expand(1 + MARGIN, 1 + MARGIN, 1 + MARGIN);
        for (Object object : attacker.worldObj.getEntitiesWithinAABBExcludingEntity(attacker, area)) {
            Entity target = (Entity) object;
            if (canHit(attacker, target) && isInWay(attacker, target.boundingBox, from, to)) hits.add(target);
        }
        return hits;
    }

    static double getMinReach(boolean player, boolean charges) {
        if (!charges) return 0;
        return player ? MIN_REACH : MIN_REACH * MOB_FACTOR;
    }

    /** Also if it begins inside of the box. */
    static boolean crosses(AxisAlignedBB box, Vec3 from, Vec3 to) {
        return box.isVecInside(from) || box.calculateIntercept(from, to) != null;
    }

    private static Vec3 vec(double x, double y, double z) {
        return Vec3.createVectorHelper(x, y, z);
    }

    /** The first solid block. The game changes the vectors that it gets. */
    private static Vec3 findWall(EntityLivingBase attacker, Vec3 from, Vec3 to) {
        MovingObjectPosition hit = attacker.worldObj.func_147447_a(
            vec(from.xCoord, from.yCoord, from.zCoord),
            vec(to.xCoord, to.yCoord, to.zCoord),
            false,
            true,
            false);
        return hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK ? null : hit.hitVec;
    }

    private static boolean isInWay(EntityLivingBase attacker, AxisAlignedBB box, Vec3 from, Vec3 to) {
        if (crosses(box, from, to)) return true;
        MovingObjectPosition near = box.expand(MARGIN, MARGIN, MARGIN)
            .calculateIntercept(from, to);
        if (near == null) return false;
        Vec3 middle = vec((box.minX + box.maxX) / 2, (box.minY + box.maxY) / 2, (box.minZ + box.maxZ) / 2);
        Vec3 wall = findWall(attacker, near.hitVec, middle);
        return box.calculateIntercept(near.hitVec, wall == null ? middle : wall) != null;
    }

    private static boolean canHit(EntityLivingBase attacker, Entity target) {
        if (!target.isEntityAlive() || !target.canBeCollidedWith() || target.isEntityInvulnerable()) return false;
        if (target instanceof EntityPlayer player && (GameModes.isSpectator(player)
            || attacker instanceof EntityPlayer attacking && !attacking.canAttackPlayer(player))) return false;
        return getRoot(attacker) != getRoot(target);
    }

    static Entity getRoot(Entity entity) {
        while (true) {
            if (entity instanceof EntitySeat seat && seat.getVehicle() != null) entity = seat.getVehicle();
            else if (entity.ridingEntity != null) entity = entity.ridingEntity;
            else return entity;
        }
    }

    /**
     * @param bonusScale share of the damage of enchantments
     * @return whether something happened to the target
     */
    static boolean stab(EntityLivingBase attacker, ItemStack stack, Entity target, float damage, float bonusScale,
        boolean hurts, boolean knocksBack, boolean dismounts) {
        EntityLivingBase living = target instanceof EntityLivingBase ? (EntityLivingBase) target : null;
        float bonus = living == null ? 0 : EnchantmentHelper.getEnchantmentModifierLiving(attacker, living);
        int fire = EnchantmentHelper.getFireAspectModifier(attacker);
        float health = living == null ? 0 : living.getHealth();
        boolean lit = hurts && fire > 0 && living != null && !living.isBurning();
        // So that what it drops is already cooked, as with swords.
        if (lit) living.setFire(1);
        double motionX = target.motionX;
        double motionY = target.motionY;
        double motionZ = target.motionZ;
        boolean hurt = hurts && hurt(attacker, target, damage + bonus * bonusScale);
        if (living != null) {
            // The tag no_knockback: only what follows pushes.
            target.motionX = motionX;
            target.motionY = motionY;
            target.motionZ = motionZ;
        }
        if (lit && !hurt) living.extinguish();

        if (knocksBack && living != null) {
            push(attacker, living, KNOCKBACK);
            int level = EnchantmentHelper.getKnockbackModifier(attacker, living);
            if (level > 0) push(attacker, living, level / 2.0F);
        }
        boolean dismounted = dismounts && target.ridingEntity != null;
        if (dismounted) target.mountEntity(null);
        if (!hurt && !knocksBack && !dismounted) return false;

        if (hurt && living != null) {
            if (fire > 0) living.setFire(fire * 4);
            EnchantmentHelper.func_151384_a(living, attacker);
            EnchantmentHelper.func_151385_b(attacker, living);
        }
        attacker.setLastAttacker(target);
        if (attacker instanceof EntityPlayer player) {
            if (bonus > 0) player.onEnchantmentCritical(target);
            if (living != null) stack.hitEntity(living, player);
            if (living != null)
                player.addStat(StatList.damageDealtStat, Math.round((health - living.getHealth()) * 10));
            player.addExhaustion(EXHAUSTION);
        }
        return true;
    }

    private static boolean hurt(EntityLivingBase attacker, Entity target, float damage) {
        EntityDamageSource source = new EntityDamageSource("retromcrenewed.spear", attacker);
        if (!(attacker instanceof ICombatPlayer player)) return target.attackEntityFrom(source, damage);
        // The damage is complete and must not be reduced again by the time since the last attack.
        boolean handled = player.isAttackScalingHandled();
        player.setAttackScalingHandled(true);
        try {
            return target.attackEntityFrom(source, damage);
        } finally {
            player.setAttackScalingHandled(handled);
        }
    }

    /** LivingEntity.knockback, away from the attacker. */
    private static void push(EntityLivingBase attacker, EntityLivingBase target, double power) {
        power *= 1 - target.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
            .getAttributeValue();
        if (power <= 0) return;
        float yaw = attacker.rotationYaw * (float) Math.PI / 180;
        target.motionX = target.motionX / 2 - MathHelper.sin(yaw) * power;
        target.motionZ = target.motionZ / 2 + MathHelper.cos(yaw) * power;
        if (target.onGround) target.motionY = Math.min(0.4D, target.motionY / 2 + power);
        target.isAirBorne = true;
        target.velocityChanged = true;
        attacker.motionX *= SLOWDOWN;
        attacker.motionZ *= SLOWDOWN;
    }
}
