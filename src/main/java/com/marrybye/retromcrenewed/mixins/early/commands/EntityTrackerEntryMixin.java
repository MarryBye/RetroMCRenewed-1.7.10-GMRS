package com.marrybye.retromcrenewed.mixins.early.commands;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.player.EntityPlayerMP;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.commands.spectator.Spectators;

@Mixin(EntityTrackerEntry.class)
public abstract class EntityTrackerEntryMixin {

    @Shadow
    public Entity myEntity;

    @Shadow
    public abstract void removePlayerFromTracker(EntityPlayerMP player);

    @Inject(method = "tryStartWachingThis", at = @At("HEAD"), cancellable = true)
    private void commands$hideSpectators(EntityPlayerMP viewer, CallbackInfo ci) {
        if (viewer == this.myEntity || !Spectators.isHidden(this.myEntity, viewer)) return;
        removePlayerFromTracker(viewer);
        ci.cancel();
    }
}
