package com.marrybye.retromcrenewed.mixins.early.offhand;

import net.minecraft.network.play.client.C02PacketUseEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.common.entity.Offhand;

/** The hand is sent in a free bit of the action. */
@Mixin(C02PacketUseEntity.class)
public class C02PacketUseEntityMixin implements Offhand.Action {

    @Unique
    private static final int offhand$FLAG = 0x40;

    @Unique
    private boolean offhand$offhand;

    @Override
    public boolean offhand$isOffhand() {
        return this.offhand$offhand;
    }

    @Override
    public void offhand$setOffhand() {
        this.offhand$offhand = true;
    }

    @ModifyArg(
        method = "writePacketData",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/PacketBuffer;writeByte(I)Lio/netty/buffer/ByteBuf;",
            ordinal = 0,
            remap = false))
    private int offhand$write(int value) {
        return this.offhand$offhand ? value | offhand$FLAG : value & ~offhand$FLAG;
    }

    @ModifyExpressionValue(
        method = "readPacketData",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/PacketBuffer;readByte()B",
            ordinal = 0,
            remap = false))
    private byte offhand$read(byte value) {
        this.offhand$offhand = (value & offhand$FLAG) != 0;
        return (byte) (value & ~offhand$FLAG);
    }
}
