package com.marrybye.retromcrenewed.common.client.render.layer;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.OpenGlHelper;

import org.lwjgl.opengl.GL11;

/**
 * A second layer around one part of a body, drawn with the texture of the body: sleeves, a jacket, a hat. Costs nothing
 * while it is hidden, and blends only when the texture needs it. For layers with a texture of their own see
 * {@link TextureLayer}.
 */
public final class OverlayPart extends ModelRenderer {

    private boolean visible;
    private boolean blend;

    public OverlayPart(ModelBase base, int textureX, int textureY) {
        super(base, textureX, textureY);
    }

    public void set(boolean visible, boolean blend) {
        this.visible = visible;
        this.blend = blend;
    }

    /**
     * The inside of a layer shows through its transparent pixels. The game hides inner faces when it draws the arm
     * in first person, so they are turned on here.
     */
    @Override
    public void render(float size) {
        if (!visible) {
            return;
        }
        boolean culled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        if (blend) {
            renderBlended(size);
        } else {
            GL11.glDisable(GL11.GL_CULL_FACE);
            super.render(size);
        }
        if (culled) {
            GL11.glEnable(GL11.GL_CULL_FACE);
        } else {
            GL11.glDisable(GL11.GL_CULL_FACE);
        }
    }

    /** Draws the far side first, otherwise it would be missing behind half-transparent pixels. */
    private void renderBlended(float size) {
        boolean blended = GL11.glIsEnabled(GL11.GL_BLEND);
        if (!blended) {
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        }
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glCullFace(GL11.GL_FRONT);
        super.render(size);
        GL11.glCullFace(GL11.GL_BACK);
        super.render(size);
        if (!blended) {
            GL11.glDisable(GL11.GL_BLEND);
        }
    }
}
