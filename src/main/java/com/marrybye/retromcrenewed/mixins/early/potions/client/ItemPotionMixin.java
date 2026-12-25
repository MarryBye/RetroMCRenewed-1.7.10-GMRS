package com.marrybye.retromcrenewed.mixins.early.potions.client;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.potions.PotionNames;
import com.marrybye.retromcrenewed.modules.potions.PotionType;

/** Potions with a list of effects have the colour of their effects, and ours are in the creative inventory. */
@Mixin(ItemPotion.class)
public abstract class ItemPotionMixin {

    @Inject(method = "getColorFromItemStack", at = @At("HEAD"), cancellable = true)
    private void potions$color(ItemStack stack, int pass, CallbackInfoReturnable<Integer> cir) {
        if (pass == 0 && stack.hasTagCompound()
            && stack.getTagCompound()
                .hasKey("CustomPotionEffects", 9))
            cir.setReturnValue(PotionNames.getColor(PotionType.getEffects(stack)));
    }

    @Inject(method = "getSubItems", at = @At("TAIL"))
    private void potions$add(Item item, CreativeTabs tab, List<ItemStack> items, CallbackInfo ci) {
        if (item != Items.potionitem) return;
        for (boolean splash : new boolean[] { false, true }) {
            for (PotionType type : PotionType.values()) items.add(type.create(splash));
        }
    }
}
