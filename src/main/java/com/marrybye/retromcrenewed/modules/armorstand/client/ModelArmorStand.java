package com.marrybye.retromcrenewed.modules.armorstand.client;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.armorstand.EntityArmorStand;

/** ArmorStandModel of 26.4. */
public class ModelArmorStand extends ModelStandArmor {

    private static final float DEGREES = (float) Math.PI / 180;

    private final ModelRenderer rightBodyStick = this.part(16, 0, -3, 3, -1, 2, 7, 2, 0, 0);
    private final ModelRenderer leftBodyStick = this.part(48, 16, 1, 3, -1, 2, 7, 2, 0, 0);
    private final ModelRenderer shoulderStick = this.part(0, 48, -4, 10, -1, 8, 2, 2, 0, 0);
    private final ModelRenderer basePlate = this.part(0, 32, -6, 11, -6, 12, 1, 12, 0, 12);

    public ModelArmorStand() {
        super(64, 64);
        this.bipedHead = this.part(0, 0, -1, -7, -1, 2, 7, 2, 0, 1);
        this.bipedBody = this.part(0, 26, -6, 0, -1.5F, 12, 3, 3, 0, 0);
        this.bipedRightArm = this.part(24, 0, -2, -2, -1, 2, 12, 2, -5, 2);
        this.bipedLeftArm = this.part(32, 16, true, 0, -2, -1, 2, 12, 2, 5, 2);
        this.bipedRightLeg = this.part(8, 0, -1, 0, -1, 2, 11, 2, -1.9F, 12);
        this.bipedLeftLeg = this.part(40, 16, true, -1, 0, -1, 2, 11, 2, 1.9F, 12);
        this.bipedHeadwear.showModel = false;
    }

    private ModelRenderer part(int u, int v, float x, float y, float z, int width, int height, int depth, float pivotX,
        float pivotY) {
        return this.part(u, v, false, x, y, z, width, height, depth, pivotX, pivotY);
    }

    private ModelRenderer part(int u, int v, boolean mirror, float x, float y, float z, int width, int height,
        int depth, float pivotX, float pivotY) {
        ModelRenderer part = new ModelRenderer(this, u, v).setTextureSize(64, 64);
        part.mirror = mirror;
        part.addBox(x, y, z, width, height, depth);
        part.setRotationPoint(pivotX, pivotY, 0);
        return part;
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float yaw, float pitch,
        float scale, Entity entity) {
        super.setRotationAngles(limbSwing, limbSwingAmount, age, yaw, pitch, scale, entity);
        if (!(entity instanceof EntityArmorStand stand)) return;
        this.bipedLeftArm.showModel = stand.hasArms();
        this.bipedRightArm.showModel = stand.hasArms();
        this.basePlate.showModel = stand.hasBasePlate();
        // It stays parallel to the blocks below.
        this.basePlate.rotateAngleY = -stand.rotationYaw * DEGREES;
        pose(this.rightBodyStick, stand, EntityArmorStand.BODY);
        pose(this.leftBodyStick, stand, EntityArmorStand.BODY);
        pose(this.shoulderStick, stand, EntityArmorStand.BODY);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch,
        float scale) {
        super.render(entity, limbSwing, limbSwingAmount, age, yaw, pitch, scale);
        GL11.glPushMatrix();
        if (this.isChild) {
            GL11.glScalef(0.5F, 0.5F, 0.5F);
            GL11.glTranslatef(0, 24 * scale, 0);
        }
        this.rightBodyStick.render(scale);
        this.leftBodyStick.render(scale);
        this.shoulderStick.render(scale);
        this.basePlate.render(scale);
        GL11.glPopMatrix();
    }
}
