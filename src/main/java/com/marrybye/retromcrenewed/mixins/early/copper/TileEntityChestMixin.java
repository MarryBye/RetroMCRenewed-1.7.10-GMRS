package com.marrybye.retromcrenewed.mixins.early.copper;

import net.minecraft.tileentity.TileEntityChest;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.marrybye.retromcrenewed.modules.copper.block.TileEntityCopperChest;

@Mixin(TileEntityChest.class)
public abstract class TileEntityChestMixin {

    @ModifyArg(
        method = "updateEntity",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;playSoundEffect(DDDLjava/lang/String;FF)V"),
        index = 3)
    private String copper$creak(String sound) {
        return (Object) this instanceof TileEntityCopperChest chest ? chest.getSound(sound.endsWith("open")) : sound;
    }
}
