package com.marrybye.retromcrenewed.modules.end.dragon;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import com.marrybye.retromcrenewed.modules.potions.PotionsModule;

/** The phases of the dragon in the air, with the numbers of 26.4. */
final class FlyingPhases {

    /** The dragon comes from the other side of the podium than the player. */
    private static final double APPROACH_DISTANCE = 40;
    private static final double APPROACH_HEIGHT = 105;

    private FlyingPhases() {}

    static final class HoldingPattern extends DragonPhase {

        HoldingPattern(EntityModernDragon dragon) {
            super(dragon);
        }

        @Override
        void tickOnServer() {
            if (!this.needsTarget()) return;
            if (this.path != null && this.path.isDone() && this.startAttack()) return;
            this.continueAroundIsland(this.dragon.getFight() != null);
        }

        private boolean startAttack() {
            int crystals = this.dragon.countCrystals();
            if (this.random.nextInt(crystals + 3) == 0) {
                this.dragon.setPhase(LANDING_APPROACH);
                return true;
            }
            int podium = this.dragon.getPodiumHeight();
            EntityPlayer player = this.dragon.findPlayer(0, podium, 0, Double.MAX_VALUE, false);
            if (player == null) return false;
            double distance = player.getDistanceSq(0.5D, podium + 0.5D, 0.5D) / 512;
            if (this.random.nextInt((int) (distance + 2)) != 0 && this.random.nextInt(crystals + 2) != 0) return false;
            this.strafe(player);
            return true;
        }

        private void strafe(EntityPlayer player) {
            ((StrafePlayer) this.dragon.setPhase(STRAFE_PLAYER)).setVictim(player);
        }

        @Override
        void onCrystalDestroyed(EntityPlayer player) {
            if (player != null && EntityModernDragon.canAttack(player)) this.strafe(player);
        }
    }

    static final class StrafePlayer extends DragonPhase {

        private static final int CHARGE_TIME = 5;
        private static final double RANGE = 64;

        private int charge;
        private EntityLivingBase victim;

        StrafePlayer(EntityModernDragon dragon) {
            super(dragon);
        }

        @Override
        void begin() {
            super.begin();
            this.charge = 0;
            this.victim = null;
        }

        void setVictim(EntityLivingBase victim) {
            this.victim = victim;
            int x = MathHelper.floor_double(victim.posX);
            int z = MathHelper.floor_double(victim.posZ);
            double height = this.getHeightAbove(x - this.dragon.posX, z - this.dragon.posZ);
            int y = MathHelper.floor_double(victim.boundingBox.minY + height);
            this.startPath(
                this.dragon.findClosestPoint(),
                this.dragon.findClosestPoint(victim.posX, victim.boundingBox.minY, victim.posZ),
                new int[] { x, y, z });
            this.followPath();
        }

        @Override
        void tickOnServer() {
            if (this.victim == null) {
                this.dragon.setPhase(HOLDING_PATTERN);
                return;
            }
            if (this.path != null && this.path.isDone()) {
                double height = this
                    .getHeightAbove(this.victim.posX - this.dragon.posX, this.victim.posZ - this.dragon.posZ);
                this.target = Vec3
                    .createVectorHelper(this.victim.posX, this.victim.boundingBox.minY + height, this.victim.posZ);
            }
            if (this.needsTarget()) this.continueAroundIsland(this.dragon.countCrystals() > 0);
            if (this.victim.getDistanceSqToEntity(this.dragon) >= RANGE * RANGE
                || !this.dragon.canEntityBeSeen(this.victim)) {
                if (this.charge > 0) this.charge--;
                return;
            }
            this.charge++;
            if (this.charge < CHARGE_TIME || this.getAngleTo(this.victim.posX, this.victim.posZ) >= 10) return;
            this.shoot();
            this.charge = 0;
            if (this.path != null) this.path.finish();
            this.dragon.setPhase(HOLDING_PATTERN);
        }

        private void shoot() {
            Vec3 look = this.dragon.getDirection(0);
            double x = this.dragon.dragonPartHead.posX - look.xCoord;
            double y = this.dragon.getHeadMiddle() + 0.5D;
            double z = this.dragon.dragonPartHead.posZ - look.zCoord;
            Vec3 way = Vec3
                .createVectorHelper(
                    this.victim.posX - x,
                    this.victim.boundingBox.minY + this.victim.height / 2 - y,
                    this.victim.posZ - z)
                .normalize();
            this.dragon.worldObj.playSoundAtEntity(
                this.dragon,
                "retromcrenewed:entity.ender_dragon.shoot",
                10,
                (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1);
            this.dragon.worldObj
                .spawnEntityInWorld(new EntityDragonFireball(this.dragon.worldObj, this.dragon, x, y, z, way));
        }
    }

    static final class LandingApproach extends DragonPhase {

        LandingApproach(EntityModernDragon dragon) {
            super(dragon);
        }

