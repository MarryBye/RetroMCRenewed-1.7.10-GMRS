package com.marrybye.retromcrenewed.modules.nether.client.model;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** BabyPiglinModel of 26.4. It is as small as its parts and is not scaled. */
public class ModelBabyPiglin extends ModelPiglin {

    public ModelBabyPiglin() {
        this.earAngle = (float) Math.toRadians(5);
        this.bipedHead = new ModelRenderer(this, 21, 30);
        this.bipedHead.addBox(-1.5F, -3, -4.5F, 3, 3, 1);
        this.bipedHead.setTextureOffset(0, 0)
            .addBox(-4.5F, -6, -3.5F, 9, 6, 7);
        this.leftEar = this.ear(4.2F, 1, -0.6109F, 0, 21);
        this.rightEar = this.ear(-4.2F, -1, 0.6109F, 18, 13);
        this.bipedBody = this.part(0, 13, -3, -3, -1, 6, 5, 3);
        this.bipedLeftArm = this.part(28, 13, -1, 0, -1.5F, 2, 5, 3);
        this.bipedRightArm = this.part(10, 30, -1, 0, -1.5F, 2, 5, 3);
        this.bipedRightLeg = this.part(22, 23, -1.5F, 0, -1.5F, 3, 4, 3);
        this.bipedLeftLeg = this.part(10, 23, -1.5F, 0, -1.5F, 3, 4, 3);
    }

    private ModelRenderer part(int u, int v, float x, float y, float z, int width, int height, int depth) {
        ModelRenderer part = new ModelRenderer(this, u, v);
        part.addBox(x, y, z, width, height, depth);
        return part;
    }

    private ModelRenderer ear(float x, float offset, float angle, int u, int v) {
        ModelRenderer ear = new ModelRenderer(this);
        ear.setRotationPoint(x, -4, 0);
        ModelRenderer flap = this.part(u, v, -0.5F, -3, -2, 1, 6, 4);
        flap.setRotationPoint(offset, 1.75F, 0);
        flap.rotateAngleZ = angle;
        ear.addChild(flap);
        this.bipedHead.addChild(ear);
        return ear;
    }

    @Override
    public void render(Entity entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        this.isChild = false;
        super.render(entity, swing, amount, age, yaw, pitch, scale);
        this.isChild = true;
    }

    /** The places of the grown up model are set in every frame, so the own ones follow. */
    @Override
    public void setRotationAngles(float swing, float amount, float age, float yaw, float pitch, float scale,
        Entity entity) {
        super.setRotationAngles(swing, amount, age, yaw, pitch, scale, entity);
        this.bipedHead.rotationPointY += 15;
        this.bipedBody.setRotationPoint(0, 18, -0.5F);
        this.bipedRightArm.setRotationPoint(-4, 15, 0);
        this.bipedLeftArm.setRotationPoint(4, 15, 0);
        this.bipedRightLeg.setRotationPoint(-1.5F, 20, 0);
        this.bipedLeftLeg.setRotationPoint(1.5F, 20, 0);
    }
}
