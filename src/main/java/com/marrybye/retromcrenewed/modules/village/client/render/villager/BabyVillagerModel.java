package com.marrybye.retromcrenewed.modules.village.client.render.villager;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.AnimatedPart;
import com.marrybye.retromcrenewed.common.client.model.PartModel;

/** {@code BabyVillagerModel} of 26.4, also for the clothes. */
class BabyVillagerModel extends PartModel {

    private final AnimatedPart head = part("head");
    private final AnimatedPart rightLeg = part("right_leg");
    private final AnimatedPart leftLeg = part("left_leg");

    BabyVillagerModel() {
        super("villager_baby");
    }

    void setHeadVisible(boolean visible) {
        this.head.showModel = visible;
    }

    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        this.head.rotateAngleX = pitch;
        this.head.rotateAngleY = yaw;
        this.rightLeg.rotateAngleX = MathHelper.cos(swing * 0.6662F) * 0.7F * amount;
        this.leftLeg.rotateAngleX = MathHelper.cos(swing * 0.6662F + (float) Math.PI) * 0.7F * amount;
    }
}
