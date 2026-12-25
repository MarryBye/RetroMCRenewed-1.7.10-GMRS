package com.marrybye.retromcrenewed.mixins.early.hud.client;

import net.minecraft.client.renderer.InventoryEffectRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.hud.client.HudConfig;

@Mixin(InventoryEffectRenderer.class)
public abstract class InventoryEffectRendererMixin {

    /** Without effects the inventory stays in the middle, and vanilla does not draw them. */
    @ModifyExpressionValue(method = "initGui", at = @At(value = "INVOKE", target = "Ljava/util/Collection;isEmpty()Z"))
    private boolean hud$hasNoEffects(boolean none) {
        return none || HudConfig.compactInventoryEffects;
    }
}
