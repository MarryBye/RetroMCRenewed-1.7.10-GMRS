package com.marrybye.retromcrenewed.mixins.early.common.client;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.marrybye.retromcrenewed.common.client.gui.CreativeOrder;

/** Similar things stand together in the creative tabs. */
@Mixin(CreativeTabs.class)
public abstract class CreativeTabsMixin {

    @Shadow
    public abstract String getTabLabel();

    @Inject(method = "displayAllReleventItems", at = @At("RETURN"))
    private void common$sort(List<ItemStack> stacks, CallbackInfo ci) {
        CreativeOrder.sort(getTabLabel(), stacks);
    }
}
