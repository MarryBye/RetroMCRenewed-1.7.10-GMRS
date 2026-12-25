package com.marrybye.retromcrenewed.modules.nether.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

import com.marrybye.retromcrenewed.modules.nether.entity.EntityHappyGhast;

/** HappyGhastHarnessModel: the goggles are down while somebody rides. */
public class ModelHarness extends ModelBase {

    private final ModelRenderer harness;
    private final ModelRenderer goggles;

    public ModelHarness() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.harness = new ModelRenderer(this, 0, 0);
        this.harness.addBox(-8, -16, -8, 16, 16, 16);
        this.harness.setRotationPoint(0, 24, 0);
        this.goggles = new ModelRenderer(this, 0, 32);
        this.goggles.addBox(-8, -2.5F, -2.5F, 16, 5, 5, 0.15F);
        this.goggles.setRotationPoint(0, 14, -5.5F);
    }

    @Override
    public void render(Entity entity, float swing, float amount, float age, float yaw, float pitch, float scale) {
        boolean ridden = ((EntityHappyGhast) entity).isRidden();
        this.goggles.rotateAngleX = ridden ? 0 : -0.7854F;
        this.goggles.rotationPointY = ridden ? 14 : 9;
        this.harness.render(scale);
        this.goggles.render(scale);
    }
}
