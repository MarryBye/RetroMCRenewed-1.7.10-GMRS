package com.marrybye.retromcrenewed.modules.animals.entity;

import java.util.Random;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

/** CamelAi of 26.4. */
final class CamelGoals {

    private CamelGoals() {}

    static final class Panic extends EntityAIPanic {

        private final EntityCamel camel;

        Panic(EntityCamel camel) {
            super(camel, 4);
            this.camel = camel;
        }

        @Override
        public void startExecuting() {
            this.camel.standUpInstantly();
            super.startExecuting();
        }
    }

    /** What it does if nothing else is to be done: one of four things, until one of them is possible. */
    static final class Idle extends EntityAIBase {

        private static final int CHOICES = 4;
        private static final double SPEED = 2;
        private static final int MINIMAL_POSE_TICKS = 20 * 20;

        private final EntityCamel camel;
        private int rest;

        Idle(EntityCamel camel) {
            this.camel = camel;
            this.setMutexBits(1);
        }

        /** Every choice is done at once; the navigator does the walking. */
        @Override
        public boolean shouldExecute() {
            if (this.rest > 0) {
                // The game asks every third tick.
                this.rest -= 3;
                return false;
            }
            if (!this.camel.getNavigator()
                .noPath()) return false;
            Random random = this.camel.getRNG();
            int first = random.nextInt(CHOICES);
            for (int i = 0; i < CHOICES; i++) if (this.choose((first + i) % CHOICES, random)) break;
            return false;
        }

        private boolean choose(int choice, Random random) {
            switch (choice) {
                case 0:
                    return !this.camel.refusesToMove()
                        && this.walkTo(RandomPositionGenerator.findRandomTarget(this.camel, 10, 7));
                case 1:
                    return !this.camel.refusesToMove() && this.walkToPlayer();
                case 2:
                    return this.changePose();
                default:
                    this.rest = 30 + random.nextInt(31);
                    return true;
            }
        }

        private boolean walkTo(Vec3 target) {
            return target != null && this.camel.getNavigator()
                .tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, SPEED);
        }

        private boolean walkToPlayer() {
            EntityPlayer player = this.camel.worldObj.getClosestPlayerToEntity(this.camel, 6);
            return player != null && this.camel.getDistanceSqToEntity(player) > 3 * 3
                && this.camel.getNavigator()
                    .tryMoveToEntityLiving(player, SPEED);
        }

        private boolean changePose() {
            if (this.camel.isInWater() || this.camel.getPoseTime() < MINIMAL_POSE_TICKS
                || this.camel.getLeashed()
                || !this.camel.onGround
                || !this.camel.canChangePose()) return false;
            if (this.camel.isSitting()) this.camel.standUp();
            else this.camel.sitDown();
            return true;
        }
    }
}
