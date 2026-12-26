package com.marrybye.retromcrenewed.mixins.early.ocean.client;

import net.minecraft.client.renderer.tileentity.RenderItemFrame;
import net.minecraft.init.Items;
import net.minecraft.item.Item;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.common.item.ICartographyMap;

/** Our maps fill an item frame like the vanilla one, and are no icons in it. */
@Mixin(RenderItemFrame.class)
public class RenderItemFrameMixin {

    @ModifyExpressionValue(
        method = { "doRender(Lnet/minecraft/entity/item/EntityItemFrame;DDDFF)V", "func_82402_b" },
        at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getItem()Lnet/minecraft/item/Item;"))
    private Item ocean$showMap(Item item) {
        return item instanceof ICartographyMap ? Items.filled_map : item;
    }
}
