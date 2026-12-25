package com.marrybye.retromcrenewed.mixins.early.spears;

import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.spears.SpearMobs;

@Mixin({ EntityZombie.class, EntityPigZombie.class })
public abstract class EntityZombieMixin {

    @Inject(method = "addRandomArmor", at = @At("RETURN"))
    private void spears$equip(CallbackInfo ci) {
        SpearMobs.equip((EntityZombie) (Object) this);
    }
}
