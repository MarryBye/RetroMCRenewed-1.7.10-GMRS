package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.client.render.HandMirror;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.offhand.client.Hands;
import com.marrybye.retromcrenewed.modules.offhand.client.OneHandedMap;
import com.marrybye.retromcrenewed.modules.offhand.client.SecondItemRenderer;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    @Shadow
    private Minecraft mc;
    @Shadow
    private ItemStack itemToRender;
    @Shadow
    private float equippedProgress;
    @Shadow
    private float prevEquippedProgress;

    @WrapMethod(method = "renderItemInFirstPerson")
    private void offhand$renderHands(float partialTicks, Operation<Void> original) {
        if ((Object) this != this.mc.entityRenderer.itemRenderer) {
            original.call(partialTicks);
            return;
        }
        EntityClientPlayerMP player = this.mc.thePlayer;
        if (Hands.isShown(player, false)) {
            GL11.glPushMatrix();
            Hands.draw(player, false, () -> original.call(partialTicks));
            GL11.glPopMatrix();
        }
        ItemRenderer second = SecondItemRenderer.get();
        // An empty second hand is not drawn, but an item that has been taken away sinks first.
        if (((ItemRendererAccessor) second).offhand$getItem() == null || !Hands.isShown(player, true)) return;
        GL11.glPushMatrix();
        Hands.draw(player, true, () -> second.renderItemInFirstPerson(partialTicks));
        GL11.glPopMatrix();
        if (HandMirror.isActive()) HandMirror.stop();
    }

    /** The view already sways with the head, now the hand follows. */
    @Inject(
        method = "renderItemInFirstPerson",
        cancellable = true,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/OpenGlHelper;setLightmapTextureCoords(IFF)V",
            shift = At.Shift.AFTER))
    private void offhand$placeHand(float partialTicks, CallbackInfo ci) {
        boolean second = SecondItemRenderer.is(this);
        ItemStack stack = this.itemToRender;
        boolean map = stack != null && stack.getItem() instanceof ItemMap;
        if (map && (second || Offhand.getItem(this.mc.thePlayer) != null)) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            float height = this.prevEquippedProgress
                + (this.equippedProgress - this.prevEquippedProgress) * partialTicks;
            OneHandedMap.render(stack, second, 1.0F - height, this.mc.thePlayer.getSwingProgress(partialTicks));
            RenderHelper.disableStandardItemLighting();
            ci.cancel();
        } else if (second) {
            HandMirror.start();
        }
    }

    @WrapOperation(
        method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/RenderBlocks;renderBlockAsItem(Lnet/minecraft/block/Block;IF)V"))
    private void offhand$renderBlock(RenderBlocks renderer, Block block, int metadata, float brightness,
        Operation<Void> original, @Local(argsOnly = true) IItemRenderer.ItemRenderType type) {
        HandMirror.drawUnmirrored(() -> {
            // firstperson_lefthand of block/block is turned by 225 degrees, the right one by 45.
            if (HandMirror.isLeft() && type == IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON)
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            original.call(renderer, block, metadata, brightness);
        });
    }

    /** Another place in the hotbar is no other item in the second hand. */
    @ModifyExpressionValue(
        method = "updateEquippedItem",
        at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/InventoryPlayer;currentItem:I"))
    private int offhand$getSlot(int slot) {
        return SecondItemRenderer.is(this) ? 0 : slot;
    }
}
