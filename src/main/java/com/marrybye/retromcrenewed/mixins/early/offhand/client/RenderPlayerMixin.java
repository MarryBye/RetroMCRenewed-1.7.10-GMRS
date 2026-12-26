package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderPlayerEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.offhand.client.Hands;
import com.marrybye.retromcrenewed.modules.offhand.client.OffhandLayer;

@Mixin(RenderPlayer.class)
public class RenderPlayerMixin {

    @Unique
    private static final String offhand$RENDER = "doRender(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDFF)V";
    @Unique
    private static final String offhand$ITEMS = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V";

    @Shadow
    public ModelBiped modelBipedMain;
    @Shadow
    public ModelBiped modelArmorChestplate;
    @Shadow
    public ModelBiped modelArmor;

    @Unique
    private boolean offhand$showItem;

    /**
     * The model keeps the pose of the player it was drawn for last, which may have been sitting, sneaking or shooting.
     * 26.4 resets the arm too.
     */
    @Inject(method = "renderFirstPersonArm", at = @At("HEAD"))
    private void offhand$resetArm(EntityPlayer player, CallbackInfo ci) {
        this.modelBipedMain.isRiding = this.modelBipedMain.isSneak = this.modelBipedMain.aimedBow = false;
        this.modelBipedMain.heldItemRight = this.modelBipedMain.heldItemLeft = 0;
    }

    /** The flags of the model are those of the hand that does something. ModelBipedMixin gives them to its arm. */
    @ModifyExpressionValue(
        method = offhand$RENDER,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/InventoryPlayer;getCurrentItem()Lnet/minecraft/item/ItemStack;"))
    private ItemStack offhand$getItem(ItemStack held, @Local(argsOnly = true) AbstractClientPlayer player) {
        return Hands.isOffhandPose(player) ? Offhand.getItem(player) : held;
    }

    @Inject(
        method = offhand$RENDER,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V"))
    private void offhand$holdOther(AbstractClientPlayer player, double x, double y, double z, float yaw,
        float partialTicks, CallbackInfo ci) {
        ItemStack other = Hands.isOffhandPose(player) ? Offhand.getMainItem(player) : Offhand.getItem(player);
        this.modelBipedMain.heldItemLeft = this.modelArmor.heldItemLeft = this.modelArmorChestplate.heldItemLeft = other
            != null ? 1 : 0;
    }

    @Inject(method = offhand$RENDER, at = @At("RETURN"))
    private void offhand$release(AbstractClientPlayer player, double x, double y, double z, float yaw,
        float partialTicks, CallbackInfo ci) {
        this.modelBipedMain.heldItemLeft = this.modelArmor.heldItemLeft = this.modelArmorChestplate.heldItemLeft = 0;
    }

    @WrapMethod(method = "renderFirstPersonArm")
    private void offhand$renderArm(EntityPlayer player, Operation<Void> original) {
        Hands.drawArm(() -> original.call(player));
    }

    @WrapMethod(method = offhand$ITEMS)
    private void offhand$renderItems(AbstractClientPlayer player, float partialTicks, Operation<Void> original) {
        this.offhand$showItem = false;
        Hands.draw(player, false, () -> original.call(player, partialTicks));
        if (this.offhand$showItem) OffhandLayer.render((RenderPlayer) (Object) this, player);
    }

    /** Nothing is shown when a mod has cancelled the event or hides the item. */
    @Inject(
        method = offhand$ITEMS,
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V", ordinal = 0, remap = false))
    private void offhand$isShown(AbstractClientPlayer player, float partialTicks, CallbackInfo ci,
        @Local RenderPlayerEvent.Specials.Pre event) {
        this.offhand$showItem = event.renderItem;
    }

    /** The other hand holds a loaded crossbow, or this one a worn spyglass. */
    @ModifyExpressionValue(
        method = offhand$ITEMS,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/InventoryPlayer;getCurrentItem()Lnet/minecraft/item/ItemStack;"))
    private ItemStack offhand$hideBlocked(ItemStack held, @Local(argsOnly = true) AbstractClientPlayer player) {
        return Hands.isBlocked(player, false) || Offhand.isTaken(player, false) ? null : held;
    }

    /** A fishing player holds a stick in 1.7.10, but only in the hand with the rod. */
    @ModifyExpressionValue(
        method = offhand$ITEMS,
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/entity/AbstractClientPlayer;fishEntity:Lnet/minecraft/entity/projectile/EntityFishHook;"))
    private EntityFishHook offhand$getHook(EntityFishHook hook, @Local(argsOnly = true) AbstractClientPlayer player) {
        return OffhandLayer.hasRod(player) ? hook : null;
    }
}
