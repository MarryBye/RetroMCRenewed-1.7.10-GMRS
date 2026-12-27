package com.marrybye.retromcrenewed.mixins.early.boats;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBoat;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.registry.BoatWoods;
import com.marrybye.retromcrenewed.modules.boats.BoatPlacing;
import com.marrybye.retromcrenewed.modules.boats.BoatsConfig;

@Mixin(ItemBoat.class)
public abstract class ItemBoatMixin {

    @Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
    private void boats$place(ItemStack stack, World world, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
        if (BoatsConfig.replaceOldBoats)
            cir.setReturnValue(BoatPlacing.use(stack, world, player, BoatWoods.oak(), false));
    }
}
