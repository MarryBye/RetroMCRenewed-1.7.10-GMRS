package com.marrybye.retromcrenewed.mixins.early.accessories.client;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.accessories.AccessoriesConfig;
import com.marrybye.retromcrenewed.modules.accessories.CarriedLight;

/** Angelica only knows the armour, the hand and the second hands of other mods. */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.dynamiclights.DynamicLights", remap = false)
public abstract class DynamicLightsMixin {

    @Shadow
    public static int getLuminanceFromItemStack(ItemStack stack) {
        throw new AssertionError();
    }

    @ModifyReturnValue(method = "getLuminanceFromEntity", at = @At("RETURN"))
    private static int accessories$addLantern(int light, Entity entity) {
        if (!(entity instanceof EntityPlayer player)) return light;
        ItemStack offhand = Offhand.getItem(player);
        if (offhand != null) light = Math.max(light, getLuminanceFromItemStack(offhand));
        return AccessoriesConfig.lanternLight ? Math.max(light, CarriedLight.getLight(player)) : light;
    }
}
