package com.marrybye.retromcrenewed.mixins.early.end;

import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldProviderEnd;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.end.world.EndBiomeSource;
import com.marrybye.retromcrenewed.modules.end.world.EndBiomes;

@Mixin(WorldProviderEnd.class)
public abstract class WorldProviderEndMixin extends WorldProvider {

    /** Not for the providers of other mods, which have biomes of their own. */
    @Inject(method = "registerWorldChunkManager", at = @At("TAIL"))
    private void end$addBiomes(CallbackInfo ci) {
        if (EndBiomes.areEnabled() && (Object) this.getClass() == WorldProviderEnd.class)
            this.worldChunkMgr = new EndBiomeSource(this.worldObj.getSeed());
    }
}
