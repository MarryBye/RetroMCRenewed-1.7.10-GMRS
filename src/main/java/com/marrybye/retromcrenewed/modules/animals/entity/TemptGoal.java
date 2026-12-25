package com.marrybye.retromcrenewed.modules.animals.entity;

import java.util.function.Predicate;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.entity.Offhand;

/** TemptGoal of 26.4: follows food in either hand. That of 1.7.10 knows a single item and only the main hand. */
class TemptGoal extends EntityAIBase {

    private static final double RANGE = 10;
    private static final double CLOSE = 2.5D;
    private static final int REST = 100;

    private final EntityCreature mob;
    private final double speed;
    private final Predicate<ItemStack> food;
    private EntityPlayer player;
    private int rest;

    TemptGoal(EntityCreature mob, double speed, Predicate<ItemStack> food) {
        this.mob = mob;
        this.speed = speed;
        this.food = food;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        if (this.rest > 0) {
            this.rest--;
            return false;
        }
        this.player = this.mob.worldObj.getClosestPlayerToEntity(this.mob, RANGE);
        return this.player != null
            && (this.food.test(this.player.getHeldItem()) || this.food.test(Offhand.getItem(this.player)));
    }

    @Override
    public void resetTask() {
        this.player = null;
        this.mob.getNavigator()
            .clearPathEntity();
        this.rest = REST;
    }

    @Override
    public void updateTask() {
        this.mob.getLookHelper()
            .setLookPositionWithEntity(this.player, 50, this.mob.getVerticalFaceSpeed());
        if (this.mob.getDistanceSqToEntity(this.player) < CLOSE * CLOSE) this.mob.getNavigator()
            .clearPathEntity();
        else this.mob.getNavigator()
            .tryMoveToEntityLiving(this.player, this.speed);
    }
}
