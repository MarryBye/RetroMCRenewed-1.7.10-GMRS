package com.marrybye.retromcrenewed.modules.end.dragon;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.potions.PotionsModule;
import com.marrybye.retromcrenewed.modules.potions.entity.EntityAreaEffectCloud;

/** The phases of the dragon on the podium, with the numbers of 26.4. */
final class SittingPhases {

    private SittingPhases() {}

    private abstract static class Sitting extends DragonPhase {

        Sitting(EntityModernDragon dragon) {
            super(dragon);
        }

        @Override
        boolean isSitting() {
            return true;
        }

        /** Whatever is shot at the sitting dragon burns. */
        @Override
        float reduceDamage(DamageSource source, float damage) {
            if (!source.isProjectile()) return damage;
            Entity projectile = source.getSourceOfDamage();
            if (projectile != null) projectile.setFire(1);
            return 0;
        }
    }

    static final class Scanning extends Sitting {

        private static final int ATTACK_AFTER = 25;
        private static final int LEAVE_AFTER = 100;
        private static final double ATTACK_RANGE = 20;
        private static final double ATTACK_HEIGHT = 10;
        private static final double CHARGE_RANGE = 150;

        private int time;

        Scanning(EntityModernDragon dragon) {
            super(dragon);
        }

        @Override
        void begin() {
            this.time = 0;
        }

        @Override
        void tickOnServer() {
            this.time++;
            EntityPlayer player = this.findPlayer(ATTACK_RANGE);
            if (player != null && Math.abs(player.boundingBox.minY - this.dragon.posY) <= ATTACK_HEIGHT) {
                if (this.time > ATTACK_AFTER) this.dragon.setPhase(SITTING_ATTACKING);
                else if (this.getAngleTo(player.posX, player.posZ) > 10) this.turnTo(player);
            } else if (this.time >= LEAVE_AFTER) {
                player = this.findPlayer(CHARGE_RANGE);
                this.dragon.setPhase(TAKEOFF);
                if (player != null) {
                    ((FlyingPhases.ChargingPlayer) this.dragon.setPhase(CHARGING_PLAYER)).setTarget(player);
                }
            }
        }

        private EntityPlayer findPlayer(double range) {
            return this.dragon.findPlayer(this.dragon.posX, this.dragon.posY, this.dragon.posZ, range, true);
        }

        private void turnTo(EntityPlayer player) {
            double x = player.posX - this.dragon.dragonPartHead.posX;
            double z = player.posZ - this.dragon.dragonPartHead.posZ;
            float turn = MathHelper
                .wrapAngleTo180_float(180 - (float) Math.toDegrees(Math.atan2(x, z)) - this.dragon.rotationYaw);
            float distance = MathHelper.sqrt_double(x * x + z * z) + 1;
            this.dragon.turn = this.dragon.turn * 0.8F
                + MathHelper.clamp_float(turn, -100, 100) * (0.7F / Math.min(distance, 40) / distance);
            this.dragon.rotationYaw += this.dragon.turn;
        }
    }

    /** Roars before the breath. */
    static final class Attacking extends Sitting {

        private static final int DURATION = 40;

        private int time;

        Attacking(EntityModernDragon dragon) {
            super(dragon);
        }

        @Override
        void begin() {
            this.time = 0;
        }

        @Override
        void tickOnClient() {
            this.dragon.growl();
        }

        @Override
        void tickOnServer() {
            if (this.time++ >= DURATION) this.dragon.setPhase(SITTING_FLAMING);
        }
    }

    static final class Flaming extends Sitting {

        private static final int DURATION = 200;
        private static final int WARM_UP = 10;
        private static final int MAX_COUNT = 4;
        private static final float RADIUS = 5;

        private int time;
        private int count;
        private EntityAreaEffectCloud cloud;

        Flaming(EntityModernDragon dragon) {
            super(dragon);
        }

        void resetCount() {
            this.count = 0;
        }

        @Override
        void begin() {
            this.time = 0;
            this.count++;
        }

        @Override
        void end() {
            if (this.cloud != null) this.cloud.setDead();
            this.cloud = null;
        }

        @Override
        void tickOnClient() {
            this.time++;
            if (this.time % 2 != 0 || this.time >= WARM_UP) return;
            Vec3 look = this.dragon.getHeadDirection();
            for (int i = 0; i < 8; i++) {
                double x = this.dragon.dragonPartHead.posX + this.random.nextGaussian() / 2;
                double y = this.dragon.getHeadMiddle() + this.random.nextGaussian() / 2;
                double z = this.dragon.dragonPartHead.posZ + this.random.nextGaussian() / 2;
                for (int speed = 0; speed < 6; speed++) {
                    PotionsModule.get()
                        .showBreath(
                            this.dragon.worldObj,
                            x,
                            y,
                            z,
                            -look.xCoord * 0.08D * speed,
                            -look.yCoord * 0.6D,
                            -look.zCoord * 0.08D * speed);
                }
            }
        }

        @Override
        void tickOnServer() {
            this.time++;
            if (this.time >= DURATION) this.dragon.setPhase(this.count >= MAX_COUNT ? TAKEOFF : SITTING_SCANNING);
            else if (this.time == WARM_UP) this.breathe();
        }

        private void breathe() {
            World world = this.dragon.worldObj;
            Entity head = this.dragon.dragonPartHead;
            Vec3 look = Vec3.createVectorHelper(head.posX - this.dragon.posX, 0, head.posZ - this.dragon.posZ)
                .normalize();
            double x = head.posX + look.xCoord * RADIUS / 2;
            double z = head.posZ + look.zCoord * RADIUS / 2;
            int blockX = MathHelper.floor_double(x);
            int blockZ = MathHelper.floor_double(z);
            int top = MathHelper.floor_double(this.dragon.getHeadMiddle());
            int y = top;
            while (y >= 0 && world.isAirBlock(blockX, y, blockZ)) y--;
            this.cloud = new EntityAreaEffectCloud(world);
            this.cloud.setPosition(x, (y < 0 ? top : y) + 1, z);
            this.cloud.setOwner(this.dragon);
            this.cloud.setRadius(RADIUS);
            this.cloud.setDuration(DURATION);
            this.cloud.setColor(EntityAreaEffectCloud.DRAGON_BREATH);
            this.cloud.addEffect(new PotionEffect(Potion.harm.id, 1, 0));
            world.spawnEntityInWorld(this.cloud);
        }
    }

    /** A dragon that does not belong to the fight stays where it is. */
    static final class Hovering extends Sitting {

        Hovering(EntityModernDragon dragon) {
            super(dragon);
        }

        @Override
        void tickOnServer() {
            if (this.target == null)
                this.target = Vec3.createVectorHelper(this.dragon.posX, this.dragon.posY, this.dragon.posZ);
        }

        @Override
        float getSpeed() {
            return 1;
        }
    }
}
