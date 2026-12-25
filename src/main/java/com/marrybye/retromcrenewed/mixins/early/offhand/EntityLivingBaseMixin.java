package com.marrybye.retromcrenewed.mixins.early.offhand;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.entity.Offhand;

@Mixin(EntityLivingBase.class)
public class EntityLivingBaseMixin {

    @Inject(
        method = "swingItem",
        at = @At(
            value = "FIELD",
            opcode = Opcodes.PUTFIELD,
            target = "Lnet/minecraft/entity/EntityLivingBase;isSwingInProgress:Z"))
    private void offhand$swing(CallbackInfo ci) {
        if ((Object) this instanceof EntityPlayer player)
            ((Offhand.User) player).offhand$setSwinging(Offhand.isActive(player));
    }

    /** 3 is the swing of the second hand in 26.4, too. */
    @ModifyArg(
        method = "swingItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/play/server/S0BPacketAnimation;<init>(Lnet/minecraft/entity/Entity;I)V"),
        index = 1)
    private int offhand$sendSwing(int type) {
        return (Object) this instanceof EntityPlayer player && Offhand.isActive(player) ? 3 : type;
    }
}
