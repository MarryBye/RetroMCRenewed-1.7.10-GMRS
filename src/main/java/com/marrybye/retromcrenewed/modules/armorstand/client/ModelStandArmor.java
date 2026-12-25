package com.marrybye.retromcrenewed.modules.armorstand.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

import com.marrybye.retromcrenewed.modules.armorstand.EntityArmorStand;

/** ArmorStandArmorModel of 26.4: a biped whose head and legs sit a pixel closer to the body, posed by the entity. */
public class ModelStandArmor extends ModelBiped {

    private static final float DEGREES = (float) Math.PI / 180;

    /** The stand itself, which has other boxes. */
    protected ModelStandArmor(int textureWidth, int textureHeight) {
        super(0, 0, textureWidth, textureHeight);
    }

    public ModelStandArmor(float inflation) {
        super(inflation, 0, 64, 32);
        this.bipedRightLeg = leg(inflation, false);
        this.bipedLeftLeg = leg(inflation, true);
        this.bipedHead.setRotationPoint(0, 1, 0);
        this.bipedHeadwear.setRotationPoint(0, 1, 0);
    }

    private ModelRenderer leg(float inflation, boolean left) {
        ModelRenderer leg = new ModelRenderer(this, 0, 16);
        leg.mirror = left;
        leg.addBox(-2, 0, -2, 4, 12, 4, inflation - 0.1F);
        leg.setRotationPoint(left ? 1.9F : -1.9F, 11, 0);
        return leg;
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float yaw, float pitch,
        float scale, Entity entity) {
        if (!(entity instanceof EntityArmorStand stand)) return;
        pose(this.bipedHead, stand, EntityArmorStand.HEAD);
        pose(this.bipedHeadwear, stand, EntityArmorStand.HEAD);
        pose(this.bipedBody, stand, EntityArmorStand.BODY);
        pose(this.bipedLeftArm, stand, EntityArmorStand.LEFT_ARM);
        pose(this.bipedRightArm, stand, EntityArmorStand.RIGHT_ARM);
        pose(this.bipedLeftLeg, stand, EntityArmorStand.LEFT_LEG);
        pose(this.bipedRightLeg, stand, EntityArmorStand.RIGHT_LEG);
    }

    protected static void pose(ModelRenderer part, EntityArmorStand stand, int name) {
        float[] angles = stand.getPose(name);
        part.rotateAngleX = angles[0] * DEGREES;
        part.rotateAngleY = angles[1] * DEGREES;
        part.rotateAngleZ = angles[2] * DEGREES;
    }
}
