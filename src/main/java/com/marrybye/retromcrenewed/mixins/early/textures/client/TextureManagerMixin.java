package com.marrybye.retromcrenewed.mixins.early.textures.client;

import java.util.List;
import java.util.Map;

import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TextureManager.release of 26.4. The game forgets that it deleted a texture (icons of servers, maps) and deletes the
 * number again when the resources are loaded the next time. By then it belongs to another picture: that one vanishes,
 * and
 * two later ones share a number, so that one shows the other.
 */
@Mixin(TextureManager.class)
public class TextureManagerMixin {

    @Shadow
    @Final
    private Map<ResourceLocation, ITextureObject> mapTextureObjects;
    @Shadow
    @Final
    private List<?> listTickables;

    @Inject(method = "deleteTexture", at = @At("HEAD"), cancellable = true)
    private void textures$release(ResourceLocation name, CallbackInfo ci) {
        if (!(this.mapTextureObjects.get(name) instanceof AbstractTexture texture)) return;
        this.mapTextureObjects.remove(name);
        this.listTickables.remove(texture);
        texture.deleteGlTexture();
        ci.cancel();
    }
}
