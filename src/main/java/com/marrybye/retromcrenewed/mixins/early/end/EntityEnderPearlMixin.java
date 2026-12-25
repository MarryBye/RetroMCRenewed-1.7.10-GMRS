package com.marrybye.retromcrenewed.mixins.early.end;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.modules.end.EndConfig;
import com.marrybye.retromcrenewed.modules.end.entity.EntityEndermite;

/** Sometimes an endermite stays where the thrower was. */
@Mixin(EntityEnderPearl.class)
public abstract class EntityEnderPearlMixin extends EntityThrowable {

    private static final float END$CHANCE = 0.05F;

    private EntityEnderPearlMixin(World world) {
        super(world);
    }

    @Inject(
        method = "onImpact",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;setPositionAndUpdate(DDD)V"))
    private void end$spawnEndermite(MovingObjectPosition hit, CallbackInfo ci) {
        if (!EndConfig.endermites || this.rand.nextFloat() >= END$CHANCE
            || this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL
            || !this.worldObj.getGameRules()
                .getGameRuleBooleanValue("doMobSpawning"))
            return;
        EntityLivingBase thrower = this.getThrower();
        EntityEndermite endermite = new EntityEndermite(this.worldObj);
        endermite.setLocationAndAngles(
            thrower.posX,
            thrower.boundingBox.minY,
            thrower.posZ,
            thrower.rotationYaw,
            thrower.rotationPitch);
        this.worldObj.spawnEntityInWorld(endermite);
    }
}
