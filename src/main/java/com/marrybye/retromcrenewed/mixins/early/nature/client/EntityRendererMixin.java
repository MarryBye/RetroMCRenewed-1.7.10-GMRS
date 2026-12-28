package com.marrybye.retromcrenewed.mixins.early.nature.client;

import net.minecraft.client.renderer.EntityRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.nature.client.Scope;

/** MouseHandler.turnPlayer: the view turns slower behind a spyglass. */
@Mixin(EntityRenderer.class)
public class EntityRendererMixin {

    @ModifyExpressionValue(
        method = { "updateRenderer", "updateCameraAndRender" },
        at = @At(value = "CONSTANT", args = "floatValue=8.0F"))
    private float nature$slowDown(float speed) {
        return Scope.isActive() ? Scope.getTurning() : speed;
    }

    /** The game does not go below a tenth. */
    @ModifyExpressionValue(
        method = "updateFovModifierHand",
        at = @At(value = "CONSTANT", args = "floatValue=0.1F"),
        require = 0)
    private float nature$allowNear(float least) {
        return Scope.isActive() ? Math.min(least, Scope.getFieldOfView()) : least;
    }
}
