package com.marrybye.retromcrenewed.mixins.early.carry.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.marrybye.retromcrenewed.modules.carry.Carrier;
import com.marrybye.retromcrenewed.modules.carry.client.CarriedBlockRenderer;

/** After the mixin of the second hand: both hold the block. */
@Mixin(value = ItemRenderer.class, priority = 1100)
public class ItemRendererMixin {

    @Shadow
    private Minecraft mc;

    @WrapMethod(method = "renderItemInFirstPerson")
    private void carry$renderBlock(float partialTicks, Operation<Void> original) {
        if (Carrier.isCarrying(this.mc.thePlayer))
            CarriedBlockRenderer.renderFirstPerson(this.mc.thePlayer, partialTicks);
        else original.call(partialTicks);
    }
}
