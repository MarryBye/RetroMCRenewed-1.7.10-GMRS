package com.marrybye.retromcrenewed.modules.offhand.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.client.render.HandMirror;

/** FirstPersonHandsAndItemsRenderer.submitOneHandedMap of 26.4: a map while the other hand has an item, too. */
public final class OneHandedMap {

    private static final ResourceLocation BACKGROUND = new ResourceLocation("textures/map/map_background.png");
    private static final float PI = (float) Math.PI;

    private OneHandedMap() {}

    public static void render(ItemStack stack, boolean leftArm, float inverseArmHeight, float attack) {
        Minecraft mc = Minecraft.getMinecraft();
        float side = leftArm ? -1.0F : 1.0F;
        float root = MathHelper.sqrt_float(attack);
        float swing = MathHelper.sin(root * PI);

        GL11.glPushMatrix();
        GL11.glTranslatef(side * 0.125F, -0.125F, 0.0F);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        if (!mc.thePlayer.isInvisible()) {
            if (leftArm) HandMirror.begin();
            else GL11.glPushMatrix();
            GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
            renderArm(mc.thePlayer, inverseArmHeight, attack, root, swing);
            if (leftArm) HandMirror.end();
            else GL11.glPopMatrix();
        }
        GL11.glTranslatef(side * 0.51F, -0.08F + inverseArmHeight * -1.2F, -0.75F);
        GL11.glTranslatef(
            side * -0.5F * swing,
            0.4F * MathHelper.sin(root * PI * 2.0F) - 0.3F * swing,
            -0.3F * MathHelper.sin(attack * PI));
        GL11.glRotatef(swing * -45.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(side * swing * -30.0F, 0.0F, 1.0F, 0.0F);
        renderMap(mc, stack);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    private static void renderArm(EntityClientPlayerMP player, float inverseArmHeight, float attack, float root,
        float swing) {
        GL11.glTranslatef(
            -0.3F * swing + 0.64F,
            0.4F * MathHelper.sin(root * PI * 2.0F) - 0.6F + inverseArmHeight * -0.6F,
            -0.4F * MathHelper.sin(attack * PI) - 0.72F);
        GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(swing * 70.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(MathHelper.sin(attack * attack * PI) * -20.0F, 0.0F, 0.0F, 1.0F);
        GL11.glTranslatef(-1.0F, 3.6F, 3.5F);
        GL11.glRotatef(120.0F, 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(200.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(5.6F, 0.0F, 0.0F);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(player.getLocationSkin());
        ((RenderPlayer) RenderManager.instance.getEntityRenderObject(player)).renderFirstPersonArm(player);
    }

    private static void renderMap(Minecraft mc, ItemStack stack) {
        GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        GL11.glScalef(0.38F, 0.38F, 0.38F);
        GL11.glTranslatef(-0.5F, -0.5F, 0.0F);
        GL11.glScalef(0.0078125F, 0.0078125F, 0.0078125F);
        mc.getTextureManager()
            .bindTexture(BACKGROUND);
        GL11.glNormal3f(0.0F, 0.0F, -1.0F);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(-7.0D, 135.0D, 0.0D, 0.0D, 1.0D);
        tessellator.addVertexWithUV(135.0D, 135.0D, 0.0D, 1.0D, 1.0D);
        tessellator.addVertexWithUV(135.0D, -7.0D, 0.0D, 1.0D, 0.0D);
        tessellator.addVertexWithUV(-7.0D, -7.0D, 0.0D, 0.0D, 0.0D);
        tessellator.draw();

        MapData data = ((ItemMap) stack.getItem()).getMapData(stack, mc.theWorld);
        IItemRenderer custom = MinecraftForgeClient
            .getItemRenderer(stack, IItemRenderer.ItemRenderType.FIRST_PERSON_MAP);
        if (custom != null) custom.renderItem(
            IItemRenderer.ItemRenderType.FIRST_PERSON_MAP,
            stack,
            mc.thePlayer,
            mc.getTextureManager(),
            data);
        else if (data != null) mc.entityRenderer.getMapItemRenderer()
            .func_148250_a(data, false);
    }
}
