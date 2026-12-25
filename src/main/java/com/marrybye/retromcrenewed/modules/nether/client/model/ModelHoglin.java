package com.marrybye.retromcrenewed.modules.nether.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.modules.nether.entity.IHeadbutting;

/** HoglinModel and BabyHoglinModel of 26.4. */
public class ModelHoglin extends ModelBase {

    private static final float HEAD_ANGLE = 0.87266463F;
    private static final float ATTACK_ANGLE = (float) -Math.PI / 9;
    private static final float EAR_ANGLE = (float) Math.PI * 2 / 9;

    private final boolean baby;
    private final ModelRenderer body;
    private final ModelRenderer head;
    private final ModelRenderer rightEar;
    private final ModelRenderer leftEar;
    private final ModelRenderer[] legs = new ModelRenderer[4];

    public ModelHoglin(boolean baby) {
        this.baby = baby;
        this.textureWidth = baby ? 64 : 128;
        this.textureHeight = 64;
        this.body = new ModelRenderer(this);
        this.head = new ModelRenderer(this);
        this.head.rotateAngleX = HEAD_ANGLE;
        if (baby) {
            this.head.setRotationPoint(0, 13, -7);
            box(this.head, 0, 0, -5, -2.2605F, -10.547F, 10, 4, 12, 0);
            box(this.head, 44, 29, -7, -4.0981F, -8.4879F, 2, 5, 2, 0);
            box(this.head, 52, 29, 5, -4.0981F, -8.4879F, 2, 5, 2, 0);
            this.body.setRotationPoint(0, 24, 0);
            box(this.body, 0, 16, -4, -14, -7, 8, 8, 14, 0.02F);
            box(this.body, 24, 39, 0, -18, -8, 0, 6, 11, 0.02F);
            this.rightEar = this.part(32, 5, -5.1F, -0.5F, -2, 6, 1, 4, -5, -1, -1.5F);
            this.leftEar = new ModelRenderer(this, 32, 0);
            this.leftEar.mirror = true;
            this.leftEar.addBox(-0.9F, -0.5F, -2, 6, 1, 4);
            this.leftEar.setRotationPoint(5, -1, -1.5F);
            this.legs[0] = this.part(0, 38, -1.5F, 0, -1.5F, 3, 6, 3, -2.5F, 18, -4.5F);
            this.legs[1] = this.part(12, 38, -1.5F, 0, -1.5F, 3, 6, 3, 2.5F, 18, -4.5F);
            this.legs[2] = this.part(0, 47, -1.5F, 0, -1.5F, 3, 6, 3, -2.5F, 18, 4.5F);
            this.legs[3] = this.part(12, 47, -1.5F, 0, -1.5F, 3, 6, 3, 2.5F, 18, 4.5F);
        } else {
            this.head.setRotationPoint(0, 2, -12);
            box(this.head, 61, 1, -7, -3, -19, 14, 6, 19, 0);
            this.head.addChild(this.part(10, 13, -1, -11, -1, 2, 11, 2, -7, 2, -12));
            this.head.addChild(this.part(1, 13, -1, -11, -1, 2, 11, 2, 7, 2, -12));
            this.body.setRotationPoint(0, 7, 0);
            box(this.body, 1, 1, -8, -7, -13, 16, 14, 26, 0);
            ModelRenderer mane = new ModelRenderer(this);
            mane.setRotationPoint(0, -14, -7);
            box(mane, 90, 33, 0, 0, -9, 0, 10, 19, 0.001F);
            this.body.addChild(mane);
            this.rightEar = this.part(1, 1, -6, -1, -2, 6, 1, 4, -6, -2, -3);
            this.leftEar = this.part(1, 6, 0, -1, -2, 6, 1, 4, 6, -2, -3);
            this.legs[0] = this.part(66, 42, -3, 0, -3, 6, 14, 6, -4, 10, -8.5F);
            this.legs[1] = this.part(41, 42, -3, 0, -3, 6, 14, 6, 4, 10, -8.5F);
            this.legs[2] = this.part(21, 45, -2.5F, 0, -2.5F, 5, 11, 5, -5, 13, 10);
            this.legs[3] = this.part(0, 45, -2.5F, 0, -2.5F, 5, 11, 5, 5, 13, 10);
        }
        this.head.addChild(this.rightEar);
        this.head.addChild(this.leftEar);
    }

    private static void box(ModelRenderer part, int u, int v, float x, float y, float z, int width, int height,
        int depth, float grow) {
        part.setTextureOffset(u, v)
            .addBox(x, y, z, width, height, depth, grow);
    }

    private ModelRenderer part(int u, int v, float x, float y, float z, int width, int height, int depth, float atX,
        float atY, float atZ) {
        ModelRenderer part = new ModelRenderer(this, u, v);
        part.addBox(x, y, z, width, height, depth);
        part.setRotationPoint(atX, atY, atZ);
        return part;
    }

    @Override
    public void render(Entity entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        float ears = this.baby ? HEAD_ANGLE : EAR_ANGLE;
        this.rightEar.rotateAngleZ = -ears - amount * MathHelper.sin(swing);
        this.leftEar.rotateAngleZ = ears + amount * MathHelper.sin(swing);
        this.head.rotateAngleY = yaw * (float) Math.PI / 180;
        float left = ((IHeadbutting) entity).getAttackAnimation() - (age - entity.ticksExisted);
        float push = 1 - Math.abs(10 - 2 * Math.max(left, 0)) / 10;
        this.head.rotateAngleX = HEAD_ANGLE + push * (ATTACK_ANGLE - HEAD_ANGLE);
        if (this.baby) this.head.rotationPointY = 13 + push * 2.5F;
        this.legs[0].rotateAngleX = this.legs[3].rotateAngleX = MathHelper.cos(swing) * 1.2F * amount;
        this.legs[1].rotateAngleX = this.legs[2].rotateAngleX = MathHelper.cos(swing + (float) Math.PI) * 1.2F * amount;
        this.head.render(scale);
        this.body.render(scale);
        for (ModelRenderer leg : this.legs) leg.render(scale);
    }
}
