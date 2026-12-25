package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/** DragonFireballRenderer of 26.4: always bright and turned to the player. */
public class RenderDragonFireball extends Render {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/entity/enderdragon/dragon_fireball.png");
    private static final float SIZE = 2;
    private static final int FULL_LIGHT = 240;

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        GL11.glPushMatrix();
        this.bindEntityTexture(entity);
        GL11.glTranslated(x, y, z);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glScalef(SIZE, SIZE, SIZE);
        GL11.glRotatef(180 - this.renderManager.playerViewY, 0, 1, 0);
        GL11.glRotatef(-this.renderManager.playerViewX, 1, 0, 0);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, FULL_LIGHT, FULL_LIGHT);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setNormal(0, 1, 0);
        tessellator.addVertexWithUV(-0.5D, -0.25D, 0, 0, 1);
        tessellator.addVertexWithUV(0.5D, -0.25D, 0, 1, 1);
        tessellator.addVertexWithUV(0.5D, 0.75D, 0, 1, 0);
        tessellator.addVertexWithUV(-0.5D, 0.75D, 0, 0, 0);
        tessellator.draw();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE;
    }
}
