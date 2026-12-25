package com.marrybye.retromcrenewed.mixins.early.potions;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraftforge.event.ForgeEventFactory;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.potions.Brewing;

@Mixin(TileEntityBrewingStand.class)
public abstract class TileEntityBrewingStandMixin {

    @Shadow
    private ItemStack[] brewingItemStacks;

    @Shadow
    private boolean canBrew() {
        return false;
    }

    @Inject(method = "canBrew", at = @At("HEAD"), cancellable = true)
    private void potions$canBrew(CallbackInfoReturnable<Boolean> cir) {
        if (potions$finds()) cir.setReturnValue(true);
    }

    @Unique
    private boolean potions$finds() {
        for (int slot = 0; slot < 3; ++slot) {
            if (Brewing.brew(this.brewingItemStacks[slot], this.brewingItemStacks[3]) != null) return true;
        }
        return false;
    }

    /** Our recipes first; the bottles they do not know are left to vanilla, which also uses up the ingredient. */
    @Inject(method = "brewPotions", at = @At("HEAD"), cancellable = true)
    private void potions$brew(CallbackInfo ci) {
        if (!potions$finds() || ForgeEventFactory.onPotionAttemptBreaw(this.brewingItemStacks)) return;
        ItemStack ingredient = this.brewingItemStacks[3];
        for (int slot = 0; slot < 3; ++slot) {
            ItemStack result = Brewing.brew(this.brewingItemStacks[slot], ingredient);
            if (result != null) this.brewingItemStacks[slot] = result;
        }
        ItemStack container = ingredient.getItem()
            .getContainerItem(ingredient);
        if (--ingredient.stackSize <= 0) this.brewingItemStacks[3] = container;
        else if (container != null) this.potions$drop(container);
        ForgeEventFactory.onPotionBrewed(this.brewingItemStacks);
        ci.cancel();
    }

    @Unique
    private void potions$drop(ItemStack stack) {
        TileEntityBrewingStand self = (TileEntityBrewingStand) (Object) this;
        self.getWorldObj()
            .spawnEntityInWorld(
                new net.minecraft.entity.item.EntityItem(
                    self.getWorldObj(),
                    self.xCoord + 0.5D,
                    self.yCoord + 0.5D,
                    self.zCoord + 0.5D,
                    stack));
    }

    /** Vanilla compares the damage of the bottles, which says nothing about ours. */
    @WrapOperation(
        method = "canBrew",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/tileentity/TileEntityBrewingStand;func_145936_c(ILnet/minecraft/item/ItemStack;)I"))
    private int potions$skipOurs(TileEntityBrewingStand stand, int damage, ItemStack ingredient,
        Operation<Integer> original) {
        for (int slot = 0; slot < 3; ++slot) {
            ItemStack bottle = this.brewingItemStacks[slot];
            if (Brewing.isOurs(bottle) && bottle.getItemDamage() == damage) return damage;
        }
        return original.call(stand, damage, ingredient);
    }
}
