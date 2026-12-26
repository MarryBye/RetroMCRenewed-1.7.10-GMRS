package com.marrybye.retromcrenewed.modules.building.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.entity.EntityCushion;

/** CushionRenderer and CushionModel of 26.4. */
final class RenderCushion extends Render {

    private static final ResourceLocation[] TEXTURES = new ResourceLocation[ModernBlocks.COLORS.length];
    private static final float PIXEL = 0.0625F;

    static {
        for (int color = 0; color < TEXTURES.length; color++) TEXTURES[color] = new ResourceLocation(
            RetroMCRenewed.MODID,
            "textures/entity/cushion/" + ModernBlocks.COLORS[color] + "_cushion.png");
    }

    private final ModelRenderer cushion;

    RenderCushion() {
        this.cushion = new ModelRenderer(new ModelBase() {}, 0, 0).setTextureSize(64, 64);
        this.cushion.addBox(-31, -4, -1, 16, 4, 16, -0.005F);
        this.cushion.setRotationPoint(23, 4, -7);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glRotatef(180 - entity.rotationYaw, 0, 1, 0);
        GL11.glRotatef(180, 1, 0, 0);
        GL11.glTranslatef(0, -0.25F, 0);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        this.bindEntityTexture(entity);
        this.cushion.render(PIXEL);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURES[((EntityCushion) entity).getColor()];
    }
}
