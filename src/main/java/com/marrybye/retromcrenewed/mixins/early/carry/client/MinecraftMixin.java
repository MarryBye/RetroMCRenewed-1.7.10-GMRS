package com.marrybye.retromcrenewed.mixins.early.carry.client;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.modules.carry.client.CarryControls;

/** After the mixin of the second hand, so that neither hand sees these clicks. */
@Mixin(value = Minecraft.class, priority = 1100)
public class MinecraftMixin {

    @WrapMethod(method = "func_147121_ag")
    private void carry$use(Operation<Void> original) {
        if (!CarryControls.use()) original.call();
    }

    @WrapMethod(method = "func_147116_af")
    private void carry$attack(Operation<Void> original) {
        if (!CarryControls.isBusy()) original.call();
    }

    @WrapMethod(method = "func_147115_a")
    private void carry$mine(boolean isMining, Operation<Void> original) {
        original.call(isMining && !CarryControls.isBusy());
    }

    @WrapMethod(method = "func_147112_ai")
    private void carry$pickBlock(Operation<Void> original) {
        if (!CarryControls.isBusy()) original.call();
    }
}
