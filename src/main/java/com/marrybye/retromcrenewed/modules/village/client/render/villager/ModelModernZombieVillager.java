package com.marrybye.retromcrenewed.modules.village.client.render.villager;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelZombieVillager;

/** The zombie villager of 26.4 ({@code ZombieVillagerModel.createBodyLayer}) with its hat and the long jacket. */
public class ModelModernZombieVillager extends ModelZombieVillager {

    private final ModelRenderer hat;

    public ModelModernZombieVillager() {
        super(0.0F, 0.0F, false);
        this.bipedHead = new ModelRenderer(this, 0, 0);
        this.bipedHead.addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8);
        this.bipedHead.setTextureOffset(24, 0)
            .addBox(-1.0F, -3.0F, -6.0F, 2, 4, 2);
        this.hat = new ModelRenderer(this, 32, 0);
        this.hat.addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, 0.5F);
        ModelRenderer rim = new ModelRenderer(this, 30, 47);
        rim.addBox(-8.0F, -8.0F, -6.0F, 16, 16, 1);
        rim.rotateAngleX = (float) (-Math.PI / 2.0D);
        this.hat.addChild(rim);
        this.bipedHead.addChild(this.hat);
        this.bipedHeadwear.showModel = false;

        this.bipedBody = new ModelRenderer(this, 16, 20);
        this.bipedBody.addBox(-4.0F, 0.0F, -3.0F, 8, 12, 6);
        this.bipedBody.setTextureOffset(0, 38)
            .addBox(-4.0F, 0.0F, -3.0F, 8, 20, 6, 0.05F);

        this.bipedRightArm = new ModelRenderer(this, 44, 22);
        this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4);
        this.bipedRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
        this.bipedLeftArm = new ModelRenderer(this, 44, 22);
        this.bipedLeftArm.mirror = true;
        this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4);
        this.bipedLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
        this.bipedRightLeg = new ModelRenderer(this, 0, 22);
        this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4);
        this.bipedRightLeg.setRotationPoint(-2.0F, 12.0F, 0.0F);
        this.bipedLeftLeg = new ModelRenderer(this, 0, 22);
        this.bipedLeftLeg.mirror = true;
        this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4);
        this.bipedLeftLeg.setRotationPoint(2.0F, 12.0F, 0.0F);
    }

    public void setHatVisible(boolean visible) {
        this.hat.showModel = visible;
    }
}
