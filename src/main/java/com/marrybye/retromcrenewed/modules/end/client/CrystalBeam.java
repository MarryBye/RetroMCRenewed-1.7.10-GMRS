package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.modules.end.dragon.IModernCrystal;

/** The beam between a crystal and the dragon or a place: EnderDragonRenderer.submitCrystalBeams of 26.4. */
public final class CrystalBeam {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        "textures/entity/endercrystal/endercrystal_beam.png");
    private static final int SIDES = 8;
    private static final float RADIUS = 0.75F;

    private CrystalBeam() {}

    /** EndCrystalRenderer.getY. */
    private static float getHeight(float time) {
        float height = MathHelper.sin(time * 0.2F) / 2 + 0.5F;
        return (height * height + height) * 0.4F - 1.4F;
    }

    public static void drawToTarget(EntityEnderCrystal crystal, double x, double y, double z, float partialTicks) {
        ChunkCoordinates target = ((IModernCrystal) crystal).getBeamTarget();
        if (target == null) return;
        float time = crystal.innerRotation + partialTicks;
        double wayX = target.posX + 0.5D - crystal.posX;
        double wayY = target.posY + 0.5D - crystal.posY;
        double wayZ = target.posZ + 0.5D - crystal.posZ;
        draw(x + wayX, y + wayY, z + wayZ, -wayX, -wayY + getHeight(time), -wayZ, time);
    }

    /** @param wayX from the dragon to the crystal */
    static void drawToDragon(EntityEnderCrystal crystal, double x, double y, double z, double wayX, double wayY,
        double wayZ, float partialTicks) {
        float time = crystal.innerRotation + partialTicks;
        draw(x, y, z, wayX, wayY + getHeight(time), wayZ, time);
    }

    private static void draw(double x, double y, double z, double wayX, double wayY, double wayZ, float time) {
        double across = Math.sqrt(wayX * wayX + wayZ * wayZ);
        double length = Math.sqrt(across * across + wayY * wayY);
        float start = -time * 0.01F;
        float end = (float) length / 32 - time * 0.01F;
        GL11.glPushMatrix();
        GL11.glTranslated(x, y + 2, z);
        GL11.glRotated(-Math.toDegrees(Math.atan2(wayZ, wayX)) - 90, 0, 1, 0);
        GL11.glRotated(-Math.toDegrees(Math.atan2(across, wayY)) - 90, 1, 0, 0);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glShadeModel(GL11.GL_SMOOTH);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TEXTURE);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawing(GL11.GL_TRIANGLE_STRIP);
        for (int i = 0; i <= SIDES; i++) {
            float angle = i * (float) Math.PI * 2 / SIDES;
            float sin = MathHelper.sin(angle) * RADIUS;
            float cos = MathHelper.cos(angle) * RADIUS;
            float u = i / (float) SIDES;
            tessellator.setColorOpaque_I(0);
            tessellator.addVertexWithUV(sin * 0.2F, cos * 0.2F, 0, u, start);
            tessellator.setColorOpaque_I(0xFFFFFF);
            tessellator.addVertexWithUV(sin, cos, length, u, end);
        }
        tessellator.draw();
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glShadeModel(GL11.GL_FLAT);
        RenderHelper.enableStandardItemLighting();
        GL11.glPopMatrix();
    }
}
