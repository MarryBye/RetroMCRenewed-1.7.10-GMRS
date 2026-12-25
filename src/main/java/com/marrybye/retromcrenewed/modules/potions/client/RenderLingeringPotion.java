package com.marrybye.retromcrenewed.modules.potions.client;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.modules.potions.entity.EntityLingeringPotion;

/** RenderSnowball for an item whose layers depend on the stack. */
public class RenderLingeringPotion extends Render {

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        ItemStack stack = ((EntityLingeringPotion) entity).getItem();
        if (stack == null) return;
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        GL11.glRotatef(180 - this.renderManager.playerViewY, 0, 1, 0);
        GL11.glRotatef(-this.renderManager.playerViewX, 1, 0, 0);
        this.bindEntityTexture(entity);
        for (int pass = 0; pass < 2; ++pass) {
            int color = stack.getItem()
                .getColorFromItemStack(stack, pass);
            GL11.glColor3f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
            draw(
                stack.getItem()
                    .getIcon(stack, pass));
        }
        GL11.glColor3f(1, 1, 1);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    private static void draw(IIcon icon) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setNormal(0, 1, 0);
        tessellator.addVertexWithUV(-0.5D, -0.25D, 0, icon.getMinU(), icon.getMaxV());
        tessellator.addVertexWithUV(0.5D, -0.25D, 0, icon.getMaxU(), icon.getMaxV());
        tessellator.addVertexWithUV(0.5D, 0.75D, 0, icon.getMaxU(), icon.getMinV());
        tessellator.addVertexWithUV(-0.5D, 0.75D, 0, icon.getMinU(), icon.getMinV());
        tessellator.draw();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TextureMap.locationItemsTexture;
    }
}
