package com.marrybye.retromcrenewed.mixins.early.nether;

import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldProviderHell;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.nether.world.NetherBiomeSource;
import com.marrybye.retromcrenewed.modules.nether.world.NetherBiomes;

@Mixin(WorldProviderHell.class)
public abstract class WorldProviderHellMixin extends WorldProvider {

    /** Not for the providers of other mods, which have biomes of their own. */
    @Inject(method = "registerWorldChunkManager", at = @At("TAIL"))
    private void nether$addBiomes(CallbackInfo ci) {
        if (NetherBiomes.areEnabled() && (Object) this.getClass() == WorldProviderHell.class)
            this.worldChunkMgr = new NetherBiomeSource(this.worldObj.getSeed());
    }
}
