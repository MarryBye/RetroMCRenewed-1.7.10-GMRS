package com.marrybye.retromcrenewed.modules.carry.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.event.RenderPlayerEvent;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.modules.carry.Carrier;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Draws the block in front of the body, or in front of the eyes. */
public final class CarriedBlockRenderer {

    private static final float PIXEL = 0.0625F;
    private static final float SIZE = 0.7F;
    private static final float FIRST_PERSON_SIZE = 0.6F;
    private static final float ARM_SIZE = 0.8F;

    CarriedBlockRenderer() {}

    private static void drawBlock(EntityPlayer player, ItemStack stack) {
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1, 1, 1, 1);
        Block flat = getFlat(stack);
        if (flat != null) drawAsPlaced(player, flat);
        else RenderManager.instance.itemRenderer.renderItem(player, stack, 0, IItemRenderer.ItemRenderType.EQUIPPED);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** The block of an item that is only a picture: a hopper or a brewing stand. */
    private static Block getFlat(ItemStack stack) {
        if (stack.getItem() == Items.brewing_stand) return Blocks.brewing_stand;
        Block block = Block.getBlockFromItem(stack.getItem());
        return block == Blocks.air || block.hasTileEntity(0) && block.getRenderType() == -1
            || RenderBlocks.renderItemIn3d(block.getRenderType())
            || MinecraftForgeClient.getItemRenderer(stack, IItemRenderer.ItemRenderType.EQUIPPED) != null ? null
                : block;
    }

    /** As it stands in the world, with its middle where that of an ordinary block would be. */
    private static void drawAsPlaced(EntityPlayer player, Block block) {
        int x = MathHelper.floor_double(player.posX);
        int y = MathHelper.floor_double(player.posY);
        int z = MathHelper.floor_double(player.posZ);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        GL11.glDisable(GL11.GL_LIGHTING);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setTranslation(-x - 0.5D, -y - 0.5D, -z - 0.5D);
        new RenderBlocks(new SingleBlock(player.worldObj, block, x, y, z)).renderBlockByRenderType(block, x, y, z);
        tessellator.setTranslation(0, 0, 0);
        tessellator.draw();
        GL11.glEnable(GL11.GL_LIGHTING);
    }

    /** At the shoulders of the model, whose y axis points down. */
    @SubscribeEvent
    public void onPlayer(RenderPlayerEvent.Specials.Post event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack stack = Carrier.get(player)
            .getLook();
        if (stack == null || player.isInvisible()) return;
        ModelBiped model = event.renderer.modelBipedMain;
        GL11.glPushMatrix();
        model.bipedBody.postRender(PIXEL);
        if (model.isSneak) GL11.glTranslatef(0, 0, -PIXEL);
        GL11.glTranslatef(0, 7 * PIXEL, -8.5F * PIXEL);
        GL11.glScalef(-SIZE, -SIZE, SIZE);
        // Chests turn their front to the others.
        GL11.glRotatef(90, 0, 1, 0);
        drawBlock(player, stack);
        GL11.glPopMatrix();
    }

    /** Instead of ItemRenderer.renderItemInFirstPerson, whose light and swaying it has. */
    public static void renderFirstPerson(EntityClientPlayerMP player, float partialTicks) {
        ItemStack stack = Carrier.get(player)
            .getLook();
        Minecraft mc = Minecraft.getMinecraft();
        float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTicks;
        float yaw = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * partialTicks;
        GL11.glPushMatrix();
        GL11.glPushMatrix();
        GL11.glRotatef(pitch, 1, 0, 0);
        GL11.glRotatef(yaw, 0, 1, 0);
        RenderHelper.enableStandardItemLighting();
        GL11.glPopMatrix();
        float armPitch = player.prevRenderArmPitch + (player.renderArmPitch - player.prevRenderArmPitch) * partialTicks;
        float armYaw = player.prevRenderArmYaw + (player.renderArmYaw - player.prevRenderArmYaw) * partialTicks;
        GL11.glRotatef((player.rotationPitch - armPitch) * 0.1F, 1, 0, 0);
        GL11.glRotatef((player.rotationYaw - armYaw) * 0.1F, 0, 1, 0);
        int light = mc.theWorld.getLightBrightnessForSkyBlocks(
            MathHelper.floor_double(player.posX),
            MathHelper.floor_double(player.posY),
            MathHelper.floor_double(player.posZ),
            0);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light % 65536, light / 65536);
        GL11.glPushMatrix();
        GL11.glTranslatef(0, -0.52F, -1.15F);
        GL11.glRotatef(15, 1, 0, 0);
        GL11.glScalef(FIRST_PERSON_SIZE, FIRST_PERSON_SIZE, FIRST_PERSON_SIZE);
        GL11.glRotatef(-90, 0, 1, 0);
        drawBlock(player, stack);
        GL11.glPopMatrix();
        drawArms(player);
        RenderHelper.disableStandardItemLighting();
        GL11.glPopMatrix();
    }

    /** They come from below the view and hold the block at its sides. */
    private static void drawArms(EntityClientPlayerMP player) {
        RenderPlayer renderer = (RenderPlayer) RenderManager.instance.getEntityRenderObject(player);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(((AbstractClientPlayer) player).getLocationSkin());
        CarryPose.isOff = true;
        try {
            for (int side = -1; side <= 1; side += 2) {
                GL11.glPushMatrix();
                GL11.glTranslatef(side * 0.36F, -0.42F, -0.75F);
                GL11.glRotatef(side * 4, 0, 1, 0);
                // The arm of the model hangs down from its shoulder at (-5, 2, 0).
                GL11.glRotatef(-80, 1, 0, 0);
                GL11.glScalef(-ARM_SIZE, -ARM_SIZE, ARM_SIZE);
                GL11.glTranslatef(6 * PIXEL, -2 * PIXEL, 0);
                renderer.renderFirstPersonArm(player);
                GL11.glPopMatrix();
            }
        } finally {
            CarryPose.isOff = false;
        }
    }
}
