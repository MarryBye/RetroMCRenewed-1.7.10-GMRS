package com.marrybye.retromcrenewed.modules.animals.entity;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.Vec3;

/** ArmadilloAi of 26.4, as far as it is not that of any animal. */
final class ArmadilloGoals {

    private ArmadilloGoals() {}

    /** Runs from fire, lava and cactuses. From everything else it hides in its shell. */
    static final class Panic extends EntityAIBase {

        private static final double SPEED = 2;

        private final EntityArmadillo armadillo;
        private int ticks;

        Panic(EntityArmadillo armadillo) {
            this.armadillo = armadillo;
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            return this.armadillo.isPanicking();
        }

        @Override
        public void startExecuting() {
            this.ticks = 100 + this.armadillo.getRNG()
                .nextInt(21);
            this.armadillo.rollOut();
            this.armadillo.getNavigator()
                .clearPathEntity();
        }

        @Override
        public boolean continueExecuting() {
            return this.ticks > 0;
        }

        @Override
        public void updateTask() {
            this.ticks--;
            if (!this.armadillo.getNavigator()
                .noPath()) return;
            Vec3 place = RandomPositionGenerator.findRandomTarget(this.armadillo, 5, 4);
            if (place != null) this.armadillo.getNavigator()
                .tryMoveToXYZ(place.xCoord, place.yCoord, place.zCoord, SPEED);
        }

        @Override
        public void resetTask() {
            this.armadillo.stopPanicking();
        }
    }

    /** Rolls up, peeks out from time to time and rolls out when nothing is there any more. */
    static final class BallUp extends EntityAIBase {

        private static final int THRESHOLD = 75;

        private final EntityArmadillo armadillo;
        private int nextPeek;
        private boolean wasInDanger;

        BallUp(EntityArmadillo armadillo) {
            this.armadillo = armadillo;
            this.setMutexBits(7);
        }

        @Override
        public boolean shouldExecute() {
            return this.armadillo.getDanger() > 0 && !this.armadillo.isPanicking()
                && this.armadillo.onGround
                && !this.armadillo.isInWater()
                && !this.armadillo.handleLavaMovement();
        }

        @Override
        public boolean continueExecuting() {
            return this.armadillo.getDanger() > 0 && !this.armadillo.isPanicking() && this.armadillo.isScared();
        }

        @Override
        public void startExecuting() {
            this.armadillo.rollUp();
        }

        @Override
        public void resetTask() {
            if (!this.armadillo.canStayRolledUp()) this.armadillo.rollOut();
        }

        @Override
        public void updateTask() {
            if (this.nextPeek > 0) this.nextPeek--;
            EntityArmadillo.State state = this.armadillo.getState();
            if (state == EntityArmadillo.State.ROLLING
                && this.armadillo.getStateTicks() > EntityArmadillo.State.ROLLING.ticks) {
                this.armadillo.setState(EntityArmadillo.State.SCARED);
                if (this.armadillo.onGround) this.armadillo.playSound(EntityArmadillo.sound("land"), 1, 1);
                return;
            }
            int danger = this.armadillo.getDanger();
            boolean isInDanger = danger > THRESHOLD;
            if (isInDanger != this.wasInDanger) this.nextPeek = this.pickNextPeek();
            this.wasInDanger = isInDanger;
            if (state == EntityArmadillo.State.SCARED) {
                if (this.nextPeek == 0 && this.armadillo.onGround && isInDanger) {
                    this.armadillo.worldObj.setEntityState(this.armadillo, EntityArmadillo.PEEK_EVENT);
                    this.nextPeek = this.pickNextPeek();
                }
                if (danger < EntityArmadillo.State.UNROLLING.ticks) {
                    this.armadillo.playSound(EntityArmadillo.sound("unroll_start"), 1, 1);
                    this.armadillo.setState(EntityArmadillo.State.UNROLLING);
                }
            } else if (state == EntityArmadillo.State.UNROLLING && danger > EntityArmadillo.State.UNROLLING.ticks)
                this.armadillo.setState(EntityArmadillo.State.SCARED);
        }

        private int pickNextPeek() {
            return EntityArmadillo.State.SCARED.ticks + 100
                + this.armadillo.getRNG()
                    .nextInt(301);
        }
    }
}
