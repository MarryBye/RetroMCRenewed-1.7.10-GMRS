package com.marrybye.retromcrenewed.modules.village.entity;

import java.util.Random;
import java.util.function.BooleanSupplier;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;

/** Goals of 26.4 for the wandering trader. */
final class TraderGoals {

    /** A potion of invisibility, for 3 minutes. */
    static final int INVISIBILITY = 8206;

    private TraderGoals() {}

    /** UseItemGoal: takes something in its hand and drinks it. */
    static final class UseItem extends EntityAIBase {

        private static final int DRINK_TICKS = 32;

        private final EntityWanderingTrader trader;
        private final ItemStack item;
        private final String sound;
        private final BooleanSupplier condition;
        private int ticks;

        UseItem(EntityWanderingTrader trader, ItemStack item, String sound, BooleanSupplier condition) {
            this.trader = trader;
            this.item = item;
            this.sound = sound;
            this.condition = condition;
        }

        @Override
        public boolean shouldExecute() {
            return this.condition.getAsBoolean();
        }

        @Override
        public boolean continueExecuting() {
            return this.ticks < DRINK_TICKS;
        }

        @Override
        public void startExecuting() {
            this.ticks = 0;
            this.trader.setCurrentItemOrArmor(0, this.item.copy());
        }

        @Override
        public void updateTask() {
            this.ticks++;
            Random random = this.trader.getRNG();
            boolean isMilk = this.item.getItem() == Items.milk_bucket;
            if (this.ticks > 7 && this.ticks % 4 == 0) this.trader.playSound(
                EntityWanderingTrader.sound(isMilk ? "drink_milk" : "drink_potion"),
                0.5F,
                random.nextFloat() * 0.1F + 0.9F);
            if (this.ticks < DRINK_TICKS) return;
            if (isMilk) this.trader.clearActivePotions();
            else for (Object effect : Items.potionitem.getEffects(this.item))
                this.trader.addPotionEffect(new PotionEffect((PotionEffect) effect));
        }

        @Override
        public void resetTask() {
            this.trader.setCurrentItemOrArmor(0, null);
            this.trader.playSound(
                this.sound,
                1,
                this.trader.getRNG()
                    .nextFloat() * 0.2F + 0.9F);
        }
    }

    /** TradeWithPlayerGoal: stands still while somebody trades. */
    static final class Trade extends EntityAIBase {

        private final EntityWanderingTrader trader;

        Trade(EntityWanderingTrader trader) {
            this.trader = trader;
            this.setMutexBits(5);
        }

        @Override
        public boolean shouldExecute() {
            EntityPlayer customer = this.trader.getCustomer();
            return customer != null && this.trader.isEntityAlive()
                && !this.trader.isInWater()
                && this.trader.onGround
                && !this.trader.velocityChanged
                && this.trader.getDistanceSqToEntity(customer) <= 16;
        }

        @Override
        public void startExecuting() {
            this.trader.getNavigator()
                .clearPathEntity();
        }

        @Override
        public void resetTask() {
            this.trader.setCustomer(null);
        }
    }

    static final class LookAtCustomer extends EntityAIWatchClosest {

        private final EntityWanderingTrader trader;

        LookAtCustomer(EntityWanderingTrader trader) {
            super(trader, EntityPlayer.class, 8);
            this.trader = trader;
        }

        @Override
        public boolean shouldExecute() {
            this.closestEntity = this.trader.getCustomer();
            return this.closestEntity != null;
        }
    }

    /** Walks to the village or the player it came for. */
    static final class WanderToPosition extends EntityAIBase {

        private static final double STOP_DISTANCE = 2;
        private static final double STEP = 10;

        private final EntityWanderingTrader trader;
        private final double speed;

        WanderToPosition(EntityWanderingTrader trader, double speed) {
            this.trader = trader;
            this.speed = speed;
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            return this.trader.getTarget() != null && this.getDistance() > STOP_DISTANCE;
        }

        private double getDistance() {
            ChunkCoordinates target = this.trader.getTarget();
            return this.trader.getDistance(target.posX + 0.5D, target.posY + 0.5D, target.posZ + 0.5D);
        }

        @Override
        public void updateTask() {
            if (!this.trader.getNavigator()
                .noPath()) return;
            ChunkCoordinates target = this.trader.getTarget();
            double x = target.posX;
            double y = target.posY;
            double z = target.posZ;
            if (this.getDistance() > STEP) {
                Vec3 way = Vec3.createVectorHelper(x - this.trader.posX, y - this.trader.posY, z - this.trader.posZ)
                    .normalize();
                x = this.trader.posX + way.xCoord * STEP;
                y = this.trader.posY + way.yCoord * STEP;
                z = this.trader.posZ + way.zCoord * STEP;
            }
            this.trader.getNavigator()
                .tryMoveToXYZ(x, y, z, this.speed);
        }

        @Override
        public void resetTask() {
            this.trader.forgetTarget();
            this.trader.getNavigator()
                .clearPathEntity();
        }
    }
}
