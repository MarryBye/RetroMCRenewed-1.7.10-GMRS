package com.marrybye.retromcrenewed.mixins.early.end;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;
import com.marrybye.retromcrenewed.modules.end.item.ItemShulkerBox;

/** A destroyed shulker box leaves its content behind. */
@Mixin(EntityItem.class)
public abstract class EntityItemMixin extends Entity {

    private EntityItemMixin(World world) {
        super(world);
    }

    @Inject(
        method = "attackEntityFrom",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityItem;setDead()V"))
    private void end$dropContents(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        EntityItem self = (EntityItem) (Object) this;
        if (!this.worldObj.isRemote && !this.isDead && BlockShulkerBox.isBox(self.getEntityItem()))
            ItemShulkerBox.dropContents(self);
    }
}
