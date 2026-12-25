package com.marrybye.retromcrenewed.modules.animals.entity;

import java.util.function.Predicate;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.animals.Temptation;

/** TemptGoal of 26.4: follows food in either hand. That of 1.7.10 knows a single item and only the main hand. */
public class TemptGoal extends EntityAIBase {

    private static final double CLOSE = 2.5D;

    private final EntityCreature mob;
    private final double speed;
    private final Predicate<ItemStack> food;
    private final double close;
    private final Temptation way = new Temptation();
    private EntityPlayer player;
    private int rest;

    public TemptGoal(EntityCreature mob, double speed, Predicate<ItemStack> food) {
        this(mob, speed, food, CLOSE);
    }

    /** @param close so near the mob comes */
    TemptGoal(EntityCreature mob, double speed, Predicate<ItemStack> food, double close) {
        this.close = close;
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
        this.player = Temptation.findPlayer(this.mob, this.food);
        return this.player != null;
    }

    @Override
    public void resetTask() {
        this.player = null;
        this.mob.getNavigator()
            .clearPathEntity();
        this.rest = Temptation.REST;
    }

    @Override
    public void updateTask() {
        this.mob.getLookHelper()
            .setLookPositionWithEntity(this.player, 50, this.mob.getVerticalFaceSpeed());
        if (this.mob.getDistanceSqToEntity(this.player) < this.close * this.close) this.mob.getNavigator()
            .clearPathEntity();
        else this.way.follow(this.mob, this.player, this.speed);
    }
}
