package com.marrybye.retromcrenewed.modules.menu.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.util.glu.Project;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/** The background of the main menu since 1.13: a cube around the camera, without the blur of 1.7.10. */
public final class PanoramaRenderer {

    private static final int FACES = 6;
    /** The view turns by 0.1 degrees in a tick, so once in three minutes. */
    private static final long TURN_MILLIS = 180000L;

    /** Names under which the pictures of the current version are loaded. */
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[FACES];
    private static MenuBackground loaded;

    static {
        for (int face = 0; face < FACES; face++) {
            TEXTURES[face] = new ResourceLocation(RetroMCRenewed.MODID, "panorama_" + face);
        }
    }

    private PanoramaRenderer() {}

    /** Whether the main menu shows it. The one of 1.7.10 is drawn by the game itself there. */
    public static boolean isActive() {
        return MenuConfig.background != MenuBackground.V1_7_10;
    }

    /** Follows CubeMap and Panorama. */
    public static void render() {
        Minecraft minecraft = Minecraft.getMinecraft();
        TextureManager textures = minecraft.getTextureManager();
        // A world or a mod may have left any state behind, and without textures the cube is white.
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        load(textures);

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        Project.gluPerspective(85.0F, (float) minecraft.displayWidth / minecraft.displayHeight, 0.05F, 10.0F);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(10.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(-360.0F * (Minecraft.getSystemTime() % TURN_MILLIS) / TURN_MILLIS, 0.0F, 1.0F, 0.0F);
        for (int face = 0; face < FACES; face++) {
            GL11.glPushMatrix();
            // Four faces around the camera, then the ones above and below it.
            if (face < 4) GL11.glRotatef(90.0F * face, 0.0F, 1.0F, 0.0F);
            else GL11.glRotatef(face == 4 ? 90.0F : -90.0F, 1.0F, 0.0F, 0.0F);
            textures.bindTexture(TEXTURES[face]);
            // The faces have to touch each other without a line between them.
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            tessellator.addVertexWithUV(-1.0D, -1.0D, 1.0D, 0.0D, 0.0D);
            tessellator.addVertexWithUV(-1.0D, 1.0D, 1.0D, 0.0D, 1.0D);
            tessellator.addVertexWithUV(1.0D, 1.0D, 1.0D, 1.0D, 1.0D);
            tessellator.addVertexWithUV(1.0D, -1.0D, 1.0D, 1.0D, 0.0D);
            tessellator.draw();
            GL11.glPopMatrix();
        }
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
    }

    /** Only the pictures of one version are kept, they are large. */
    private static void load(TextureManager textures) {
        if (loaded == MenuConfig.background && isThere(textures)) return;
        boolean first = loaded == null;
        loaded = MenuConfig.background;
        for (int face = 0; face < FACES; face++) {
            if (!first) textures.deleteTexture(TEXTURES[face]);
            textures.loadTexture(TEXTURES[face], new SimpleTexture(picture(face)));
        }
    }

    /** Somebody else may have deleted one of them. */
    private static boolean isThere(TextureManager textures) {
        for (ResourceLocation texture : TEXTURES) {
            ITextureObject picture = textures.getTexture(texture);
            if (picture == null || !GL11.glIsTexture(picture.getGlTextureId())) return false;
        }
        return true;
    }

    private static ResourceLocation picture(int face) {
        String name = "panorama_" + face + ".png";
        return loaded == MenuBackground.V1_7_10 ? new ResourceLocation("textures/gui/title/background/" + name)
            : new ResourceLocation(RetroMCRenewed.MODID, "textures/gui/panorama/" + loaded + "/" + name);
    }
}
