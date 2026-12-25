package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/** EndermiteRenderer of 26.4. */
final class RenderEndermite extends RenderLiving {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/entity/endermite/endermite.png");

    RenderEndermite() {
        super(new Model(), 0.3F);
    }

    /** It falls onto its back. */
    @Override
    protected float getDeathMaxRotation(EntityLivingBase entity) {
        return 180;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }

    private static final class Model extends ModelBase {

        private static final float PI = (float) Math.PI;
        private static final int[][] SIZES = { { 4, 3, 2 }, { 6, 4, 5 }, { 3, 3, 1 }, { 1, 2, 1 } };
        private static final int[] TEXTURE_V = { 0, 5, 14, 18 };

        private final ModelRenderer[] segments = new ModelRenderer[SIZES.length];

        private Model() {
            float z = -3.5F;
            for (int i = 0; i < SIZES.length; i++) {
                int[] size = SIZES[i];
                this.segments[i] = new ModelRenderer(this, 0, TEXTURE_V[i]);
                this.segments[i].addBox(size[0] * -0.5F, 0, size[2] * -0.5F, size[0], size[1], size[2]);
                this.segments[i].setRotationPoint(0, 24 - size[1], z);
                if (i < SIZES.length - 1) z += (size[2] + SIZES[i + 1][2]) * 0.5F;
            }
        }

        @Override
        public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw,
            float headPitch, float scale) {
            for (int i = 0; i < this.segments.length; i++) {
                float wave = age * 0.9F + i * 0.15F * PI;
                int middle = Math.abs(i - 2);
                this.segments[i].rotateAngleY = MathHelper.cos(wave) * PI * 0.01F * (1 + middle);
                this.segments[i].rotationPointX = MathHelper.sin(wave) * PI * 0.1F * middle;
                this.segments[i].render(scale);
            }
        }
    }
}
