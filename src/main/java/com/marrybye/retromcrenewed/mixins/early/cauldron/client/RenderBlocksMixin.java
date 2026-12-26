package com.marrybye.retromcrenewed.mixins.early.cauldron.client;

import net.minecraft.block.BlockCauldron;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.marrybye.retromcrenewed.modules.cauldron.client.CauldronLook;

@Mixin(RenderBlocks.class)
public abstract class RenderBlocksMixin {

    @Shadow
    public IBlockAccess blockAccess;

    /** After the ocean has set the colour of the water. */
    @WrapOperation(
        method = "renderBlockCauldron",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockLiquid;getLiquidIcon(Ljava/lang/String;)Lnet/minecraft/util/IIcon;"))
    private IIcon cauldron$drawContent(String name, Operation<IIcon> original, BlockCauldron block, int x, int y,
        int z) {
        return CauldronLook.prepare(this.blockAccess, x, y, z, original.call(name));
    }
}
