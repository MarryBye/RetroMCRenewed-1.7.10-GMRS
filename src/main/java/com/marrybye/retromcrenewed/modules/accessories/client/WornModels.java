package com.marrybye.retromcrenewed.modules.accessories.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/** The shapes of what is worn, in pixels of the body; {@code tools/AccessoryTextures.java} paints their sheet. */
final class WornModels extends ModelBase {

    /** Hangs from its upper end, with its back at the origin. */
    final ModelRenderer quiver;
    final ModelRenderer[] arrows = new ModelRenderer[4];
    final ModelRenderer pouch;
    final ModelRenderer pouchString;
    /** Hangs at a side: thin along x. */
    final ModelRenderer satchel;

    WornModels() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.quiver = part(0, 0, -2, -5, 0, 4, 10, 3, 0);
        this.quiver.setTextureOffset(0, 13)
            .addBox(-2, -5.3F, 0, 4, 2, 3, 0.3F);
        this.quiver.setTextureOffset(0, 18)
            .addBox(-1.5F, 5, 0.5F, 3, 1, 2);
        float[][] places = { { -0.8F, 1, 25 }, { 0.9F, 1.9F, -40 }, { 0.6F, 0.8F, 70 }, { -0.7F, 2.1F, 110 } };
        for (int i = 0; i < places.length; i++) {
            this.arrows[i] = part(14, 0, -1.5F, -4, 0, 3, 6, 0, 0);
            this.arrows[i].setRotationPoint(places[i][0], -6 - i % 2, places[i][1]);
            this.arrows[i].rotateAngleY = (float) Math.toRadians(places[i][2]);
        }
        this.pouch = part(32, 0, -2, 2, -1.5F, 4, 5, 3, 0);
        this.pouch.setTextureOffset(32, 8)
            .addBox(-1.5F, 1, -1, 3, 1, 2);
        this.pouch.setTextureOffset(32, 11)
            .addBox(-2, 0, -1.5F, 4, 1, 3, -0.1F);
        this.pouchString = part(32, 15, -1.5F, 1, -1, 3, 1, 2, 0.2F);
        this.satchel = part(0, 46, -3.5F, 0, 0, 7, 6, 3, 0);
        this.satchel.setTextureOffset(0, 55)
            .addBox(-3.5F, -0.2F, 0.1F, 7, 4, 3, 0.25F);
        this.satchel.setTextureOffset(24, 46)
            .addBox(-1, 3, 2.7F, 2, 2, 1);
    }

    private ModelRenderer part(int u, int v, float x, float y, float z, int width, int height, int depth,
        float distance) {
        ModelRenderer part = new ModelRenderer(this, u, v);
        part.addBox(x, y, z, width, height, depth, distance);
        return part;
    }

    /** A strap over a shoulder, as a skin around the body. */
    ModelRenderer createStrap(boolean overRightShoulder, float distance) {
        return part(overRightShoulder ? 0 : 24, 24, -4, 0, -2, 8, 12, 4, distance);
    }

    ModelRenderer createBelt(float distance) {
        ModelRenderer belt = part(0, 40, -4, 10, -2, 8, 2, 4, distance);
        belt.setTextureOffset(24, 40)
            .addBox(-1.5F, 9.5F, -2.7F - distance, 3, 3, 1, -0.1F);
        return belt;
    }

    /** Around the end of a sleeve. */
    ModelRenderer createWristband(float left, boolean isSlim) {
        return part(48, isSlim ? 6 : 0, left, 7, -2, isSlim ? 3 : 4, 2, 4, 0.35F);
    }
}
