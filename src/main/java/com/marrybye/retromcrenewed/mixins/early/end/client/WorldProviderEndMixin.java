package com.marrybye.retromcrenewed.mixins.early.end.client;

import net.minecraft.entity.boss.BossStatus;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldProviderEnd;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

@Mixin(WorldProviderEnd.class)
public abstract class WorldProviderEndMixin extends WorldProvider {

    /** Since 1.9 only the dragon brings thick fog. */
    @ModifyReturnValue(method = "doesXZShowFog", at = @At("RETURN"))
    private boolean end$clearFog(boolean fog) {
        return BossStatus.bossName != null && BossStatus.statusBarTime > 0;
    }
}
