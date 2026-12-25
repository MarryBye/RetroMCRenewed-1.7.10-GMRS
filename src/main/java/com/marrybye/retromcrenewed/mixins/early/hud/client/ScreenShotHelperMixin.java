package com.marrybye.retromcrenewed.mixins.early.hud.client;

import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;

import net.minecraft.util.ScreenShotHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.hud.client.ScreenshotClipboard;

@Mixin(ScreenShotHelper.class)
public class ScreenShotHelperMixin {

    @WrapOperation(
        method = "saveScreenshot(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;",
        at = @At(
            value = "INVOKE",
            target = "Ljavax/imageio/ImageIO;write(Ljava/awt/image/RenderedImage;Ljava/lang/String;Ljava/io/File;)Z",
            remap = false))
    private static boolean hud$copy(RenderedImage image, String format, File file, Operation<Boolean> original) {
        boolean isSaved = original.call(image, format, file);
        if (image instanceof BufferedImage picture) ScreenshotClipboard.copy(picture);
        return isSaved;
    }
}
