package com.marrybye.retromcrenewed.mixins.early.mobs;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.modules.mobs.entity.GolemRepair;

/** Every new crack of an iron golem is heard. */
@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin {

    @WrapMethod(method = "damageEntity")
    private void mobs$crackGolem(DamageSource source, float amount, Operation<Void> original) {
        if (!((Object) this instanceof EntityIronGolem golem) || golem.worldObj.isRemote) {
            original.call(source, amount);
            return;
        }
        int before = GolemRepair.getCrackiness(golem);
        original.call(source, amount);
        if (GolemRepair.getCrackiness(golem) != before)
            golem.playSound("retromcrenewed:entity.iron_golem.damage", 1, 1);
    }
}
