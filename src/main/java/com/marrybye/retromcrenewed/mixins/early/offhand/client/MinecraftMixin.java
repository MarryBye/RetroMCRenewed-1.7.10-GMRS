package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemEnderEye;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemExpBottle;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.offhand.client.Hands;
import com.marrybye.retromcrenewed.modules.offhand.client.SecondItemRenderer;

/** Minecraft.startUseItem of 26.4: the second hand is used when the main hand has nothing to do. */
@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Shadow
    public EntityClientPlayerMP thePlayer;
    @Shadow
    public MovingObjectPosition objectMouseOver;

    @Unique
    private boolean offhand$done;

    @WrapMethod(method = "func_147121_ag")
    private void offhand$useHands(Operation<Void> original) {
        this.offhand$done = false;
        // A loaded crossbow is shot, whatever the other hand holds.
        if (Hands.isBlocked(this.thePlayer, false)) {
            Offhand.run(this.thePlayer, original::call);
            return;
        }
        if (Hands.isBlocked(this.thePlayer, true)) {
            original.call();
            return;
        }
        ItemStack main = this.thePlayer.inventory.getCurrentItem();
        int swing = this.thePlayer.swingProgressInt;
        original.call();
        boolean swung = this.thePlayer.isSwingInProgress && this.thePlayer.swingProgressInt < swing;
        if (this.offhand$done || swung
            || this.thePlayer.isUsingItem()
            || Offhand.getItem(this.thePlayer) == null
            || GameModes.isSpectator(this.thePlayer)
            || main != null && offhand$takesClick(main.getItem(), main)) return;
        Offhand.run(this.thePlayer, original::call);
    }

    /** Vanilla counts from the end of the container, where our slots are now, so the server never got the block. */
    @ModifyArg(
        method = "func_147112_ai",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;sendSlotPacket(Lnet/minecraft/item/ItemStack;I)V"),
        index = 1)
    private int offhand$getHotbarSlot(int slot) {
        return 36 + this.thePlayer.inventory.currentItem;
    }

    @Inject(method = "func_147116_af", at = @At("HEAD"), cancellable = true)
    private void offhand$blockAttack(CallbackInfo ci) {
        if (Hands.isBlocked(this.thePlayer, false)) ci.cancel();
    }

    @ModifyVariable(method = "func_147115_a", at = @At("HEAD"), argsOnly = true)
    private boolean offhand$blockMining(boolean isMining) {
        return isMining && !Hands.isBlocked(this.thePlayer, false);
    }

    /** Items that end the click in 26.4, although the methods of 1.7.10 do not tell it. */
    @Unique
    private boolean offhand$takesClick(Item item, ItemStack stack) {
        // A block that does not fit here is not replaced by the one in the other hand.
        if (item instanceof ItemBlock) return this.objectMouseOver != null
            && this.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
        // In creative mode their number stays the same.
        return item instanceof ItemEnderPearl || item instanceof ItemSnowball
            || item instanceof ItemEgg
            || item instanceof ItemExpBottle
            || item instanceof ItemEnderEye
            || item instanceof ItemPotion && ItemPotion.isSplash(stack.getItemDamage());
    }

    @ModifyExpressionValue(
        method = "func_147121_ag",
        at = { @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;interactWithEntitySendPacket(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/entity/Entity;)Z"),
            @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;onPlayerRightClick(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;IIIILnet/minecraft/util/Vec3;)Z"),
            @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;sendUseItem(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;)Z") })
    private boolean offhand$remember(boolean done) {
        this.offhand$done |= done;
        return done;
    }

    @ModifyExpressionValue(
        method = "func_147121_ag",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/renderer/EntityRenderer;itemRenderer:Lnet/minecraft/client/renderer/ItemRenderer;"))
    private ItemRenderer offhand$getRenderer(ItemRenderer renderer) {
        return Offhand.isActive(this.thePlayer) ? SecondItemRenderer.get() : renderer;
    }
}
