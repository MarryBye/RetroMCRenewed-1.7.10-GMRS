package com.marrybye.retromcrenewed.mixins.early.animals;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.leash.Leashes;

@Mixin(EntityCreature.class)
public abstract class EntityCreatureMixin extends EntityLiving {

    /** The mob walks through water while it is leashed; the game undoes it afterwards. */
    @Shadow
    private boolean field_110180_bt;

    private EntityCreatureMixin(World world) {
        super(world);
    }

    @Shadow
    protected abstract void func_142017_o(float distance);

    @Inject(
        method = "updateLeashedState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLiving;updateLeashedState()V",
            shift = At.Shift.AFTER),
        cancellable = true)
    private void animals$pull(CallbackInfo ci) {
        Entity holder = getLeashedToEntity();
        if (!Leashes.isEnabled() || !getLeashed() || holder == null) return;
        ci.cancel();
        if (!this.field_110180_bt) {
            getNavigator().setAvoidsWater(false);
            this.field_110180_bt = true;
        }
        // Horses stop eating when they are pulled.
        func_142017_o(getDistanceToEntity(holder));
        Leashes.tick(this);
    }
}
