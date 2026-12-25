package com.marrybye.retromcrenewed.mixins.early.building;

import net.minecraft.entity.item.EntityFallingBlock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.building.block.BlockConcretePowder;

@Mixin(EntityFallingBlock.class)
public class EntityFallingBlockMixin {

    /** Falling blocks are only drawn as such after the block that they come from is gone, in the first tick. */
    @Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true)
    private void building$harden(CallbackInfo ci) {
        EntityFallingBlock self = (EntityFallingBlock) (Object) this;
        if (self.field_145812_b > 0 && BlockConcretePowder.hardenFalling(self)) ci.cancel();
    }
}
