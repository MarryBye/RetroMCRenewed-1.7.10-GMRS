package com.marrybye.retromcrenewed.mixins.early.copper;

import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.effect.EntityWeatherEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.copper.Lightning;

@Mixin(EntityLightningBolt.class)
public abstract class EntityLightningBoltMixin extends EntityWeatherEffect {

    /** 2 only in the first tick. */
    @Shadow
    private int lightningState;

    private EntityLightningBoltMixin(World world) {
        super(world);
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void copper$strike(CallbackInfo ci) {
        if (this.lightningState == 2) Lightning.onStrike(
            this.worldObj,
            MathHelper.floor_double(this.posX),
            MathHelper.floor_double(this.posY - 1.0E-6D),
            MathHelper.floor_double(this.posZ));
    }
}
