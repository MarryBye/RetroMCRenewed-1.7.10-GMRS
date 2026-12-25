package com.marrybye.retromcrenewed.mixins.early.materials;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.marrybye.retromcrenewed.common.item.FireproofItems;

/** Netherite lies in fire unharmed and floats on lava. */
@Mixin(EntityItem.class)
public abstract class EntityItemMixin extends Entity {

    private EntityItemMixin(World world) {
        super(world);
    }

    @Shadow
    public abstract ItemStack getEntityItem();

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void materials$protect(CallbackInfo ci) {
        if (!this.isImmuneToFire && FireproofItems.contains(this.getEntityItem())) this.isImmuneToFire = true;
    }

    @Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
    private void materials$resistFire(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source.isFireDamage() && FireproofItems.contains(this.getEntityItem())) cir.setReturnValue(false);
    }

    /** No hopping and hissing; it rises slowly instead (ItemEntity.setUnderLavaMovement of 26.4). */
    @ModifyExpressionValue(
        method = "onUpdate",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/block/material/Material;lava:Lnet/minecraft/block/material/Material;"))
    private Material materials$noHopping(Material lava) {
        return this.isImmuneToFire ? null : lava;
    }

    @Inject(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityItem;func_145771_j(DDD)Z"))
    private void materials$float(CallbackInfo ci) {
        if (!this.isImmuneToFire || this.worldObj
            .getBlock(
                MathHelper.floor_double(this.posX),
                MathHelper.floor_double(this.posY),
                MathHelper.floor_double(this.posZ))
            .getMaterial() != Material.lava) return;
        this.motionX *= 0.95D;
        this.motionZ *= 0.95D;
        // The gravity of this tick is already in it; 26.4 has none in lava.
        this.motionY += 0.04D;
        if (this.motionY < 0.06D) this.motionY += 5.0E-4D;
    }
}
