package com.marrybye.retromcrenewed.mixins.early.materials.client;

import net.minecraft.entity.passive.EntityHorse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.materials.HorseArmor;

@Mixin(EntityHorse.class)
public abstract class EntityHorseMixin {

    @ModifyExpressionValue(
        method = "setHorseTexturePaths",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/passive/EntityHorse;horseArmorTextures:[Ljava/lang/String;"))
    private String[] materials$getTextures(String[] textures) {
        return HorseArmor.addTextures(textures);
    }

    @ModifyExpressionValue(
        method = "setHorseTexturePaths",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/passive/EntityHorse;field_110273_bx:[Ljava/lang/String;"))
    private String[] materials$getTextureIds(String[] ids) {
        return HorseArmor.addTextureIds(ids);
    }
}
