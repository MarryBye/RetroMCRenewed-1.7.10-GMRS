package com.marrybye.retromcrenewed.modules.armorstand.client;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.modules.armorstand.EntityArmorStand;

/** The stand in a screen that shows how an item looks when it is worn or held, as in SmithingScreen of 26.4. */
public final class StandPreview {

    private static final int OFFHAND = 5;
    private static final float YAW = 210;
    private static final float PITCH = 25;
    private static final float SCALE = 25;

    private final EntityArmorStand stand;

    public StandPreview(World world) {
        this.stand = new EntityArmorStand(world);
        this.stand.setArms(true);
        this.stand.setBasePlate(false);
        this.stand.rotationYaw = this.stand.prevRotationYaw = YAW;
        this.stand.renderYawOffset = this.stand.prevRenderYawOffset = YAW;
        // It does not wobble.
        this.stand.lastHit = Long.MIN_VALUE / 2;
    }

    public void setItem(ItemStack stack) {
        for (int slot = 0; slot <= OFFHAND; ++slot) this.stand.setCurrentItemOrArmor(slot, null);
        if (stack == null) return;
        int slot = EntityLiving.getArmorPosition(stack);
        this.stand.setCurrentItemOrArmor(slot == 0 ? OFFHAND : slot, stack);
    }

    /** With its feet at this place of the screen. */
    public void draw(int x, int y) {
        GL11.glEnable(GL11.GL_COLOR_MATERIAL);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 100);
        GL11.glScalef(-SCALE, SCALE, SCALE);
        GL11.glRotatef(180, 0, 0, 1);
        GL11.glRotatef(135, 0, 1, 0);
        RenderHelper.enableStandardItemLighting();
        GL11.glRotatef(-135, 0, 1, 0);
        GL11.glRotatef(-PITCH, 1, 0, 0);
        RenderManager.instance.playerViewY = 180;
        RenderManager.instance.renderEntityWithPosYaw(this.stand, 0, 0, 0, 0, 1);
        GL11.glPopMatrix();
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }
}
