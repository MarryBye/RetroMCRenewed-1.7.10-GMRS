package com.marrybye.retromcrenewed.modules.nature.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.nature.item.ItemSpyglass;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The view through a spyglass, and how others see it at the eye. */
public final class Scope {

    private static final ResourceLocation PICTURE = new ResourceLocation(
        "retromcrenewed:textures/misc/spyglass_scope.png");
    private static final float FIELD_OF_VIEW = 0.1F;
    private static final int BLACK = 0xFF000000;

    /** Set while the player looks through a spyglass that is worn, not held. */
    public static boolean isWornInUse;
    private float scale = 0.5F;

    public static boolean isActive() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.thePlayer != null && mc.gameSettings.thirdPersonView == 0
            && (isWornInUse || ItemSpyglass.isScoping(mc.thePlayer));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onFov(FOVUpdateEvent event) {
        if (isActive()) event.newfov = FIELD_OF_VIEW;
    }

    @SubscribeEvent
    public void onHand(RenderHandEvent event) {
        if (isActive()) event.setCanceled(true);
    }

    /** Hud.extractSpyglassOverlay, in place of the pumpkin. */
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HELMET) return;
        if (!isActive()) {
            this.scale = 0.5F;
            return;
        }
        event.setCanceled(true);
        this.scale += (1.125F - this.scale) * Math.min(1, 0.5F * getFrameTicks());
        ScaledResolution screen = event.resolution;
        int width = screen.getScaledWidth();
        int height = screen.getScaledHeight();
        int size = MathHelper.floor_float(Math.min(width, height) * this.scale);
        int left = (width - size) / 2;
        int top = (height - size) / 2;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1, 1, 1, 1);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(PICTURE);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(left, top + size, -90, 0, 1);
        tessellator.addVertexWithUV(left + size, top + size, -90, 1, 1);
        tessellator.addVertexWithUV(left + size, top, -90, 1, 0);
        tessellator.addVertexWithUV(left, top, -90, 0, 0);
        tessellator.draw();
        Gui.drawRect(0, top + size, width, height, BLACK);
        Gui.drawRect(0, 0, width, top, BLACK);
        Gui.drawRect(0, top, left, top + size, BLACK);
        Gui.drawRect(left + size, top, width, top + size, BLACK);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glColor4f(1, 1, 1, 1);
    }

    private long lastFrame;

    private float getFrameTicks() {
        long now = Minecraft.getSystemTime();
        float ticks = Math.min(1, (now - this.lastFrame) / 50.0F);
        this.lastFrame = now;
        return ticks;
    }

    /** PlayerItemInHandLayer.renderItemHeldToEye. */
    @SubscribeEvent
    public void onPlayer(RenderPlayerEvent.Specials.Post event) {
        if (!ItemSpyglass.isScoping(event.entityPlayer)) return;
        ModelRenderer head = event.renderer.modelBipedMain.bipedHead;
        float pitch = head.rotateAngleX;
        head.rotateAngleX = MathHelper.clamp_float(pitch, (float) (-Math.PI / 6), (float) (Math.PI / 2));
        GL11.glPushMatrix();
        head.postRender(0.0625F);
        head.rotateAngleX = pitch;
        GL11.glTranslatef(0, -0.25F, 0);
        GL11.glRotatef(180, 0, 1, 0);
        GL11.glScalef(0.625F, -0.625F, -0.625F);
        GL11.glTranslatef((Offhand.isUsing(event.entityPlayer) ? -2.5F : 2.5F) / 16, -0.0625F, 0);
        // The display "head" of the model.
        GL11.glTranslatef(0, 0, -1);
        GL11.glRotatef(90, 1, 0, 0);
        GL11.glScalef(1.6F, 1.6F, 1.6F);
        SpyglassRenderer.drawModel();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }
}
