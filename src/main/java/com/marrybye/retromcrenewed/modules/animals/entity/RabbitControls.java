package com.marrybye.retromcrenewed.modules.animals.entity;

import net.minecraft.entity.ai.EntityJumpHelper;
import net.minecraft.entity.ai.EntityMoveHelper;

/** RabbitMoveControl and RabbitJumpControl of 26.4: a rabbit only moves while it is in the air. */
final class RabbitControls {

    private static final double SWIM_SPEED = 1.5D;

    private RabbitControls() {}

    static final class Move extends EntityMoveHelper {

        private final EntityRabbit rabbit;
        private double x;
        private double y;
        private double z;
        private double nextJumpSpeed;

        Move(EntityRabbit rabbit) {
            super(rabbit);
            this.rabbit = rabbit;
        }

        double getX() {
            return this.x;
        }

        double getY() {
            return this.y;
        }

        double getZ() {
            return this.z;
        }

        void setSpeed(double speed) {
            this.setMoveTo(this.x, this.y, this.z, speed);
        }

        @Override
        public void setMoveTo(double x, double y, double z, double speed) {
            if (this.rabbit.isInWater()) speed = SWIM_SPEED;
            this.x = x;
            this.y = y;
            this.z = z;
            super.setMoveTo(x, y, z, speed);
            if (speed > 0) this.nextJumpSpeed = speed;
        }

        @Override
        public void onUpdateMoveHelper() {
            if (this.rabbit.onGround && !this.rabbit.isInJump() && !this.rabbit.jumpControl.isWanted())
                this.rabbit.setSpeed(0);
            else if (this.isUpdating()) this.rabbit.setSpeed(this.nextJumpSpeed);
            super.onUpdateMoveHelper();
        }
    }

    static final class Jump extends EntityJumpHelper {

        private final EntityRabbit rabbit;
        private boolean wanted;
        private boolean allowed;

        Jump(EntityRabbit rabbit) {
            super(rabbit);
            this.rabbit = rabbit;
        }

        boolean isWanted() {
            return this.wanted;
        }

        boolean isAllowed() {
            return this.allowed;
        }

        void setAllowed(boolean allowed) {
            this.allowed = allowed;
        }

        @Override
        public void setJumping() {
            this.wanted = true;
        }

        /** Landing ends the jump, not this. */
        @Override
        public void doJump() {
            if (!this.wanted) return;
            this.rabbit.startJumping();
            this.wanted = false;
        }
    }
}
