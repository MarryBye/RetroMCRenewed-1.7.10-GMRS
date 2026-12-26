package com.marrybye.retromcrenewed.mixins.early.nether;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.util.AxisAlignedBB;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.common.mount.IChestMount;
import com.marrybye.retromcrenewed.common.mount.MountGuis;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityHappyGhast;

@Mixin(NetHandlerPlayServer.class)
public abstract class NetHandlerPlayServerMixin {

    @Unique
    private static final int nether$OPEN_MOUNT = 7;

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

    /** The key of the inventory; the game knows it only for horses. */
    @Inject(method = "processEntityAction", at = @At("TAIL"))
    private void nether$openMount(C0BPacketEntityAction packet, CallbackInfo ci) {
        Entity mount = this.playerEntity.ridingEntity;
        if (packet.func_149513_d() == nether$OPEN_MOUNT && mount instanceof IChestMount
            && !(mount instanceof EntityHorse)) MountGuis.open(this.playerEntity, mount);
    }
}
