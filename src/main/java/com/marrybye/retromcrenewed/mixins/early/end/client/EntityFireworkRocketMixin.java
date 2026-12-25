package com.marrybye.retromcrenewed.mixins.early.end.client;

import net.minecraft.entity.item.EntityFireworkRocket;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.common.entity.IModernRocket;

@Mixin(EntityFireworkRocket.class)
public abstract class EntityFireworkRocketMixin {

    /** The rocket that pushes a gliding player is only a trail of sparks. */
    @ModifyReturnValue(method = "isInRangeToRenderDist", at = @At("RETURN"))
    private boolean end$hideAttached(boolean inRange) {
        return inRange && !((IModernRocket) this).rocket$isAttached();
    }
}
