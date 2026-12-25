package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;

/** DragonHeadModel of 26.4. */
final class ModelDragonHead extends ModelBase {

    private static final float SCALE = 0.75F;
    private static final float HEIGHT = -7.986666F;

    private final ModelRenderer head = new ModelRenderer(this);
    private final ModelRenderer jaw = new ModelRenderer(this, 176, 65);

    ModelDragonHead() {
        this.head.setTextureSize(256, 256);
        this.add(176, 44, -6, -1, -24, 12, 5, 16);
        this.add(112, 30, -8, -8, -10, 16, 16, 16);
        this.head.mirror = true;
        this.add(0, 0, -5, -12, -4, 2, 4, 6);
        this.add(112, 0, -5, -3, -22, 2, 2, 4);
        this.head.mirror = false;
        this.add(0, 0, 3, -12, -4, 2, 4, 6);
        this.add(112, 0, 3, -3, -22, 2, 2, 4);
        this.jaw.setTextureSize(256, 256);
        this.jaw.addBox(-6, 0, -16, 12, 4, 16);
        this.jaw.setRotationPoint(0, 4, -8);
        this.head.addChild(this.jaw);
    }

    private void add(int u, int v, int x, int y, int z, int width, int height, int depth) {
        this.head.setTextureOffset(u, v)
            .addBox(x, y, z, width, height, depth);
    }

    void render(float animation, float pixel) {
        this.jaw.rotateAngleX = (MathHelper.sin(animation * (float) Math.PI * 0.2F) + 1) * 0.2F;
        GL11.glPushMatrix();
        GL11.glTranslatef(0, HEIGHT * pixel, 0);
        GL11.glScalef(SCALE, SCALE, SCALE);
        this.head.render(pixel);
        GL11.glPopMatrix();
    }
}
