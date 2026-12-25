package com.marrybye.retromcrenewed.modules.spears;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.Vec3;

/** SpearUseGoal of 26.4: runs at the target with the lowered spear, turns away and runs again. */
public class EntityAISpearUse extends EntityAIBase {

    private static final int REPOSITION_DISTANCE = 7;
    private static final int COOLDOWN_DISTANCE = 11;
    private static final int RIDER_DISTANCE = 2;
    private static final int MAX_FLEEING_TIME = 100;
    private static final int HEIGHT = 7;

    private final EntityCreature mob;
    private final MobCharge charge;
    private final double speed;
    private final double approachSq;
    private final double nearSq;

    private boolean engaged;
    private boolean done;
    private int fleeingTime;
    private Vec3 away;

    public EntityAISpearUse(EntityCreature mob, double speed, double approachDistance, double nearDistance) {
        this.mob = mob;
        this.charge = new MobCharge(mob);
        this.speed = speed;
        this.approachSq = approachDistance * approachDistance;
        this.nearSq = nearDistance * nearDistance;
        this.setMutexBits(3);
    }

    private boolean canAttack() {
        EntityLivingBase target = this.mob.getAttackTarget();
        return target != null && target.isEntityAlive() && ItemSpear.of(this.mob.getHeldItem()) != null;
    }

    @Override
    public boolean shouldExecute() {
        return this.canAttack();
    }

    @Override
    public boolean continueExecuting() {
        return !this.done && this.canAttack();
    }

    @Override
    public void startExecuting() {
        this.engaged = this.done = false;
        this.fleeingTime = 0;
        this.away = null;
    }

    @Override
    public void resetTask() {
        this.charge.stop();
        this.mob.getNavigator()
            .clearPathEntity();
    }

    @Override
    public void updateTask() {
        this.charge.tick();
        EntityLivingBase target = this.mob.getAttackTarget();
        double distanceSq = this.mob.getDistanceSqToEntity(target);
        int extra = this.mob.isRiding() ? RIDER_DISTANCE : 0;
        this.mob.faceEntity(target, 30, 30);
        this.mob.getLookHelper()
            .setLookPositionWithEntity(target, 30, 30);
        if (!this.engaged) {
            if (distanceSq > this.approachSq) {
                this.mob.getNavigator()
                    .tryMoveToEntityLiving(target, this.speed);
                return;
            }
            this.engaged = true;
            this.charge.start();
        }
        double distance = Math.sqrt(distanceSq);
        if (this.charge.isActive() && this.charge.isOver()) {
            this.charge.stop();
            this.away = this.findAway(target, COOLDOWN_DISTANCE + extra - distance);
            this.fleeingTime = 1;
        }
        if (this.fleeingTime > 0 && ++this.fleeingTime > MAX_FLEEING_TIME) {
            this.done = true;
            return;
        }
        if (this.away == null) {
            boolean moving = this.mob.getNavigator()
                .tryMoveToEntityLiving(target, this.speed);
            if (distanceSq < this.nearSq || !moving)
                this.away = this.findAway(target, REPOSITION_DISTANCE + extra - distance);
            return;
        }
        this.mob.getNavigator()
            .tryMoveToXYZ(this.away.xCoord, this.away.yCoord, this.away.zCoord, this.speed);
        if (!this.mob.getNavigator()
            .noPath() && this.mob.getDistanceSq(this.away.xCoord, this.away.yCoord, this.away.zCoord) > 2) return;
        if (this.fleeingTime > 0) this.done = true;
        else this.away = null;
    }

    private Vec3 findAway(EntityLivingBase target, double distance) {
        return RandomPositionGenerator.findRandomTargetBlockAwayFrom(
            this.mob,
            Math.max(2, (int) Math.ceil(distance)),
            HEIGHT,
            Vec3.createVectorHelper(target.posX, target.posY, target.posZ));
    }
}
