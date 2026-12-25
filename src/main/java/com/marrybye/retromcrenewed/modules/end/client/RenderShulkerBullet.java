package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/** ShulkerBulletRenderer of 26.4: three crossed plates with a glow around them. */
final class RenderShulkerBullet extends Render {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/entity/shulker/spark.png");
    private static final float GLOW_ALPHA = 0x26 / 255F;
    private static final float PIXEL = 0.0625F;

    private final ModelRenderer plates;

    RenderShulkerBullet() {
        ModelBase model = new ModelBase() {};
        this.plates = new ModelRenderer(model, 0, 0).setTextureSize(64, 32);
        this.plates.addBox(-4, -4, -1, 8, 8, 2);
        this.plates.setTextureOffset(0, 10)
            .addBox(-1, -4, -4, 2, 8, 8);
        this.plates.setTextureOffset(20, 0)
            .addBox(-4, -1, -4, 8, 2, 8);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        float age = entity.ticksExisted + partialTicks;
        GL11.glPushMatrix();
        GL11.glTranslated(x, y + 0.15D, z);
        GL11.glRotatef(MathHelper.sin(age * 0.1F) * 180, 0, 1, 0);
        GL11.glRotatef(MathHelper.cos(age * 0.1F) * 180, 1, 0, 0);
        GL11.glRotatef(MathHelper.sin(age * 0.15F) * 360, 0, 0, 1);
        GL11.glScalef(-0.5F, -0.5F, 0.5F);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        this.bindEntityTexture(entity);
        this.plates.rotateAngleY = (float) Math
            .toRadians(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks);
        this.plates.rotateAngleX = (float) Math
            .toRadians(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks);
        this.plates.render(PIXEL);
        GL11.glScalef(1.5F, 1.5F, 1.5F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.003F);
        GL11.glColor4f(1, 1, 1, GLOW_ALPHA);
        this.plates.render(PIXEL);
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
