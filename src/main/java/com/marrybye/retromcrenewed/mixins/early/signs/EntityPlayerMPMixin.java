package com.marrybye.retromcrenewed.mixins.early.signs;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.sign.SignData;
import com.marrybye.retromcrenewed.modules.signs.SignEditing;

@Mixin(EntityPlayerMP.class)
public abstract class EntityPlayerMPMixin {

    /** The packet of 1.7.10 has no side, and arrives before the client knows what the sign is made of. */
    @Inject(method = "func_146100_a", at = @At("HEAD"), cancellable = true)
    private void signs$open(TileEntity tile, CallbackInfo ci) {
        if (!(tile instanceof TileEntitySign sign)) return;
        SignEditing.open((EntityPlayerMP) (Object) this, sign, SignData.FRONT);
        ci.cancel();
    }
}
