package com.marrybye.retromcrenewed.modules.animals.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.client.model.AnimatedPart;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityBee;

/** AdultBeeModel and BabyBeeModel of 26.4. */
final class ModelBee extends ModelBase {

    private static final float PI = (float) Math.PI;
    private static final float UPSIDE_DOWN = 3.0915928F;

    private final List<AnimatedPart> parts = new ArrayList<>();
    private AnimatedPart bone;
    private AnimatedPart stinger;
    private AnimatedPart leftWing;
    private AnimatedPart rightWing;
    private AnimatedPart frontLegs;
    private AnimatedPart middleLegs;
    private AnimatedPart backLegs;
    /** Only the adult has them. */
    private AnimatedPart leftAntenna;
    private AnimatedPart rightAntenna;
    private float partialTicks;

    ModelBee(boolean baby) {
        this.textureWidth = this.textureHeight = baby ? 32 : 64;
        if (baby) this.createBaby();
        else this.createAdult();
    }

    private void createAdult() {
        this.bone = this.part(null, 0, 0, 0, 19, 0);
        AnimatedPart body = this.part(this.bone, 0, 0, 0, 0, 0);
        body.addBox(-3.5F, -4, -5, 7, 7, 10);
        this.stinger = this.part(body, 26, 7, 0, 0, 0);
        this.stinger.addBox(0, -1, 5, 0, 1, 2);
        this.leftAntenna = this.part(body, 2, 0, 0, -2, -5);
        this.leftAntenna.addBox(1.5F, -2, -3, 1, 2, 3);
        this.rightAntenna = this.part(body, 2, 3, 0, -2, -5);
        this.rightAntenna.addBox(-2.5F, -2, -3, 1, 2, 3);
        this.rightWing = this.part(this.bone, 0, 18, -1.5F, -4, -3)
            .rest(0, -0.2618F);
        this.rightWing.addBox(-9, 0, 0, 9, 0, 6, 0.001F);
        this.leftWing = this.part(this.bone, 0, 18, 1.5F, -4, -3)
            .rest(0, 0.2618F);
        this.leftWing.mirror = true;
        this.leftWing.addBox(0, 0, 0, 9, 0, 6, 0.001F);
        this.frontLegs = this.part(this.bone, 26, 1, 1.5F, 3, -2);
        this.middleLegs = this.part(this.bone, 26, 3, 1.5F, 3, 0);
        this.backLegs = this.part(this.bone, 26, 5, 1.5F, 3, 2);
        this.frontLegs.addBox(-5, 0, 0, 7, 2, 0);
        this.middleLegs.addBox(-5, 0, 0, 7, 2, 0);
        this.backLegs.addBox(-5, 0, 0, 7, 2, 0);
    }

    private void createBaby() {
        this.bone = this.part(null, 6, 12, 0, 19.6667F, -1.8567F);
        this.bone.addBox(1, -1.6667F, -2.1633F, 1, 2, 2);
        this.bone.setTextureOffset(0, 12)
            .addBox(-2, -1.6667F, -2.1933F, 1, 2, 2);
        AnimatedPart body = this.part(this.bone, 0, 0, 0, 1.3333F, 2.3567F);
        body.addBox(-2, -2, -2.5F, 4, 4, 5);
        this.stinger = this.part(body, 13, 2, 0, 0.5F, 2.5F);
        this.stinger.addBox(0, -0.5F, 0, 0, 1, 1);
        this.rightWing = this.part(this.bone, 3, 9, -1, -0.6667F, 0.8567F)
            .rest(0.2182F, 0.3491F);
        this.rightWing.addBox(-3, 0, 0, 3, 0, 3);
        this.leftWing = this.part(this.bone, -3, 9, 1, -0.6667F, 0.8567F)
            .rest(0.2182F, -0.3491F);
        this.leftWing.mirror = true;
        this.leftWing.addBox(0, 0, 0, 3, 0, 3);
        this.frontLegs = this.part(this.bone, 13, 0, 0, 3.3333F, 1.8567F);
        this.middleLegs = this.part(this.bone, 13, 1, 0, 3.3333F, 2.8567F);
        this.backLegs = this.part(this.bone, 13, 2, 0, 3.3333F, 3.8567F);
        this.frontLegs.addBox(-1.5F, 0, 0, 3, 1, 0);
        this.middleLegs.addBox(-1.5F, 0, 0, 3, 1, 0);
        this.backLegs.addBox(-1.5F, 0, 0, 3, 1, 0);
    }

    private AnimatedPart part(ModelRenderer parent, int u, int v, float x, float y, float z) {
        AnimatedPart part = new AnimatedPart(this, u, v, x, y, z);
        if (parent != null) parent.addChild(part);
        this.parts.add(part);
        return part;
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount,
        float partialTicks) {
        this.partialTicks = partialTicks;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale) {
        EntityBee bee = (EntityBee) entity;
        for (AnimatedPart part : this.parts) part.reset();
        this.stinger.showModel = !bee.hasStung();
        if (!bee.isResting()) {
            this.leftWing.rotateAngleX = this.rightWing.rotateAngleX;
            this.rightWing.rotateAngleY = this.leftWing.rotateAngleY = 0;
            this.rightWing.rotateAngleZ = MathHelper.cos(age * 120.32113F * PI / 180) * PI * 0.15F;
            this.leftWing.rotateAngleZ = -this.rightWing.rotateAngleZ;
            this.frontLegs.rotateAngleX = this.middleLegs.rotateAngleX = this.backLegs.rotateAngleX = PI / 4;
            if (!bee.isAngry()) this.bob(MathHelper.cos(age * 0.18F));
        }
        float roll = bee.getRoll(this.partialTicks);
        if (roll > 0) this.bone.rotateAngleX += roll * (UPSIDE_DOWN - this.bone.rotateAngleX);
        this.bone.render(scale);
    }

    private void bob(float wave) {
        this.bone.rotateAngleX = 0.1F + wave * PI * 0.025F;
        this.bone.rotationPointY -= wave * 0.9F;
        this.frontLegs.rotateAngleX = -wave * PI * 0.1F + PI / 8;
        this.backLegs.rotateAngleX = -wave * PI * 0.05F + PI / 4;
        if (this.leftAntenna == null) return;
        this.leftAntenna.rotateAngleX = this.rightAntenna.rotateAngleX = wave * PI * 0.03F;
    }
}
