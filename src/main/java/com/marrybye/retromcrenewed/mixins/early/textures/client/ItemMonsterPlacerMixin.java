package com.marrybye.retromcrenewed.mixins.early.textures.client;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.textures.client.VanillaEggIcons;

/** Every mob of 1.7.10 has the spawn egg of 26.4. */
@Mixin(ItemMonsterPlacer.class)
public abstract class ItemMonsterPlacerMixin {

    @Inject(method = "registerIcons", at = @At("TAIL"))
    private void textures$registerIcons(IIconRegister register, CallbackInfo ci) {
        VanillaEggIcons.register(register);
    }

    @Inject(method = "getIconFromDamageForRenderPass", at = @At("HEAD"), cancellable = true)
    private void textures$getIcon(int damage, int pass, CallbackInfoReturnable<IIcon> cir) {
        IIcon icon = VanillaEggIcons.get(damage);
        if (icon != null) cir.setReturnValue(icon);
    }

    @ModifyReturnValue(method = "getColorFromItemStack", at = @At("RETURN"))
    private int textures$getColor(int color, ItemStack stack, int pass) {
        return VanillaEggIcons.get(stack.getItemDamage()) == null ? color : 0xFFFFFF;
    }
}
