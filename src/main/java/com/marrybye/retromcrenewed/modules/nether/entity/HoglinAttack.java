package com.marrybye.retromcrenewed.modules.nether.entity;

import java.util.Random;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;

/** HoglinBase of 26.4: hoglins and zoglins throw whom they hit into the air. */
final class HoglinAttack {

    static final int ANIMATION_TICKS = 10;
    static final byte EVENT = 4;
    static final float BABY_CHANCE = 0.2F;
    static final double ADULT_DAMAGE = 6;
    static final double BABY_DAMAGE = 0.5D;

    private HoglinAttack() {}

    static boolean hit(EntityLiving mob, EntityLivingBase target) {
        float power = (float) mob.getEntityAttribute(SharedMonsterAttributes.attackDamage)
            .getAttributeValue();
        Random random = mob.getRNG();
        float damage = !mob.isChild() && (int) power > 0 ? power / 2 + random.nextInt((int) power) : power;
        boolean hurt = target.attackEntityFrom(DamageSource.causeMobDamage(mob), damage);
        if (hurt && !mob.isChild()) throwTarget(mob, target, random);
        return hurt;
    }

    private static void throwTarget(EntityLiving mob, EntityLivingBase target, Random random) {
        double power = 1 - target.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
            .getAttributeValue();
        if (power <= 0) return;
        Vec3 push = Vec3.createVectorHelper(target.posX - mob.posX, 0, target.posZ - mob.posZ)
            .normalize();
        double scale = power * (random.nextFloat() * 0.5F + 0.2F);
        // 26.4 takes these degrees for radians, so the direction is anything but the one of the attack.
        push.rotateAroundY(random.nextInt(21) - 10);
        target.addVelocity(push.xCoord * scale, power * random.nextFloat() * 0.5D, push.zCoord * scale);
        target.velocityChanged = true;
    }

    /** MeleeAttack with a pause of 40 ticks, or 15 for the young ones. */
    static class Melee extends EntityAIAttackOnCollide {

        private final EntityCreature mob;
        private int pause;

        Melee(EntityCreature mob) {
            super(mob, 1, false);
            this.mob = mob;
        }

        @Override
        public void updateTask() {
            EntityLivingBase target = this.mob.getAttackTarget();
            if (target == null) return;
            this.mob.getLookHelper()
                .setLookPositionWithEntity(target, 30, 30);
            double reach = this.mob.width * 2 * this.mob.width * 2 + target.width;
            boolean near = this.mob.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ) <= reach;
            if (!near && this.mob.ticksExisted % 10 == 0 || this.mob.getNavigator()
                .noPath() && !near) this.mob.getNavigator()
                    .tryMoveToEntityLiving(target, 1);
            if (this.pause > 0) --this.pause;
            if (!near || this.pause > 0) return;
            this.pause = this.mob.isChild() ? 15 : 40;
            this.mob.attackEntityAsMob(target);
        }
    }
}
