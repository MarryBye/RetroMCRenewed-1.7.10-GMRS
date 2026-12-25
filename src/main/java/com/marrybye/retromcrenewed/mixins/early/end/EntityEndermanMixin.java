package com.marrybye.retromcrenewed.mixins.early.end;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.end.entity.EntityEndermite;

/** Endermen hunt endermites. */
@Mixin(EntityEnderman.class)
public abstract class EntityEndermanMixin extends EntityMob {

    private static final int END$INTERVAL = 10;
    private static final double END$RANGE = 64;

    private EntityEndermanMixin(World world) {
        super(world);
    }

    @ModifyReturnValue(method = "findPlayerToAttack", at = @At("RETURN"))
    private Entity end$findEndermite(Entity target) {
        if (target != null || this.rand.nextInt(END$INTERVAL) != 0) return target;
        Entity endermite = this.worldObj
            .findNearestEntityWithinAABB(EntityEndermite.class, this.boundingBox.expand(END$RANGE, 4, END$RANGE), this);
        return endermite != null && this.canEntityBeSeen(endermite) ? endermite : null;
    }
}