        @Override
        void tickOnServer() {
            if (!this.needsTarget()) return;
            if (this.path == null || this.path.isDone()) {
                int podium = this.dragon.getPodiumHeight();
                EntityPlayer player = this.dragon.findPlayer(0, podium, 0, Double.MAX_VALUE, false);
                int to;
                if (player == null) to = this.dragon.findClosestPoint(APPROACH_DISTANCE, podium, 0);
                else {
                    Vec3 side = Vec3.createVectorHelper(player.posX, 0, player.posZ)
                        .normalize();
                    to = this.dragon.findClosestPoint(
                        -side.xCoord * APPROACH_DISTANCE,
                        APPROACH_HEIGHT,
                        -side.zCoord * APPROACH_DISTANCE);
                }
                this.startPath(this.dragon.findClosestPoint(), to, new int[] { 0, podium, 0 });
            }
            this.followPath();
            if (this.path != null && this.path.isDone()) this.dragon.setPhase(LANDING);
        }
    }

    static final class Landing extends DragonPhase {

        Landing(EntityModernDragon dragon) {
            super(dragon);
        }

        @Override
        void tickOnClient() {
            Vec3 look = this.dragon.getHeadDirection();
            for (int i = 0; i < 8; i++) {
                PotionsModule.get()
                    .showBreath(
                        this.dragon.worldObj,
                        this.dragon.dragonPartHead.posX + this.random.nextGaussian() / 2,
                        this.dragon.getHeadMiddle() + this.random.nextGaussian() / 2,
                        this.dragon.dragonPartHead.posZ + this.random.nextGaussian() / 2,
                        -look.xCoord * 0.08D + this.dragon.motionX,
                        -look.yCoord * 0.3D + this.dragon.motionY,
                        -look.zCoord * 0.08D + this.dragon.motionZ);
            }
        }

        @Override
        void tickOnServer() {
            if (this.target == null) this.target = Vec3.createVectorHelper(0.5D, this.dragon.getPodiumHeight(), 0.5D);
            if (this.dragon.getDistanceSq(this.target.xCoord, this.target.yCoord, this.target.zCoord) >= 1) return;
            ((SittingPhases.Flaming) this.dragon.getPhase(SITTING_FLAMING)).resetCount();
            this.dragon.setPhase(SITTING_SCANNING);
        }

        @Override
        float getSpeed() {
            return 1.5F;
        }

        @Override
        float getTurnSpeed() {
            float speed = this.dragon.getHorizontalSpeed() + 1;
            return Math.min(speed, 40) / speed;
        }
    }

    static final class Takeoff extends DragonPhase {

        private static final double DONE_DISTANCE = 10;

        private boolean first;

        Takeoff(EntityModernDragon dragon) {
            super(dragon);
        }

        @Override
        void begin() {
            super.begin();
            this.first = true;
        }

        @Override
        void tickOnServer() {
            if (!this.first && this.path != null) {
                if (this.dragon.getDistanceSq(0.5D, this.dragon.getPodiumHeight() + 0.5D, 0.5D)
                    >= DONE_DISTANCE * DONE_DISTANCE) this.dragon.setPhase(HOLDING_PATTERN);
                return;
            }
            this.first = false;
            Vec3 look = this.dragon.getHeadDirection();
            int to = this.dragon
                .findClosestPoint(-look.xCoord * APPROACH_DISTANCE, APPROACH_HEIGHT, -look.zCoord * APPROACH_DISTANCE);
            this.startPath(this.dragon.findClosestPoint(), putOnRing(to, this.dragon.countCrystals() > 0), null);
            this.followPath();
        }
    }

    static final class ChargingPlayer extends DragonPhase {

        private static final int TIME_AFTER = 10;

        private int timeAfter;

        ChargingPlayer(EntityModernDragon dragon) {
            super(dragon);
        }

        @Override
        void begin() {
            super.begin();
            this.timeAfter = 0;
        }

        void setTarget(EntityPlayer player) {
            this.target = Vec3.createVectorHelper(player.posX, player.boundingBox.minY, player.posZ);
        }

        @Override
        void tickOnServer() {
            if (this.target == null || this.timeAfter > 0 && this.timeAfter++ >= TIME_AFTER)
                this.dragon.setPhase(HOLDING_PATTERN);
            else if (this.needsTarget()) this.timeAfter++;
        }

        @Override
        float getSpeed() {
            return 3;
        }
    }

    /** Flies to the podium to die there. */
    static final class Dying extends DragonPhase {

        private int time;

        Dying(EntityModernDragon dragon) {
            super(dragon);
        }

        @Override
        void begin() {
            super.begin();
            this.time = 0;
        }

        @Override
        void tickOnClient() {
            if (this.time++ % 10 != 0) return;
            this.dragon.worldObj.spawnParticle(
                "hugeexplosion",
                this.dragon.posX + (this.random.nextFloat() - 0.5F) * 8,
                this.dragon.posY + 2 + (this.random.nextFloat() - 0.5F) * 4,
                this.dragon.posZ + (this.random.nextFloat() - 0.5F) * 8,
                0,
                0,
                0);
        }

        @Override
        void tickOnServer() {
            if (this.target == null) this.target = Vec3.createVectorHelper(0.5D, this.dragon.getPodiumHeight(), 0.5D);
            if (this.needsTarget()) this.dragon.die();
            else this.dragon.setHealth(1);
        }

        @Override
        float getSpeed() {
            return 3;
        }
    }
}
