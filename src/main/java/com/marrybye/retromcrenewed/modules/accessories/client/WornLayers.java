package com.marrybye.retromcrenewed.modules.accessories.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.client.render.HeldItemTransforms;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;
import com.marrybye.retromcrenewed.modules.accessories.Quiver;
import com.marrybye.retromcrenewed.modules.accessories.WornSlot;
import com.marrybye.retromcrenewed.modules.nature.client.SpyglassRenderer;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * What a player wears on the body: the quiver on the back, the belt with everything that hangs on it, the spyglass
 * across the lower back, the satchel at the right hip and the clock at the left wrist.
 */
public final class WornLayers {

    private static final ResourceLocation TEXTURE = new ResourceLocation(
        RetroMCRenewed.MODID,
        "textures/entity/accessories.png");
    private static final float PIXEL = 0.0625F;
    /** How far armour and clothes stand out from the body. */
    private static final float SKIN = 0.35F;
    private static final float LEGGINGS = 0.6F;
    private static final float CHESTPLATE = 1.1F;
    /** From there to the back of a hanging cape. */
    private static final float CAPE = 2;
    private static final int LEATHER = 0xA0683A;

    private final WornModels models = new WornModels();
    /** The parts that have to fit around the clothes, by distance. */
    private final ModelRenderer[] quiverStraps = new ModelRenderer[3];
    private final ModelRenderer[] satchelStraps = new ModelRenderer[3];
    private final ModelRenderer[] belts = new ModelRenderer[3];
    private final ModelRenderer band = this.models.createWristband(-1, false);
    private final ModelRenderer slimBand = this.models.createWristband(-1, true);
    private final RenderBlocks blocks = new RenderBlocks();

    public WornLayers() {
        float[] distances = { SKIN, LEGGINGS, CHESTPLATE };
        for (int i = 0; i < distances.length; i++) {
            this.quiverStraps[i] = this.models.createStrap(true, distances[i]);
            // Over the other one.
            this.satchelStraps[i] = this.models.createStrap(false, distances[i] + 0.05F);
            this.belts[i] = this.models.createBelt(distances[i] + 0.1F);
        }
    }

    @SubscribeEvent
    public void onPlayer(RenderPlayerEvent.Specials.Post event) {
        EntityPlayer player = event.entityPlayer;
        PlayerAccessories worn = PlayerAccessories.get(player);
        if (worn == null || player.isInvisible()) return;
        ModelBiped model = event.renderer.modelBipedMain;
        int clothes = player.getCurrentArmor(2) != null ? 2 : player.getCurrentArmor(1) != null ? 1 : 0;
        float cape = hasCape(player) ? CAPE : 0;
        float distance = clothes == 2 ? CHESTPLATE : clothes == 1 ? LEGGINGS : SKIN;
        ItemStack quiver = worn.getShown(WornSlot.QUIVER);
        ItemStack satchel = worn.getShown(WornSlot.SATCHEL);
        ItemStack lantern = worn.getShown(WornSlot.LANTERN);
        ItemStack bundle = worn.getShown(WornSlot.LEFT_BUNDLE);
        ItemStack oldBundle = worn.getShown(WornSlot.RIGHT_BUNDLE);

        GL11.glPushMatrix();
        model.bipedBody.postRender(PIXEL);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        bind();
        if (quiver != null) {
            this.quiverStraps[clothes].render(PIXEL);
            this.drawQuiver(quiver, 2 + distance + cape);
        }
        if (satchel != null) {
            this.satchelStraps[clothes].render(PIXEL);
            this.drawSatchel(model, 4 + distance);
        }
        // The legs of a sneaking player are in front of the lower end of the body.
        float front = model.isSneak ? 6 : 3.4F;
        if (model.isSneak) GL11.glTranslatef(0, -2 * PIXEL, 0);
        if (worn.getShown(WornSlot.BELT) != null) this.belts[clothes].render(PIXEL);
        // Where the satchel hangs there is no room for it.
        if (bundle != null && satchel == null) this.drawBundle(bundle, model.bipedRightLeg, -5.2F - distance, 0, 90);
        if (bundle != null && satchel != null)
            this.drawBundle(bundle, model.bipedRightLeg, -2.2F, -front - distance, 0);
        if (oldBundle != null) this.drawBundle(oldBundle, model.bipedLeftLeg, 2.2F, -front - distance, 0);
        if (lantern != null) this.drawLantern(model, lantern, 5 + distance);
        if (worn.getShown(WornSlot.SPYGLASS) != null && !worn.isScoping()) drawSpyglass(3 + distance + cape);
        GL11.glPopMatrix();

        ItemStack clock = worn.getShown(WornSlot.CLOCK);
        if (clock != null) this.drawClock(model.bipedLeftArm, clock);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
    }

