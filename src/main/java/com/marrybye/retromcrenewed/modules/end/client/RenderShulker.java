package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.end.entity.EntityShulker;

/** ShulkerRenderer of 26.4. */
final class RenderShulker extends RenderLiving {

    RenderShulker() {
        super(new ModelShulker(), 0);
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityShulker shulker = (EntityShulker) entity;
        float left = shulker.getWayLeft(partialTicks);
        super.doRender(
            entity,
            x + shulker.getFromX() * left,
            y + shulker.getFromY() * left,
            z + shulker.getFromZ() * left,
            yaw,
            partialTicks);
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
        super.rotateCorpse(entity, age, yaw + 180, partialTicks);
        GL11.glTranslatef(0, 0.5F, 0);
        FacingRotation.apply(
            ((EntityShulker) entity).getAttachFace()
                .getOpposite());
        GL11.glTranslatef(0, -0.5F, 0);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ModelShulker.getTexture(((EntityShulker) entity).getColor());
    }
}
