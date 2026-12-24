package com.marrybye.retromcrenewed.mixins.early.combat;

import net.minecraft.world.Explosion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.combat.ExplosionTracker;

@Mixin(Explosion.class)
public abstract class MixinExplosion {

    @Unique
    private Explosion combat$outerExplosion;

    @Inject(method = "doExplosionA", at = @At("HEAD"))
    private void combat$enterExplosion(CallbackInfo ci) {
        // Damage may trigger a nested explosion, so the outer one is restored afterwards.
        this.combat$outerExplosion = ExplosionTracker.getCurrent();
        ExplosionTracker.setCurrent((Explosion) (Object) this);
    }

    @Inject(method = "doExplosionA", at = @At("RETURN"))
    private void combat$leaveExplosion(CallbackInfo ci) {
        ExplosionTracker.setCurrent(this.combat$outerExplosion);
        this.combat$outerExplosion = null;
    }
}
