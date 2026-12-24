package com.marrybye.retromcrenewed.mixins.early.text.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.text.client.TextConfig;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    public GameSettings gameSettings;

    /**
     * Languages no longer need the small font. Without this they would also be limited to even GUI scales, on which its
     * letters are sharp.
     */
    @ModifyReturnValue(method = "func_152349_b", at = @At("RETURN"))
    private boolean text$isUnicode(boolean unicode) {
        return TextConfig.modernFont ? this.gameSettings.forceUnicodeFont : unicode;
    }
}
