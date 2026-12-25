package com.marrybye.retromcrenewed.mixins.early.potions;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.modules.potions.Arrows;

/** The bow shoots the first arrow of any kind, in the order of 26.4. */
@Mixin(ItemBow.class)
public abstract class ItemBowMixin {

    @WrapOperation(
        method = { "onItemRightClick", "onPlayerStoppedUsing" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/InventoryPlayer;hasItem(Lnet/minecraft/item/Item;)Z"))
    private boolean potions$hasArrow(InventoryPlayer inventory, Item arrow, Operation<Boolean> original) {
        return original.call(inventory, arrow) || Arrows.find(inventory.player) != null;
    }

    /** Infinity is only for ordinary arrows. */
    @ModifyExpressionValue(
        method = "onPlayerStoppedUsing",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/enchantment/EnchantmentHelper;getEnchantmentLevel(ILnet/minecraft/item/ItemStack;)I",
            ordinal = 0))
    private int potions$infinity(int level, @Local(argsOnly = true) EntityPlayer player) {
        return Arrows.isSpecial(Arrows.find(player)) ? 0 : level;
    }

    @WrapOperation(
        method = "onPlayerStoppedUsing",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/world/World;Lnet/minecraft/entity/EntityLivingBase;F)Lnet/minecraft/entity/projectile/EntityArrow;"))
    private EntityArrow potions$shoot(World world, EntityLivingBase shooter, float power,
        Operation<EntityArrow> original) {
        EntityArrow arrow = original.call(world, shooter, power);
        ItemStack ammunition = Arrows.find((EntityPlayer) shooter);
        if (Arrows.isSpecial(ammunition)) Arrows.setItem(arrow, ammunition);
        return arrow;
    }

    @WrapOperation(
        method = "onPlayerStoppedUsing",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/InventoryPlayer;consumeInventoryItem(Lnet/minecraft/item/Item;)Z"))
    private boolean potions$consume(InventoryPlayer inventory, Item arrow, Operation<Boolean> original) {
        ItemStack ammunition = Arrows.find(inventory.player);
        if (!Arrows.isSpecial(ammunition)) return original.call(inventory, arrow);
        Arrows.consume(inventory.player, ammunition);
        return true;
    }
}
