package com.marrybye.retromcrenewed.mixins.early.trims.client;

import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.marrybye.retromcrenewed.modules.trims.client.TrimIcons;

/** The icons of armour get one more pass with the trim, after those that the armour of a mod has. */
@Mixin(ItemArmor.class)
public abstract class ItemArmorMixin extends Item {

    @Shadow
    public abstract ItemArmor.ArmorMaterial getArmorMaterial();

    @ModifyReturnValue(method = "requiresMultipleRenderPasses", at = @At("RETURN"))
    private boolean trims$hasPasses(boolean original) {
        return true;
    }

    @Unique
    private int trims$pass;

    @Unique
    private int trims$getPass() {
        if (this.trims$pass == 0) this.trims$pass = TrimIcons.hasOwnPasses(this.getClass()) ? 2
            : this.getArmorMaterial() == ItemArmor.ArmorMaterial.CLOTH ? 2 : 1;
        return this.trims$pass;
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
