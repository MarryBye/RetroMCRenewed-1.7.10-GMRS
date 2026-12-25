package com.marrybye.retromcrenewed.mixins.early.trims.client;

import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.trims.client.TrimIcons;

/** The icons of armour get one more pass with the trim. Armour with icons of its own, from other mods, has none. */
@Mixin(ItemArmor.class)
public abstract class ItemArmorMixin extends Item {

    @Shadow
    public abstract ItemArmor.ArmorMaterial getArmorMaterial();

    @ModifyReturnValue(method = "requiresMultipleRenderPasses", at = @At("RETURN"))
    private boolean trims$hasPasses(boolean original) {
        return true;
    }

    private int trims$getPass() {
        return this.getArmorMaterial() == ItemArmor.ArmorMaterial.CLOTH ? 2 : 1;
    }

    @Override
    public int getRenderPasses(int metadata) {
        return this.trims$getPass() + 1;
    }

    @Override
    public IIcon getIcon(ItemStack stack, int pass) {
        return pass == this.trims$getPass() ? TrimIcons.get(stack) : super.getIcon(stack, pass);
    }

    @Override
    public boolean hasEffect(ItemStack stack, int pass) {
        return pass != this.trims$getPass() && super.hasEffect(stack, pass);
    }
}
