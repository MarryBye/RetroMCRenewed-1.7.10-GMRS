package com.marrybye.retromcrenewed.modules.village.ai;

import net.minecraft.entity.ai.EntityAIAttackOnCollide;

import com.marrybye.retromcrenewed.modules.village.entity.EntityRaider;

/** Melee attack that also shows the raider as aggressive. */
public class EntityAIRaiderMelee extends EntityAIAttackOnCollide {

    private final EntityRaider raider;

    public EntityAIRaiderMelee(EntityRaider raider, double speed, boolean longMemory) {
        super(raider, speed, longMemory);
        this.raider = raider;
    }

    @Override
    public void startExecuting() {
        super.startExecuting();
        this.raider.setAggressive(true);
    }

    @Override
    public void resetTask() {
        super.resetTask();
        this.raider.setAggressive(false);
    }
}
