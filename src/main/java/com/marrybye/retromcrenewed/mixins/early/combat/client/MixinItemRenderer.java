package com.marrybye.retromcrenewed.mixins.early.combat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.api.combat.ICombatPlayer;
import com.marrybye.retromcrenewed.modules.combat.CombatConfig;
import com.marrybye.retromcrenewed.modules.combat.IPiercingWeapon;
import com.marrybye.retromcrenewed.modules.combat.client.CombatClientModule;
import com.marrybye.retromcrenewed.modules.combat.item.ItemShield;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
@Mixin(ItemRenderer.class)
public abstract class MixinItemRenderer {

    @Shadow
    private Minecraft mc;

    @Shadow
    private ItemStack itemToRender;

    @Shadow
    private float equippedProgress;

    @Shadow
    private float prevEquippedProgress;

    @Shadow
    private int equippedItemSlot;

    @Inject(method = "updateEquippedItem", at = @At("HEAD"), cancellable = true)
    private void combat$onUpdateEquippedItem(CallbackInfo ci) {
        boolean isMainHandRenderer = this.mc != null && this.mc.entityRenderer != null
            && (Object) this == this.mc.entityRenderer.itemRenderer;
        if (!isMainHandRenderer || !CombatConfig.enableAttackCooldown || !CombatConfig.enableItemReequipAnimation) {
            return;
        }
        if (this.mc.thePlayer == null) {
            return;
        }

        this.prevEquippedProgress = this.equippedProgress;
        EntityClientPlayerMP player = this.mc.thePlayer;
        ItemStack currentItem = player.inventory.getCurrentItem();
        int currentSlot = player.inventory.currentItem;

        boolean sameSlot = this.equippedItemSlot == currentSlot;
        boolean sameItem;
        if (currentItem == null && this.itemToRender == null) {
            sameItem = true;
        } else if (currentItem != null && this.itemToRender != null && currentItem != this.itemToRender) {
            if (sameDisplayItem(currentItem, this.itemToRender)) {
                this.itemToRender = currentItem;
                this.equippedItemSlot = currentSlot;
                sameItem = true;
            } else {
                sameItem = false;
            }
        } else {
            sameItem = sameSlot && currentItem == this.itemToRender;
        }

        if (!sameSlot && currentItem == null && this.itemToRender == null) {
            this.equippedItemSlot = currentSlot;
            sameItem = true;
        }

        float targetProgress = 0.0F;
        if (sameItem) {
            // 26.4 only lowers the hand when the item changes; with these the attack itself has to be seen.
            boolean piercing = currentItem != null && currentItem.getItem() instanceof IPiercingWeapon;
            if (player instanceof ICombatPlayer && !piercing) {
                float charge = ((ICombatPlayer) player).getCooledAttackStrength(1.0F);
                targetProgress = charge * charge * charge;
            } else {
                targetProgress = 1.0F;
            }
        }

        float step = 0.4F;
        float diff = targetProgress - this.equippedProgress;
        diff = MathHelper.clamp_float(diff, -step, step);
        this.equippedProgress += diff;

        if (this.equippedProgress < 0.1F) {
            this.itemToRender = currentItem;
            this.equippedItemSlot = currentSlot;
        }

        ci.cancel();
    }

    private static boolean sameDisplayItem(ItemStack a, ItemStack b) {
        // Durability and NBT change while a tool is used (Tinkers' Construct, energy items) and, as in vanilla, must
        // not
        // replay the equip animation.
        return a.getItem() == b.getItem() && (a.getItem()
            .isDamageable() || a.getItemDamage() == b.getItemDamage());
    }

    @WrapOperation(
        method = "renderItemInFirstPerson",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;getItemUseAction()Lnet/minecraft/item/EnumAction;"))
    private EnumAction combat$suppressSwordBlockForShield(ItemStack stack, Operation<EnumAction> original) {
        if (stack != null && stack.getItem() instanceof ItemShield) {
            return EnumAction.none;
        }
        return stack != null ? original.call(stack) : EnumAction.none;
    }

    @WrapOperation(
        method = "renderItemInFirstPerson",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V"))
    private void combat$animateSweep(ItemRenderer renderer, EntityLivingBase entity, ItemStack stack, int pass,
        net.minecraftforge.client.IItemRenderer.ItemRenderType type, Operation<Void> original) {
        boolean mainRenderer = this.mc != null && this.mc.entityRenderer != null
            && (Object) this == this.mc.entityRenderer.itemRenderer;
        float progress = mainRenderer
            && type == net.minecraftforge.client.IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON
                ? CombatClientModule.getSweepAnimationProgress(1.0F)
                : 0.0F;
        if (progress <= 0.0F) {
            original.call(renderer, entity, stack, pass, type);
            return;
        }
        float arc = (float) Math.sin(progress * Math.PI);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef((-0.35F + 0.70F * progress) * arc, 0.12F * arc, -0.18F * arc);
            GL11.glRotatef(-25.0F * arc, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(35.0F * (progress * 2.0F - 1.0F) * arc, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-30.0F * arc, 0.0F, 0.0F, 1.0F);
            original.call(renderer, entity, stack, pass, type);
        } finally {
            GL11.glPopMatrix();
        }
    }
}
