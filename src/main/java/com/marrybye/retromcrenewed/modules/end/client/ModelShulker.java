package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.end.entity.EntityShulker;

/** ShulkerModel of 26.4, for the mob and for the box. */
final class ModelShulker extends ModelBase {

    private static final float PI = (float) Math.PI;
    private static final int COLORS = 16;
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[COLORS + 1];

    static {
        for (int color = 0; color < COLORS; color++) TEXTURES[color] = texture("shulker_" + DyeColors.getName(color));
        TEXTURES[COLORS] = texture("shulker");
    }

    private final ModelRenderer lid;
    private final ModelRenderer base;
    private final ModelRenderer head;

    ModelShulker() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.lid = new ModelRenderer(this, 0, 0);
        this.lid.addBox(-8, -16, -8, 16, 12, 16);
        this.base = new ModelRenderer(this, 0, 28);
        this.base.addBox(-8, -8, -8, 16, 8, 16);
        this.base.setRotationPoint(0, 24, 0);
        this.head = new ModelRenderer(this, 0, 52);
        this.head.addBox(-3, 0, -3, 6, 6, 6);
        this.head.setRotationPoint(0, 12, 0);
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(RetroMCRenewed.MODID, "textures/entity/shulker/" + name + ".png");
    }

    /** Anything that is no colour of wool gives the texture without a dye. */
    static ResourceLocation getTexture(int color) {
        return TEXTURES[color >= 0 && color < COLORS ? color : COLORS];
    }

    void renderBox(float progress, float scale) {
        this.lid.setRotationPoint(0, 24 - progress * 8, 0);
        this.lid.rotateAngleY = (float) Math.toRadians(270 * progress);
        this.lid.render(scale);
        this.base.render(scale);
    }

    @Override
    public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount,
        float partialTicks) {
        float open = ((EntityShulker) entity).getOpen(partialTicks);
        float angle = (0.5F + open) * PI;
        float turn = MathHelper.sin(angle) - 1;
        float breath = angle > PI ? MathHelper.sin((entity.ticksExisted + partialTicks) * 0.1F) * 0.7F : 0;
        this.lid.setRotationPoint(0, 16 + MathHelper.sin(angle) * 8 + breath, 0);
        this.lid.rotateAngleY = open > 0.3F ? turn * turn * turn * turn * PI * 0.125F : 0;
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch,
        float scale) {
        this.head.rotateAngleX = (float) Math.toRadians(headPitch);
        this.head.rotateAngleY = (float) Math.toRadians(headYaw - 180);
        this.lid.render(scale);
        this.base.render(scale);
        this.head.render(scale);
    }
}
