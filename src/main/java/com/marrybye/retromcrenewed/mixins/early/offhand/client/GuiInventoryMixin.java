package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.common.client.gui.Clip;

/** The window of 26.4, which has the slot for the second hand. */
@Mixin(GuiInventory.class)
public abstract class GuiInventoryMixin extends InventoryEffectRenderer {

    @Unique
    private static final ResourceLocation offhand$TEXTURE = new ResourceLocation(
        "retromcrenewed",
        "textures/gui/container/inventory.png");

    private GuiInventoryMixin(Container container) {
        super(container);
    }

    @ModifyArg(
        method = "drawGuiContainerBackgroundLayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"))
    private ResourceLocation offhand$getTexture(ResourceLocation texture) {
        return offhand$TEXTURE;
    }

    @ModifyExpressionValue(
        method = "drawGuiContainerForegroundLayer",
        at = @At(value = "CONSTANT", args = "intValue=86"))
    private int offhand$getTitleX(int x) {
        return 97;
    }

    @ModifyExpressionValue(
        method = "drawGuiContainerForegroundLayer",
        at = @At(value = "CONSTANT", args = "intValue=16"))
    private int offhand$getTitleY(int y) {
        return 6;
    }

    /** InventoryScreen.extractEntityInInventoryFollowsMouse of 26.4 keeps the model inside of its frame. */
    @WrapOperation(
        method = "drawGuiContainerBackgroundLayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/inventory/GuiInventory;func_147046_a(IIIFFLnet/minecraft/entity/EntityLivingBase;)V"))
    private void offhand$clipModel(int x, int y, int scale, float mouseX, float mouseY, EntityLivingBase entity,
        Operation<Void> original) {
        Clip.draw(this.guiLeft + 26, this.guiTop + 8, 49, 70, () -> original.call(x, y, scale, mouseX, mouseY, entity));
    }
}
