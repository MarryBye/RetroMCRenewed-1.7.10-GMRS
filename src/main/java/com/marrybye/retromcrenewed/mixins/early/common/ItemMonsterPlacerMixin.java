package com.marrybye.retromcrenewed.mixins.early.common;

import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.common.item.SpawnEggs;

/** Names as in 26.4, where they are not "Spawn" and the mob. Otherwise the creative tab would sort our eggs apart. */
@Mixin(ItemMonsterPlacer.class)
public class ItemMonsterPlacerMixin {

    @ModifyReturnValue(method = "getItemStackDisplayName", at = @At("RETURN"))
    private String common$getName(String name, ItemStack stack) {
        String key = "item.retromcrenewed.spawn_egg." + SpawnEggs.getVanillaMob(stack.getItemDamage()) + ".name";
        return StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key) : name;
    }
}
