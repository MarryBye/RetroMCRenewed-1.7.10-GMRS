package com.marrybye.retromcrenewed.mixins.early.offhand.client;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.mojang.authlib.GameProfile;

@Mixin(EntityOtherPlayerMP.class)
public abstract class EntityOtherPlayerMPMixin extends AbstractClientPlayer {

    private EntityOtherPlayerMPMixin(World world, GameProfile profile) {
        super(world, profile);
    }

    /** The client begins to use the item when the server says that the player eats. */
    @WrapMethod(method = "onUpdate")
    private void offhand$update(Operation<Void> original) {
        Offhand.run(this, ((Offhand.User) this).offhand$isShownUsing(), original::call);
    }

    @Inject(method = "setCurrentItemOrArmor", at = @At("HEAD"), cancellable = true)
    private void offhand$setItem(int slot, ItemStack stack, CallbackInfo ci) {
        if (slot != Offhand.EQUIPMENT_SLOT) return;
        Offhand.setItem(this, stack);
        ci.cancel();
    }
}