    private static void bind() {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TEXTURE);
    }

    private static boolean hasCape(EntityPlayer player) {
        return player instanceof AbstractClientPlayer client && client.func_152122_n() && !client.getHideCape();
    }

    /** The more arrows, the more of them look out. */
    private void drawQuiver(ItemStack quiver, float distance) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0, 5.5F * PIXEL, distance * PIXEL);
        // The feathers behind the right shoulder.
        GL11.glRotatef(-30, 0, 0, 1);
        this.models.quiver.render(PIXEL);
        int count = Quiver.count(quiver);
        int most = this.models.arrows.length;
        int shown = Math.min(most, (count * most + Quiver.CAPACITY - 1) / Quiver.CAPACITY + (count > 1 ? 1 : 0));
        GL11.glDisable(GL11.GL_CULL_FACE);
        for (int i = 0; i < shown; i++) this.models.arrows[i].render(PIXEL);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    /** What hangs swings with the leg. */
    private static void swing(ModelRenderer leg) {
        GL11.glRotatef((float) Math.toDegrees(leg.rotateAngleX) * 0.3F, 1, 0, 0);
    }

    private void drawSatchel(ModelBiped model, float distance) {
        GL11.glPushMatrix();
        GL11.glTranslatef(-distance * PIXEL, 10.5F * PIXEL, 0.5F * PIXEL);
        swing(model.bipedRightLeg);
        GL11.glRotatef(-90, 0, 1, 0);
        this.models.satchel.render(PIXEL);
        GL11.glPopMatrix();
    }

    private void drawBundle(ItemStack bundle, ModelRenderer leg, float x, float z, float yaw) {
        int damage = bundle.getItemDamage();
        int color = damage > 0 && damage <= DyeColors.COUNT ? DyeColors.getTint(damage - 1) : LEATHER;
        GL11.glPushMatrix();
        GL11.glTranslatef(x * PIXEL, 11 * PIXEL, z * PIXEL);
        swing(leg);
        GL11.glRotatef(yaw, 0, 1, 0);
        GL11.glScalef(0.9F, 0.9F, 0.9F);
        GL11.glColor3ub((byte) (color >> 16), (byte) (color >> 8), (byte) color);
        this.models.pouch.render(PIXEL);
        GL11.glColor3f(1, 1, 1);
        this.models.pouchString.render(PIXEL);
        GL11.glPopMatrix();
    }

    private void drawLantern(ModelBiped model, ItemStack lantern, float distance) {
        Block block = Block.getBlockFromItem(lantern.getItem());
        GL11.glPushMatrix();
        GL11.glTranslatef(distance * PIXEL, 12 * PIXEL, 0);
        swing(model.bipedLeftLeg);
        GL11.glTranslatef(0, 2 * PIXEL, 0);
        GL11.glScalef(0.45F, -0.45F, -0.45F);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        this.blocks.renderBlockAsItem(block, lantern.getItemDamage(), 1);
        GL11.glPopMatrix();
        bind();
    }

    private static void drawSpyglass(float distance) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0, 10.5F * PIXEL, distance * PIXEL);
        GL11.glRotatef(82, 0, 0, 1);
        SpyglassRenderer.drawModel();
        GL11.glPopMatrix();
        bind();
    }

    private void drawClock(ModelRenderer arm, ItemStack clock) {
        // Slim arms are three pixels wide.
        ModelBox box = arm.cubeList.isEmpty() ? null : (ModelBox) arm.cubeList.get(0);
        boolean isSlim = box != null && box.posX2 - box.posX1 < 3.5F;
        GL11.glPushMatrix();
        arm.postRender(PIXEL);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        bind();
        (isSlim ? this.slimBand : this.band).render(PIXEL);
        GL11.glTranslatef((isSlim ? 2.5F : 3.5F) * PIXEL, 8 * PIXEL, 0);
        GL11.glRotatef(90, 0, 1, 0);
        GL11.glScalef(-0.25F, -0.25F, 0.25F);
        HeldItemTransforms.renderSprite(clock, clock.getIconIndex());
        GL11.glPopMatrix();
    }
}
