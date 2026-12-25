package com.marrybye.retromcrenewed.mixins.early.nether;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.util.AxisAlignedBB;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityHappyGhast;

@Mixin(NetHandlerPlayServer.class)
public abstract class NetHandlerPlayServerMixin {

    @Shadow
    public EntityPlayerMP playerEntity;

    /** 1.7.10 only counts blocks as ground and would kick whoever stands on a happy ghast for flying. */
    @ModifyExpressionValue(
        method = "processPlayer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/WorldServer;checkBlockCollision(Lnet/minecraft/util/AxisAlignedBB;)Z"))
    private boolean nether$standOnGhast(boolean touchesBlock) {
        if (touchesBlock) return true;
        AxisAlignedBB feet = this.playerEntity.boundingBox.addCoord(0, -0.55D, 0);
        return !this.playerEntity.worldObj.getEntitiesWithinAABB(EntityHappyGhast.class, feet)
            .isEmpty();
    }
}
