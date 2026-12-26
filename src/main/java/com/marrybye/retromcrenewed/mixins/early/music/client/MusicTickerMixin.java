package com.marrybye.retromcrenewed.mixins.early.music.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.music.client.LowPass;
import com.marrybye.retromcrenewed.modules.music.client.MusicConfig;
import com.marrybye.retromcrenewed.modules.music.client.MusicPlayer;
import com.marrybye.retromcrenewed.modules.music.client.MusicSound;

@Mixin(MusicTicker.class)
public abstract class MusicTickerMixin {

    @Shadow
    @Final
    private Minecraft field_147677_b;
    @Shadow
    private ISound field_147678_c;

    @Inject(method = "update", at = @At("HEAD"), cancellable = true)
    private void music$play(CallbackInfo ci) {
        LowPass.release();
        if (!MusicConfig.modernMusic) {
            MusicPlayer.stop();
            return;
        }
        if (this.field_147678_c != null) {
            this.field_147677_b.getSoundHandler()
                .stopSound(this.field_147678_c);
            this.field_147678_c = null;
        }
        MusicPlayer.tick();
        ci.cancel();
    }

    @WrapOperation(
        method = "update",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/audio/PositionedSoundRecord;func_147673_a(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraft/client/audio/PositionedSoundRecord;"))
    private PositionedSoundRecord music$muffle(ResourceLocation sound, Operation<PositionedSoundRecord> original) {
        return new MusicSound(sound);
    }
}
