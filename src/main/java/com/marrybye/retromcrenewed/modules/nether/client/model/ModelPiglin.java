package com.marrybye.retromcrenewed.modules.nether.client.model;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** AdultPiglinModel of 26.4; piglins, brutes and the undead ones only differ in their texture and pose. */
public class ModelPiglin extends ModelBiped {

    private static final float SLEEVE = 0.25F;

    protected ModelRenderer rightEar;
    protected ModelRenderer leftEar;
    /** Of the ears at rest. */
    protected float earAngle = (float) Math.PI / 6;

    public ModelPiglin() {
        super(0, 0, 64, 64);
        this.bipedHead = new ModelRenderer(this, 0, 0);
        this.bipedHead.addBox(-5, -8, -4, 10, 8, 8);
        this.bipedHead.setTextureOffset(31, 1)
            .addBox(-2, -4, -5, 4, 4, 1);
        this.bipedHead.setTextureOffset(2, 4)
            .addBox(2, -2, -5, 1, 2, 1);
        this.bipedHead.setTextureOffset(2, 0)
            .addBox(-3, -2, -5, 1, 2, 1);
        this.leftEar = new ModelRenderer(this, 51, 6);
        this.leftEar.addBox(0, 0, -2, 1, 5, 4);
        this.leftEar.setRotationPoint(4.5F, -6, 0);
        this.rightEar = new ModelRenderer(this, 39, 6);
        this.rightEar.addBox(-1, 0, -2, 1, 5, 4);
        this.rightEar.setRotationPoint(-4.5F, -6, 0);
        this.bipedHead.addChild(this.leftEar);
        this.bipedHead.addChild(this.rightEar);
        this.bipedHeadwear = new ModelRenderer(this);

        this.bipedBody = this.part(16, 16, -4, 0, -2, 8, 12, 4, 16, 32);
        this.bipedRightArm = this.part(40, 16, -3, -2, -2, 4, 12, 4, 40, 32);
        this.bipedRightArm.setRotationPoint(-5, 2, 0);
        this.bipedLeftArm = this.part(32, 48, -1, -2, -2, 4, 12, 4, 48, 48);
        this.bipedLeftArm.setRotationPoint(5, 2, 0);
        this.bipedRightLeg = this.part(0, 16, -2, 0, -2, 4, 12, 4, 0, 32);
        this.bipedRightLeg.setRotationPoint(-1.9F, 12, 0);
        this.bipedLeftLeg = this.part(16, 48, -2, 0, -2, 4, 12, 4, 0, 48);
        this.bipedLeftLeg.setRotationPoint(1.9F, 12, 0);
    }

    private ModelRenderer part(int u, int v, int x, int y, int z, int width, int height, int depth, int overU,
        int overV) {
        ModelRenderer part = new ModelRenderer(this, u, v);
        part.addBox(x, y, z, width, height, depth);
        part.setTextureOffset(overU, overV)
            .addBox(x, y, z, width, height, depth, SLEEVE);
        return part;
    }

    @Override
    public void setRotationAngles(float swing, float amount, float age, float yaw, float pitch, float scale,
        Entity entity) {
        super.setRotationAngles(swing, amount, age, yaw, pitch, scale, entity);
        float frequency = age * 0.1F + swing * 0.5F;
        float amplitude = 0.08F + amount * 0.4F;
        this.leftEar.rotateAngleZ = -this.earAngle - (float) Math.cos(frequency * 1.2F) * amplitude;
        this.rightEar.rotateAngleZ = this.earAngle + (float) Math.cos(frequency) * amplitude;
        PiglinPose.apply(this, entity, age);
        PiglinPose.moveEars(this.rightEar, this.leftEar, entity, age);
    }
}
