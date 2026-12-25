package com.marrybye.retromcrenewed.modules.mobs.client.model;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntitySheep;

/** {@code SheepModel} of 26.4, also for the wool. */
public class SheepModel extends QuadrupedModel {

    public SheepModel(String name) {
        super(name);
    }

    /** The head goes down to the grass and chews. */
    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        super.pose(entity, swing, amount, age, yaw, pitch);
        EntitySheep sheep = (EntitySheep) entity;
        this.head.rotationPointY += sheep.func_70894_j(getPartialTicks()) * (sheep.isChild() ? 4.5F : 9.0F);
        this.head.rotateAngleX = sheep.func_70890_k(getPartialTicks());
    }
}
