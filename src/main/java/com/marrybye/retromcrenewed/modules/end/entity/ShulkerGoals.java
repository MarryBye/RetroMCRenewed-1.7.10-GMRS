package com.marrybye.retromcrenewed.modules.end.entity;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumDifficulty;
import net.minecraftforge.common.util.ForgeDirection;

/** The goals of Shulker of 26.4. */
final class ShulkerGoals {

    private static final int MOVE_AND_LOOK = 3;

    private ShulkerGoals() {}

    private static boolean isPeaceful(EntityShulker shulker) {
        return shulker.worldObj.difficultySetting == EnumDifficulty.PEACEFUL;
    }

    static final class Shoot extends EntityAIBase {

        private static final double RANGE = 20;
        private final EntityShulker shulker;
        private int attackTime;

        Shoot(EntityShulker shulker) {
            this.shulker = shulker;
            this.setMutexBits(MOVE_AND_LOOK);
        }

        @Override
        public boolean shouldExecute() {
            EntityLivingBase target = this.shulker.getAttackTarget();
            return target != null && target.isEntityAlive() && !isPeaceful(this.shulker);
        }

        @Override
        public void startExecuting() {
            this.attackTime = 20;
            this.shulker.setPeek(EntityShulker.OPEN);
        }

        @Override
        public void resetTask() {
            this.shulker.setPeek(0);
        }

        @Override
        public void updateTask() {
            this.attackTime--;
            EntityLivingBase target = this.shulker.getAttackTarget();
            if (target == null) return;
            this.shulker.getLookHelper()
                .setLookPositionWithEntity(target, 180, 180);
            if (this.shulker.getDistanceSqToEntity(target) >= RANGE * RANGE) {
                this.shulker.setAttackTarget(null);
                return;
            }
            if (this.attackTime > 0) return;
            this.attackTime = 20 + this.shulker.getRNG()
                .nextInt(10) * 10;
            this.shulker.worldObj.spawnEntityInWorld(new EntityShulkerBullet(this.shulker, target));
            float pitch = (this.shulker.getRNG()
                .nextFloat()
                - this.shulker.getRNG()
                    .nextFloat())
                * 0.2F + 1;
            this.shulker.playSound("retromcrenewed:entity.shulker.shoot", 2, pitch);
        }
    }

    static final class Peek extends EntityAIBase {

        private final EntityShulker shulker;
        private int time;

        Peek(EntityShulker shulker) {
            this.shulker = shulker;
        }

        @Override
        public boolean shouldExecute() {
            return this.shulker.getAttackTarget() == null && this.shulker.getRNG()
                .nextInt(40) == 0 && this.shulker.canStay();
        }

        @Override
        public boolean continueExecuting() {
            return this.shulker.getAttackTarget() == null && this.time > 0;
        }

        @Override
        public void startExecuting() {
            this.time = 20 * (1 + this.shulker.getRNG()
                .nextInt(3));
            this.shulker.setPeek(EntityShulker.PEEK);
        }

        @Override
        public void resetTask() {
            if (this.shulker.getAttackTarget() == null) this.shulker.setPeek(0);
        }

        @Override
        public void updateTask() {
            this.time--;
        }
    }

    /** The nearest victim beside the shell; it does not look far to where the lid opens. */
    private abstract static class Find extends EntityAITarget {

        private static final double DEPTH = 4;
        private static final int INTERVAL = 10;
        protected final EntityShulker shulker;
        private final Class<?> type;
        private EntityLivingBase found;

        private Find(EntityShulker shulker, Class<?> type) {
            super(shulker, true);
            this.shulker = shulker;
            this.type = type;
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            if (this.shulker.getRNG()
                .nextInt(INTERVAL) != 0) return false;
            double range = this.getTargetDistance();
            ForgeDirection face = this.shulker.getAttachFace();
            AxisAlignedBB box = this.shulker.boundingBox.expand(
                face.offsetX != 0 ? DEPTH : range,
                face.offsetY != 0 ? DEPTH : range,
                face.offsetZ != 0 ? DEPTH : range);
            List<?> near = this.shulker.worldObj.getEntitiesWithinAABB(this.type, box);
            this.found = null;
            double best = range * range;
            for (Object object : near) {
                if (!(object instanceof EntityLivingBase living)) continue;
                double distance = this.shulker.getDistanceSqToEntity(living);
                if (distance >= best || !this.isSuitableTarget(living, false)) continue;
                best = distance;
                this.found = living;
            }
            return this.found != null;
        }

        @Override
        public void startExecuting() {
            this.shulker.setAttackTarget(this.found);
            super.startExecuting();
        }
    }

    static final class FindPlayer extends Find {

        FindPlayer(EntityShulker shulker) {
            super(shulker, EntityPlayer.class);
        }

        @Override
        public boolean shouldExecute() {
            return !isPeaceful(this.shulker) && super.shouldExecute();
        }
    }

    /** In a team it fights the monsters of other teams. */
    static final class Defend extends Find {

        Defend(EntityShulker shulker) {
            super(shulker, IMob.class);
        }

        @Override
        public boolean shouldExecute() {
            return this.shulker.getTeam() != null && super.shouldExecute();
        }

        @Override
        protected boolean isSuitableTarget(EntityLivingBase target, boolean creative) {
            return !this.shulker.isOnSameTeam(target) && super.isSuitableTarget(target, creative);
        }
    }
}
