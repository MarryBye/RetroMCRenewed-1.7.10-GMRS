package com.marrybye.retromcrenewed.modules.end.client;

import java.nio.FloatBuffer;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

/**
 * The look into another place through portals and gateways of the End. 26.4 does it with a shader; the same layers can
 * be drawn with generated texture coordinates, as the versions before 1.17 did.
 */
final class StarField {

    private static final ResourceLocation SKY = new ResourceLocation("textures/environment/end_sky.png");
    private static final ResourceLocation STARS = new ResourceLocation("textures/entity/end_portal.png");
    private static final int[] COORDINATES = { GL11.GL_S, GL11.GL_T, GL11.GL_R };
    private static final int[] GENERATORS = { GL11.GL_TEXTURE_GEN_S, GL11.GL_TEXTURE_GEN_T, GL11.GL_TEXTURE_GEN_R };
    /** Squares of the distances from which one layer less is drawn, with the number of layers. */
    private static final int[][] LAYERS = { { 36864, 1 }, { 25600, 3 }, { 16384, 5 }, { 9216, 7 }, { 4096, 9 },
        { 1024, 11 }, { 576, 13 }, { 256, 14 } };
    private static final int ALL_LAYERS = 15;
    private static final long SEED = 31100L;
    private static final long PERIOD = 800000L;

    private final Random random = new Random();
    private final FloatBuffer plane = GLAllocation.createDirectFloatBuffer(16);
    private final FloatBuffer modelView = GLAllocation.createDirectFloatBuffer(16);
    private final FloatBuffer projection = GLAllocation.createDirectFloatBuffer(16);

    interface Faces {

        void draw(Tessellator tessellator);
    }

    void draw(double distance, Faces faces) {
        boolean fog = GL11.glIsEnabled(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_LIGHTING);
        this.random.setSeed(SEED);
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, this.modelView);
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, this.projection);
        int layers = getLayers(distance);
        for (int i = 0; i < layers; i++) {
            float light = i == 0 ? 0.15F : 2F / (18 - i);
            if (i < 2) {
                Minecraft.getMinecraft()
                    .getTextureManager()
                    .bindTexture(i == 0 ? SKY : STARS);
                GL11.glEnable(GL11.GL_BLEND);
                if (i == 0) GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                else GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
            }
            this.startLayer(i + 1);
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            tessellator.setColorRGBA_F(
                (this.random.nextFloat() * 0.5F + 0.1F) * light,
                (this.random.nextFloat() * 0.5F + 0.4F) * light,
                (this.random.nextFloat() * 0.5F + 0.5F) * light,
                1);
            faces.draw(tessellator);
            tessellator.draw();
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
        }
        for (int generator : GENERATORS) GL11.glDisable(generator);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        if (fog) GL11.glEnable(GL11.GL_FOG);
    }

    private static int getLayers(double distance) {
        for (int[] step : LAYERS) if (distance > step[0]) return step[1];
        return ALL_LAYERS;
    }

    /** Leaves the texture matrix selected, with the old one on the stack. */
    private void startLayer(int layer) {
        for (int i = 0; i < COORDINATES.length; i++) {
            GL11.glTexGeni(COORDINATES[i], GL11.GL_TEXTURE_GEN_MODE, GL11.GL_EYE_LINEAR);
            GL11.glTexGen(COORDINATES[i], GL11.GL_EYE_PLANE, this.fill(i == 0 ? 1 : 0, i == 1 ? 1 : 0, i == 2 ? 1 : 0));
            GL11.glEnable(GENERATORS[i]);
        }
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glTranslatef(0.5F, 0.5F, 0);
        GL11.glScalef(0.5F, 0.5F, 1);
        float time = Minecraft.getSystemTime() % PERIOD / (float) PERIOD;
        GL11.glTranslatef(17F / layer, (2 + layer / 1.5F) * time, 0);
        GL11.glRotatef((layer * layer * 4321F + layer * 9F) * 2, 0, 0, 1);
        GL11.glScalef(4.5F - layer / 4F, 4.5F - layer / 4F, 1);
        GL11.glMultMatrix(this.projection);
        GL11.glMultMatrix(this.modelView);
    }

    private FloatBuffer fill(float x, float y, float z) {
        this.plane.clear();
        this.plane.put(x)
            .put(y)
            .put(z)
            .put(0);
        this.plane.flip();
        return this.plane;
    }

    /** One side of a box, seen from outside. */
    static void addSide(Tessellator tessellator, ForgeDirection side, double x, double y, double z, double top) {
        switch (side) {
            case DOWN -> addQuad(tessellator, x, y, z, 1, 0, 0, 0, 0, 1);
            case UP -> addQuad(tessellator, x, y + top, z, 0, 0, 1, 1, 0, 0);
            case NORTH -> addQuad(tessellator, x, y, z, 0, top, 0, 1, 0, 0);
            case SOUTH -> addQuad(tessellator, x, y, z + 1, 1, 0, 0, 0, top, 0);
            case WEST -> addQuad(tessellator, x, y, z, 0, 0, 1, 0, top, 0);
            default -> addQuad(tessellator, x + 1, y, z, 0, top, 0, 0, 0, 1);
        }
    }

    private static void addQuad(Tessellator tessellator, double x, double y, double z, double ax, double ay, double az,
        double bx, double by, double bz) {
        tessellator.addVertex(x, y, z);
        tessellator.addVertex(x + ax, y + ay, z + az);
        tessellator.addVertex(x + ax + bx, y + ay + by, z + az + bz);
        tessellator.addVertex(x + bx, y + by, z + bz);
    }
}
