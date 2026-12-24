package com.marrybye.retromcrenewed.mixins.early.building;

import net.minecraft.village.Village;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.building.WoodenBlocks;

/** Villages keep doors of all woods. */
@Mixin(Village.class)
public abstract class MixinVillage {

    @Shadow
    private World worldObj;

    @Inject(method = "isBlockDoor", at = @At("HEAD"), cancellable = true)
    private void village$acceptAllWoods(int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(WoodenBlocks.isWoodenDoor(this.worldObj.getBlock(x, y, z)));
    }
}
