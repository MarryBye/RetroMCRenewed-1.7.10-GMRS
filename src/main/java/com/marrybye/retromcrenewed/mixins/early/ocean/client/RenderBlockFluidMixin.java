package com.marrybye.retromcrenewed.mixins.early.ocean.client;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fluids.BlockFluidBase;
import net.minecraftforge.fluids.RenderBlockFluid;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.marrybye.retromcrenewed.common.client.render.ShaderHooks;
import com.marrybye.retromcrenewed.common.client.render.TessellatorAccess;
import com.marrybye.retromcrenewed.modules.waterlogging.ModWaters;
import com.marrybye.retromcrenewed.modules.waterlogging.WaterHelper;

/**
 * Water of other mods. What the player lists in the options is drawn like the water of 26.4. Mods that borrow the
 * texture
 * of vanilla water get its colour without that, because the texture is grey now.
 */
@Mixin(value = RenderBlockFluid.class, remap = false)
public abstract class RenderBlockFluidMixin {

    @Unique
    private static final int ocean$WHITE = 0xFFFFFF;
    @Unique
    private static final int ocean$TOP = 1;

    @Unique
    private static final float ocean$SURFACE = 0.875F;

    @WrapMethod(method = "renderWorldBlock")
    private boolean ocean$useWaterShader(IBlockAccess world, int x, int y, int z, Block block, int model,
        RenderBlocks renderer, Operation<Boolean> original) {
        if (!ModWaters.isModern(block)) return original.call(world, x, y, z, block, model, renderer);
        Tessellator tessellator = TessellatorAccess.current();
        short previous = ShaderHooks.get()
            .beginWater(tessellator);
        try {
            return original.call(world, x, y, z, block, model, renderer);
        } finally {
            ShaderHooks.get()
                .endWater(tessellator, previous);
        }
    }

    @WrapOperation(
        method = "renderWorldBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;getIcon(II)Lnet/minecraft/util/IIcon;",
            remap = true))
    private IIcon ocean$useWaterIcon(Block block, int side, int meta, Operation<IIcon> original) {
        return original.call(ModWaters.isModern(block) ? Blocks.water : block, side, meta);
    }

    @WrapOperation(
        method = "renderWorldBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;colorMultiplier(Lnet/minecraft/world/IBlockAccess;III)I",
            remap = true))
    private int ocean$useWaterColor(Block block, IBlockAccess world, int x, int y, int z, Operation<Integer> original) {
        int color = original.call(block, world, x, y, z);
        if (ModWaters.isModern(block)) {
            int own = ModWaters.getColor(block);
            return own == ModWaters.BIOME ? Blocks.water.colorMultiplier(world, x, y, z) : own;
        }
        boolean isGreyWater = color == ocean$WHITE && block.getMaterial() == Material.water
            && block.getIcon(ocean$TOP, 0) == Blocks.water.getIcon(ocean$TOP, 0);
        return isGreyWater ? Blocks.water.colorMultiplier(world, x, y, z) : color;
    }

    /** No walls of water between it, plants, waterlogged blocks and vanilla water. */
    @WrapOperation(
        method = "renderWorldBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;shouldSideBeRendered(Lnet/minecraft/world/IBlockAccess;IIII)Z",
            remap = true))
    private boolean ocean$hideInnerSides(Block block, IBlockAccess world, int x, int y, int z, int side,
        Operation<Boolean> original) {
        return original.call(block, world, x, y, z, side)
            && !(ModWaters.contains(block) && WaterHelper.isWaterCell(world, x, y, z));
    }

    /** No surface below them either. */
    @WrapOperation(
        method = "renderWorldBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/IBlockAccess;getBlock(III)Lnet/minecraft/block/Block;",
            ordinal = 0,
            remap = true))
    private Block ocean$hideInnerTop(IBlockAccess world, int x, int y, int z, Operation<Block> original,
        @Local(argsOnly = true) Block block) {
        return ModWaters.contains(block) && WaterHelper.isWaterCell(world, x, y, z) ? block
            : original.call(world, x, y, z);
    }

    /** The surface goes on at the same height where something else is in the water. */
    @Inject(method = "getFluidHeightForRender", at = @At("HEAD"), cancellable = true)
    private void ocean$keepHeight(IBlockAccess world, int x, int y, int z, BlockFluidBase block,
        CallbackInfoReturnable<Float> cir) {
        if (!ModWaters.contains(block) || world.getBlock(x, y, z) == block || !WaterHelper.isWaterCell(world, x, y, z))
            return;
        cir.setReturnValue(WaterHelper.isWaterCell(world, x, y + 1, z) ? 1.0F : ocean$SURFACE);
    }
}
