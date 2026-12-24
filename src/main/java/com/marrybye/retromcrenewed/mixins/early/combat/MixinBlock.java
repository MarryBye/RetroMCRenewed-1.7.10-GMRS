package com.marrybye.retromcrenewed.mixins.early.combat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockIce;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.combat.CombatConfig;

/** BlockIce overrides harvestBlock without calling super, so it needs the same hook. */
@Mixin({ Block.class, BlockIce.class })
public abstract class MixinBlock {

    @WrapOperation(
        method = "harvestBlock",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;addExhaustion(F)V"))
    private void combat$modernMiningExhaustion(EntityPlayer player, float exhaustion, Operation<Void> original) {
        if (CombatConfig.enableModernHungerExhaustion && exhaustion == 0.025F) {
            exhaustion = 0.005F;
        }
        original.call(player, exhaustion);
    }
}
