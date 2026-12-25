package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.common.sign.ISignTile;
import com.marrybye.retromcrenewed.common.sign.SignData;

@Mixin(TileEntitySign.class)
public abstract class TileEntitySignMixin extends TileEntity implements ISignTile {

    @Unique
    private final SignData common$data = new SignData();

    /** Whether packets may change the text. */
    @Shadow
    private boolean field_145916_j;

    @Override
    public SignData common$getSignData() {
        return this.common$data;
    }

    @Inject(method = "readFromNBT", at = @At("RETURN"))
    private void common$read(NBTTagCompound tag, CallbackInfo ci) {
        this.common$data.read(tag);
    }

    @Inject(method = "writeToNBT", at = @At("RETURN"))
    private void common$write(NBTTagCompound tag, CallbackInfo ci) {
        this.common$data.write(tag);
    }

    /** Since 1.8 the width of the board limits the text of a sign, and not the number of letters. */
    @ModifyExpressionValue(method = "readFromNBT", at = @At(value = "CONSTANT", args = "intValue=15"))
    private int common$longerLines(int limit) {
        return SignData.MAX_LENGTH;
    }

    /** The packet of signs in 1.7.10 only has four lines. This one arrives at {@link #onDataPacket}. */
    @Inject(method = "getDescriptionPacket", at = @At("HEAD"), cancellable = true)
    private void common$sendEverything(CallbackInfoReturnable<Packet> cir) {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        cir.setReturnValue(new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag));
    }

    @Override
    public void onDataPacket(NetworkManager manager, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
        this.field_145916_j = true;
    }
}
