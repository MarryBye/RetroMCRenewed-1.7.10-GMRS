package com.marrybye.retromcrenewed.mixins.early.animals;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.leash.Leashes;

/** Leashes that behave as in 26.4; the leash itself stays that of 1.7.10. */
@Mixin(EntityLiving.class)
public abstract class EntityLivingMixin {

    @Shadow
    private Entity leashedToEntity;
    @Shadow
    private boolean isLeashed;
    @Shadow
    private NBTTagCompound field_110170_bx;

    @Shadow
    public abstract void clearLeashed(boolean sends, boolean drops);

    @Unique
    private EntityLiving animals$self() {
        return (EntityLiving) (Object) this;
    }

    /** The game gives up if the holder is not loaded yet. */
    @Inject(method = "updateLeashedState", at = @At("HEAD"), cancellable = true)
    private void animals$restore(CallbackInfo ci) {
        if (!Leashes.isEnabled() || this.field_110170_bx == null || !this.isLeashed) return;
        Entity holder = Leashes.find(animals$self(), this.field_110170_bx);
        if (holder == null && animals$self().ticksExisted <= Leashes.RESTORE_TICKS) {
            ci.cancel();
            return;
        }
        this.field_110170_bx = null;
        if (holder == null) clearLeashed(true, true);
        else Leashes.attach(animals$self(), holder);
    }

    @Inject(method = "updateLeashedState", at = @At("TAIL"))
    private void animals$tick(CallbackInfo ci) {
        if (Leashes.isEnabled() && !(animals$self() instanceof EntityCreature)) Leashes.tick(animals$self());
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void animals$save(NBTTagCompound tag, CallbackInfo ci) {
        if (!Leashes.isEnabled() || !this.isLeashed) return;
        NBTTagCompound leash = Leashes.complete(animals$self(), this.field_110170_bx);
        if (leash != null) tag.setTag("Leash", leash);
    }

    @Inject(method = "clearLeashed", at = @At("HEAD"))
    private void animals$onCleared(boolean sends, boolean drops, CallbackInfo ci) {
        Leashes.onReleased(animals$self(), this.leashedToEntity, null);
    }

    @Inject(method = "setLeashedToEntity", at = @At("HEAD"))
    private void animals$onMoved(Entity holder, boolean sends, CallbackInfo ci) {
        Leashes.onReleased(animals$self(), this.leashedToEntity, holder);
    }
}
