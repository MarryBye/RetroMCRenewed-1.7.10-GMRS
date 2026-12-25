package com.marrybye.retromcrenewed.mixins.early.building.client;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.building.DoorSounds;

@Mixin(RenderGlobal.class)
public abstract class RenderGlobalMixin {

    @Shadow
    private WorldClient theWorld;

    @Inject(method = "playAuxSFX", at = @At("HEAD"), cancellable = true)
    private void building$playDoor(EntityPlayer player, int event, int x, int y, int z, int data, CallbackInfo ci) {
        if (event != DoorSounds.EVENT || data == 0) return;
        String sound = DoorSounds.getEvent(this.theWorld.getBlock(x, y, z), data == DoorSounds.OPEN);
        if (sound == null) return;
        float pitch = this.theWorld.rand.nextFloat() * 0.1F + 0.9F;
        this.theWorld.playSound(x + 0.5D, y + 0.5D, z + 0.5D, sound, 1, pitch, false);
        ci.cancel();
    }
}
