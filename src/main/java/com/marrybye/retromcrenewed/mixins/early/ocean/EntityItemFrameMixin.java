package com.marrybye.retromcrenewed.mixins.early.ocean;

import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.init.Items;
import net.minecraft.item.Item;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.common.item.ICartographyMap;

/** The mark of the frame disappears from our maps as well when they are taken out. */
@Mixin(EntityItemFrame.class)
public class EntityItemFrameMixin {

    @ModifyExpressionValue(
        method = "removeFrameFromMap",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getItem()Lnet/minecraft/item/Item;"))
    private Item ocean$isMap(Item item) {
        return item instanceof ICartographyMap ? Items.filled_map : item;
    }
}
