package com.marrybye.retromcrenewed.modules.animals.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import com.marrybye.retromcrenewed.common.client.model.AnimatedPart;
import com.marrybye.retromcrenewed.common.client.model.Keyframes;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityRabbit;

/** AdultRabbitModel and BabyRabbitModel of 26.4. */
final class ModelRabbit extends ModelBase {

    private static final float LEAN = 0.3927F;

    private final Map<String, AnimatedPart> parts = new HashMap<>();
    private final Keyframes hop;
    private final Keyframes tilt;
    private float partialTicks;

    ModelRabbit(boolean baby) {
        this.hop = baby ? RabbitAnimations.BABY_HOP : RabbitAnimations.HOP;
        this.tilt = baby ? RabbitAnimations.BABY_TILT : RabbitAnimations.TILT;
        this.textureWidth = this.textureHeight = baby ? 32 : 64;
        if (baby) this.createBaby();
        else this.createAdult();
    }

    private void createAdult() {
        AnimatedPart body = this.part("body", null, 0, 0, 0, 23, 4, -LEAN, 0);
        body.addBox(-4, -6, -9, 8, 6, 10);
        this.part("tail", body, 20, 16, 0, -4.9916F, 0.0125F, 0, 0)
            .addBox(-2, -3.0084F, -1.0125F, 4, 4, 4);
        AnimatedPart head = this.part("head", body, 0, 16, 0, -5.2929F, -8.1213F, LEAN, 0);
        head.addBox(-2.5F, -3, -4, 5, 5, 5);
        this.part("left_ear", head, 32, 0, 1.5F, -3.7071F, -0.8787F, 0, 0)
            .addBox(-1, -4.2929F, -0.1213F, 2, 5, 1);
        this.part("right_ear", head, 26, 0, -1.5F, -3.7071F, -0.8787F, 0, 0)
            .addBox(-1, -4.2929F, -0.1213F, 2, 5, 1);
        AnimatedPart front = this.part("frontlegs", body, 0, 0, 0, -1.5349F, -6.3108F, 0, 0);
        this.part("right_front_leg", front, 36, 18, -2, 1.9239F, 0.3827F, LEAN, 0)
            .addBox(-0.9F, -1, -0.9F, 2, 4, 2);
        this.part("left_front_leg", front, 44, 18, 2, 1.9239F, 0.4827F, LEAN, 0)
            .addBox(-1, -1, -1, 2, 4, 2);
        AnimatedPart back = this.part("backlegs", null, 0, 0, 0, 23, 4, 0, 0);
        AnimatedPart right = this.part("right_hind_leg", back, 0, 0, -3, 0.5F, 0, 0, 0);
        this.part("right_haunch", right, 20, 24, 0, -0.5F, 0, 0, LEAN)
            .addBox(-1, 0, -5, 2, 1, 6);
        AnimatedPart left = this.part("left_hind_leg", back, 0, 0, 3, 0.5F, 0, 0, 0);
        this.part("left_haunch", left, 36, 24, 0, -0.5F, 0, 0, -LEAN)
            .addBox(-1, 0, -5, 2, 1, 6);
    }

    private void createBaby() {
        AnimatedPart body = this.part("body", null, 0, 0, 0, 23, 1.6F, 0, 0);
        this.part("body_r1", body, 0, 8, 0, -2, -1.6F, -0.5236F, 0)
            .addBox(-2, -2, -3, 4, 3, 6);
        AnimatedPart tail = this.part("tail", body, 0, 0, 0, -2.2F, 2, 0, 0);
        this.part("tail_r1", tail, 0, 21, -0.1F, 0, 0, -0.5236F, 0)
            .addBox(-1.4F, -2.0268F, -1.0177F, 3, 3, 3);
        AnimatedPart head = this.part("head", body, 0, 0, 0, -5, -2.6F, 0, 0);
        head.addBox(-2.5F, -3, -3, 5, 4, 4);
        this.part("right_ear", head, 18, 0, -1.5F, -3.5F, -0.5F, 0, 0)
            .addBox(-1, -3.5F, -0.5F, 2, 4, 1);
        this.part("left_ear", head, 24, 0, 1.5F, -3.5F, -0.5F, 0, 0)
            .addBox(-1, -3.5F, -0.5F, 2, 4, 1);
        AnimatedPart front = this.part("frontlegs", body, 0, 0, 0, -2.5F, -2.6F, 0, 0);
        AnimatedPart leftFront = this.part("left_front_leg", front, 0, 0, 1, 1, -0.5F, LEAN, 0);
        this.part("left_front_leg_r1", leftFront, 18, 8, 0, 1, 0, -LEAN, 0)
            .addBox(-0.5F, -1.5F, -0.5F, 1, 3, 1);
        AnimatedPart rightFront = this.part("right_front_leg", front, 0, 0, -1, 1, -0.5F, LEAN, 0);
        this.part("right_front_leg_r1", rightFront, 14, 8, 0, 1, 0, -LEAN, 0)
            .addBox(-0.5F, -1.5F, -0.5F, 1, 3, 1);
        AnimatedPart back = this.part("backlegs", null, 0, 0, 0, 23, 2, 0, 0);
        AnimatedPart left = this.part("left_hind_leg", back, 0, 0, 1.5F, 0.5F, 0.5F, 0, 3.1416F);
        this.part("left_haunch", left, 10, 17, 1, 0, 0.5F, 0, -0.7854F)
            .addBox(-2, -0.5F, 0, 2, 1, 3);
        AnimatedPart right = this.part("right_hind_leg", back, 0, 0, -1.5F, 0.5F, 0.5F, 0, 3.1416F);
        this.part("right_haunch", right, 0, 17, 0.5F, 0, -0.9F, 0, 0.7854F)
            .addBox(-2, -0.5F, 0, 2, 1, 3);
    }

    private AnimatedPart part(String name, ModelRenderer parent, int u, int v, float x, float y, float z, float angleX,
        float angleY) {
        AnimatedPart part = new AnimatedPart(this, u, v, x, y, z);
        if (parent != null) parent.addChild(part);
        this.parts.put(name, part);
        return part.rest(angleX, angleY);
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount,
        float partialTicks) {
        this.partialTicks = partialTicks;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale) {
        EntityRabbit rabbit = (EntityRabbit) entity;
        for (AnimatedPart part : this.parts.values()) part.reset();
        float tiltTime = rabbit.getTiltTime(this.partialTicks);
        float hopTime = rabbit.getHopTime(this.partialTicks);
        if (tiltTime < 0) {
            AnimatedPart head = this.parts.get("head");
            head.rotateAngleX = headPitch * (float) Math.PI / 180;
            head.rotateAngleY = headYaw * (float) Math.PI / 180;
        }
        if (hopTime >= 0) this.hop.apply(this.parts, hopTime, 1);
        if (tiltTime >= 0) this.tilt.apply(this.parts, tiltTime, 1);
        this.parts.get("body")
            .render(scale);
        this.parts.get("backlegs")
            .render(scale);
    }
}
