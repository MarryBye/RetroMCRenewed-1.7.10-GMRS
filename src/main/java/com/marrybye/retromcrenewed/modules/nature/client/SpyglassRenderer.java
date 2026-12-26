package com.marrybye.retromcrenewed.modules.nature.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.client.render.HandMirror;
import com.marrybye.retromcrenewed.common.client.render.HeldItemTransforms;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.nature.item.ItemSpyglass;

/** The model item/spyglass_in_hand; screens and the ground show the flat picture. */
public final class SpyglassRenderer implements IItemRenderer {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "retromcrenewed:textures/items/spyglass_model.png");
    private static final double TEXTURE_SIZE = 16;

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        // While it is at the eye, Scope draws it at the head.
        if (type == ItemRenderType.EQUIPPED && data[1] instanceof EntityPlayer holder
            && ItemSpyglass.isScoping(holder)
            && stack == Offhand.getUsedItem(holder)) return;
        GL11.glPushMatrix();
        if (type == ItemRenderType.EQUIPPED) {
            HeldItemTransforms.undoThirdPerson();
            HeldItemTransforms.moveToHand();
            HeldItemTransforms.applyDisplay(0, 0, 0, 0, -2, 0, 1);
        } else {
            HeldItemTransforms.undoFirstPerson();
        }
        HandMirror.drawUnmirrored(SpyglassRenderer::drawModel);
        GL11.glPopMatrix();
    }

    public static void drawModel() {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TEXTURE);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glPushMatrix();
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        GL11.glScalef(0.0625F, 0.0625F, 0.0625F);
        drawTube(7, 8.5D, 9, 13.5D, 2, 0);
        drawTube(6.9D, 2.4D, 9.1D, 8.6D, 7, 5);
        drawEnd(6.9D, 9.1D, 2.4D, 13, false);
        GL11.glPopMatrix();
    }

    /** Four equal sides and the upper end; u goes from 0 to 2 everywhere. */
    private static void drawTube(double low, double bottom, double high, double top, double sideV, double endV) {
        double v0 = sideV / TEXTURE_SIZE;
        double v1 = (sideV + Math.round(top - bottom)) / TEXTURE_SIZE;
        double[][] corners = { { high, low }, { low, low }, { low, high }, { high, high } };
        float[][] normals = { { 0, -1 }, { -1, 0 }, { 0, 1 }, { 1, 0 } };
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        for (int side = 0; side < 4; side++) {
            double[] from = corners[side];
            double[] to = corners[(side + 1) % 4];
            tessellator.setNormal(normals[side][0], 0, normals[side][1]);
            tessellator.addVertexWithUV(from[0], top, from[1], 0, v0);
            tessellator.addVertexWithUV(from[0], bottom, from[1], 0, v1);
            tessellator.addVertexWithUV(to[0], bottom, to[1], 2 / TEXTURE_SIZE, v1);
            tessellator.addVertexWithUV(to[0], top, to[1], 2 / TEXTURE_SIZE, v0);
        }
        tessellator.draw();
        drawEnd(low, high, top, endV, true);
    }

    private static void drawEnd(double low, double high, double y, double v, boolean isUp) {
        double v0 = v / TEXTURE_SIZE;
        double v1 = (v + 2) / TEXTURE_SIZE;
        double first = isUp ? low : high;
        double second = isUp ? high : low;
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setNormal(0, isUp ? 1 : -1, 0);
        tessellator.addVertexWithUV(low, y, first, 0, v0);
        tessellator.addVertexWithUV(low, y, second, 0, v1);
        tessellator.addVertexWithUV(high, y, second, 2 / TEXTURE_SIZE, v1);
        tessellator.addVertexWithUV(high, y, first, 2 / TEXTURE_SIZE, v0);
        tessellator.draw();
    }
}
