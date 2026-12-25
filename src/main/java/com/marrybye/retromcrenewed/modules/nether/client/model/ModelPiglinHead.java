package com.marrybye.retromcrenewed.modules.nether.client.model;

import net.minecraft.util.MathHelper;

/** PiglinHeadModel of 26.4: the head alone, whose ears can flap. */
public final class ModelPiglinHead extends ModelPiglin {

    public void render(float animation, float pixel) {
        float time = animation * (float) Math.PI * 0.2F;
        this.leftEar.rotateAngleZ = -(MathHelper.cos(time * 1.2F) + 2.5F) * 0.2F;
        this.rightEar.rotateAngleZ = (MathHelper.cos(time) + 2.5F) * 0.2F;
        this.bipedHead.render(pixel);
    }
}
