package com.marrybye.retromcrenewed.mixins.early.offhand;

import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.common.entity.Offhand;

/** The hand is sent in a free bit of the place that was clicked, which has values up to 16. */
@Mixin(C08PacketPlayerBlockPlacement.class)
public class C08PacketPlayerBlockPlacementMixin implements Offhand.Action {

    @Unique
    private static final int offhand$FLAG = 0x80;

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
            ordinal = 2,
            remap = false))
    private int offhand$write(int value) {
        return this.offhand$offhand ? value | offhand$FLAG : value & ~offhand$FLAG;
    }

    @ModifyExpressionValue(
        method = "readPacketData",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/PacketBuffer;readUnsignedByte()S",
            ordinal = 2,
            remap = false))
    private short offhand$read(short value) {
        this.offhand$offhand = (value & offhand$FLAG) != 0;
        return (short) (value & ~offhand$FLAG);
    }
}
