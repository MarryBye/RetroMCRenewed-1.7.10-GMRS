package com.marrybye.retromcrenewed.mixins.late.combat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Pseudo
@Mixin(targets = "tconstruct.items.tools.Cleaver", remap = false)
public abstract class MixinCleaver {

    @WrapOperation(
        method = { "onUpdate", "func_77663_a" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;addPotionEffect(Lnet/minecraft/potion/PotionEffect;)V",
            remap = true),
        remap = false)
    private void combat$suppressCleaverFatigue(EntityPlayer player, PotionEffect effect, Operation<Void> original) {
        if (effect != null && effect.getPotionID() == Potion.digSlowdown.id) {
            return;
        }
        original.call(player, effect);
    }
}
