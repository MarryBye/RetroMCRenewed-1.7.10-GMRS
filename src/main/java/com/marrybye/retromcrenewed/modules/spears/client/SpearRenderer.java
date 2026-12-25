package com.marrybye.retromcrenewed.modules.spears.client;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.render.HandMirror;
import com.marrybye.retromcrenewed.common.client.render.HeldItemTransforms;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.spears.ItemSpear;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** The long spear in the hand, with the model spear_in_hand and the animations of 26.4. */
public final class SpearRenderer implements IItemRenderer {

    private float partialTicks;

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        this.partialTicks = event.renderTickTime;
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        EntityLivingBase holder = data.length > 1 && data[1] instanceof EntityLivingBase living ? living : null;
        GL11.glPushMatrix();
        if (type == ItemRenderType.EQUIPPED) {
            HeldItemTransforms.undoThirdPerson();
            HeldItemTransforms.moveToHand();
            if (holder != null) this.applyThirdPerson(holder, stack);
            applyDisplay(5, 270, -40, 0, 2, 2, 1.7F, 0.85F);
        } else {
            HeldItemTransforms.undoFirstPerson();
            if (holder != null) this.applyFirstPerson(holder, stack);
            applyDisplay(-20, 90, -35, 3.13F, 2, 0.13F, 1.36F, 0.68F);
        }
        HeldItemTransforms.renderSprite(stack, ((ItemSpear) stack.getItem()).getHandIcon());
        GL11.glPopMatrix();
    }

    private static void applyDisplay(float rotX, float rotY, float rotZ, float x, float y, float z, float scale,
        float depth) {
        HeldItemTransforms.applyDisplay(rotX, rotY, rotZ, x, y, z, 1);
        GL11.glScalef(scale, scale, depth);
    }

    private float getSwing(EntityLivingBase holder) {
        return Offhand.isSwinging(holder) == isLeft(holder) ? holder.getSwingProgress(this.partialTicks) : 0;
    }

    private static boolean isLeft(EntityLivingBase holder) {
        return HandMirror.isLeft() || holder instanceof EntityPlayer player && Offhand.isActive(player);
    }

    private void applyThirdPerson(EntityLivingBase holder, ItemStack stack) {
        float swing = this.getSwing(holder);
        SpearPose.applyThirdPersonStab(swing);
        float ticks = SpearUse.getTicks(holder, this.partialTicks);
        if (ticks > 0) new SpearPose(ItemSpear.of(stack).stats, ticks)
            .applyThirdPerson(swing, SpearUse.getTicksSinceHit(holder, this.partialTicks));
    }

    private void applyFirstPerson(EntityLivingBase holder, ItemStack stack) {
        float ticks = SpearUse.getTicks(holder, this.partialTicks);
        if (ticks <= 0) SpearPose.applyFirstPersonStab(this.getSwing(holder));
        else new SpearPose(ItemSpear.of(stack).stats, ticks - 1)
            .applyFirstPerson(SpearUse.getTicksSinceHit(holder, this.partialTicks));
    }
}
