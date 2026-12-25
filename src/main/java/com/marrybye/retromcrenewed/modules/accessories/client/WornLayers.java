package com.marrybye.retromcrenewed.modules.accessories.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderPlayerEvent;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.common.client.render.HeldItemTransforms;
import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;
import com.marrybye.retromcrenewed.modules.accessories.WornSlot;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The quiver on the back, and the lantern at the belt. */
public final class WornLayers {

    private static final float PIXEL = 0.0625F;
    /** From the middle of the body to the quiver, in pixels. */
    private static final float OVER_BODY = 2.8F;
    private static final float OVER_ARMOR = 4;
    private static final float OVER_CAPE = 5;

    private final RenderBlocks blocks = new RenderBlocks();

    @SubscribeEvent
    public void onPlayer(RenderPlayerEvent.Specials.Post event) {
        PlayerAccessories accessories = PlayerAccessories.get(event.entityPlayer);
        if (accessories == null || event.entityPlayer.isInvisible()) return;
        ModelBiped model = event.renderer.modelBipedMain;
        ItemStack quiver = accessories.getShown(WornSlot.QUIVER);
        ItemStack lantern = accessories.getShown(WornSlot.LANTERN);
        boolean hasChestplate = event.entityPlayer.getCurrentArmor(2) != null;
        boolean hasLeggings = event.entityPlayer.getCurrentArmor(1) != null;
        if (quiver != null)
            drawQuiver(model, quiver, hasCape(event.entityPlayer) ? OVER_CAPE : hasChestplate ? OVER_ARMOR : OVER_BODY);
        if (lantern != null) this.drawLantern(model, lantern, hasLeggings || hasChestplate);
        ItemStack left = accessories.getShown(WornSlot.LEFT_BUNDLE);
        ItemStack right = accessories.getShown(WornSlot.RIGHT_BUNDLE);
        if (left != null) drawBundle(model, left, hasLeggings || hasChestplate, 0);
        if (right != null) drawBundle(model, right, hasLeggings || hasChestplate, 1);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
    }

    private static boolean hasCape(EntityPlayer player) {
        return player instanceof AbstractClientPlayer client && client.func_152122_n() && !client.getHideCape();
    }

    private static void drawQuiver(ModelBiped model, ItemStack quiver, float distance) {
        GL11.glPushMatrix();
        model.bipedBody.postRender(PIXEL);
        GL11.glTranslatef(0, 5.5F * PIXEL, distance * PIXEL);
        // The feathers behind the right shoulder.
        GL11.glScalef(-0.75F, -0.75F, 1.6F);
        GL11.glFrontFace(GL11.GL_CW);
        GL11.glScalef(-1, 1, 1);
        GL11.glFrontFace(GL11.GL_CCW);
        GL11.glRotatef(180, 0, 1, 0);
        HeldItemTransforms.renderSprite(quiver, quiver.getIconIndex());
        GL11.glPopMatrix();
    }

    /** Both on the right side of the belt, across from the lantern: one in front, one behind. */
    private static void drawBundle(ModelBiped model, ItemStack bundle, boolean hasArmor, int number) {
        GL11.glPushMatrix();
        model.bipedBody.postRender(PIXEL);
        GL11.glTranslatef(-5.4F * PIXEL, 13 * PIXEL, (number == 0 ? -1 : 1) * (hasArmor ? 3.6F : 2.6F) * PIXEL);
        if (number == 1) GL11.glRotatef(180, 0, 1, 0);
        GL11.glScalef(-0.4F, -0.4F, 0.8F);
        GL11.glFrontFace(GL11.GL_CW);
        GL11.glScalef(-1, 1, 1);
        GL11.glFrontFace(GL11.GL_CCW);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        HeldItemTransforms.renderSprite(bundle, bundle.getIconIndex());
        GL11.glPopMatrix();
    }

    private void drawLantern(ModelBiped model, ItemStack lantern, boolean hasArmor) {
        Block block = Block.getBlockFromItem(lantern.getItem());
        GL11.glPushMatrix();
        model.bipedBody.postRender(PIXEL);
        GL11.glTranslatef((hasArmor ? 6 : 5) * PIXEL, 12 * PIXEL, 0);
        // It swings with the leg.
        GL11.glRotatef((float) Math.toDegrees(model.bipedLeftLeg.rotateAngleX) * 0.3F, 1, 0, 0);
        GL11.glTranslatef(0, 2 * PIXEL, 0);
        GL11.glScalef(0.45F, -0.45F, -0.45F);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        this.blocks.renderBlockAsItem(block, lantern.getItemDamage(), 1);
        GL11.glPopMatrix();
    }
}
