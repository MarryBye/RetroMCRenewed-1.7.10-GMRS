package com.marrybye.retromcrenewed.modules.accessories.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/**
 * The clock as a watch at the left wrist, in quarters of the pixels of the arm; {@code tools/AccessoryTextures.java}
 * paints its sheet. As on a real arm, three o'clock is on the side of the hand.
 */
final class WatchModel extends ModelBase {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/entity/watch.png");
    private static final float PIXEL = 0.0625F;
    private static final float UNIT = PIXEL / 4;
    private static final int HALF_DAY = 12000;
    private static final int HOUR = 1000;
    /** The day of the game begins at six o'clock. */
    private static final int MORNING = 6000;
    /** Over the second layer of the skin. */
    private static final float DISTANCE = 1.4F;

    private final ModelRenderer strap = this.createStrap(0, 16);
    private final ModelRenderer slimStrap = this.createStrap(23, 12);
    private final ModelRenderer watch;
    private final ModelRenderer hourHand;
    private final ModelRenderer minuteHand;

    WatchModel() {
        // Three boxes make a round case; where they overlap they have the same picture.
        this.watch = part(0, 46);
        this.watch.addBox(-4.5F, -6.5F, 0, 9, 13, 3);
        this.watch.setTextureOffset(24, 46)
            .addBox(-6.5F, -4.5F, 0, 13, 9, 3);
        this.watch.setTextureOffset(56, 46)
            .addBox(-5.5F, -5.5F, 0, 11, 11, 3);
        for (int side = -1; side <= 1; side += 2) {
            this.watch.setTextureOffset(64, 0)
                .addBox(-4.5F, side * 6 - 0.5F, 3, 9, 1, 1);
            this.watch.setTextureOffset(64, 2)
                .addBox(side * 6 - 0.5F, -4.5F, 3, 1, 9, 1);
            for (int other = -1; other <= 1; other += 2) this.watch.setTextureOffset(84, 0)
                .addBox(side * 5 - 0.5F, other * 5 - 0.5F, 3, 1, 1, 1);
        }
        // The crown.
        this.watch.setTextureOffset(68, 2)
            .addBox(-1, 6.5F, 0.5F, 2, 1, 2);
        this.hourHand = part(76, 2);
        this.hourHand.addBox(-3, -0.5F, 0, 4, 1, 1);
        this.minuteHand = part(76, 4);
        this.minuteHand.addBox(-5, -0.5F, 0, 6, 1, 1);
    }

    private ModelRenderer part(int u, int v) {
        this.textureWidth = 128;
        this.textureHeight = 64;
        return new ModelRenderer(this, u, v);
    }

    private ModelRenderer createStrap(int v, int width) {
        ModelRenderer part = this.part(0, v);
        part.addBox(-4, 28.5F, -8, width, 7, 16, DISTANCE);
        return part;
    }

    /** In the frame of the left arm. */
    void render(boolean isSlim, World world, float partialTicks) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TEXTURE);
        (isSlim ? this.slimStrap : this.strap).render(UNIT);
        GL11.glPushMatrix();
        GL11.glTranslatef((isSlim ? 2 : 3) * PIXEL + DISTANCE * UNIT, 8 * PIXEL, 0);
        GL11.glRotatef(90, 0, 1, 0);
        this.watch.render(UNIT);
        double time = world.getWorldTime() + MORNING + partialTicks;
        // Clocks are lost where there is no day.
        if (!world.provider.isSurfaceWorld()) time = Minecraft.getSystemTime() * 7.3D;
        GL11.glTranslatef(0, 0, 3.05F * UNIT);
        this.renderHand(this.hourHand, 1, time % HALF_DAY / HALF_DAY);
        GL11.glTranslatef(0, 0, 0.35F * UNIT);
        this.renderHand(this.minuteHand, 0.6F, time % HOUR / HOUR);
        GL11.glPopMatrix();
    }

    private void renderHand(ModelRenderer hand, float width, double turn) {
        GL11.glPushMatrix();
        GL11.glRotated(-360 * turn, 0, 0, 1);
        GL11.glScalef(1, width, 0.3F);
        hand.render(UNIT);
        GL11.glPopMatrix();
    }
}
