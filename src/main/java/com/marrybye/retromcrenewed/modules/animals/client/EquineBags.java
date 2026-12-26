package com.marrybye.retromcrenewed.modules.animals.client;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;

import com.marrybye.retromcrenewed.common.client.model.PartModel;

/** Saddlebags, which follow the body of AbstractEquineModel when the horse rears. */
final class EquineBags extends PartModel {

    EquineBags() {
        super("horse_saddlebags");
    }

    @Override
    protected void pose(EntityLivingBase entity, float swing, float amount, float age, float yaw, float pitch) {
        this.part("body").rotateAngleX = ((EntityHorse) entity).getRearingAmount(getPartialTicks()) * (float) -Math.PI
            / 4;
    }
}
