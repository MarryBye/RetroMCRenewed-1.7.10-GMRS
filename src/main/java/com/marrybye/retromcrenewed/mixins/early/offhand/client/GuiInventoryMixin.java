package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/** The window of 26.4, which has the slot for the second hand. */
@Mixin(GuiInventory.class)
public class GuiInventoryMixin {

    @Unique
    private static final ResourceLocation offhand$TEXTURE = new ResourceLocation(
        "retromcrenewed",
        "textures/gui/container/inventory.png");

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
}
