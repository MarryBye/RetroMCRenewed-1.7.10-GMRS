package com.marrybye.retromcrenewed.mixins.early.discs;

import net.minecraft.block.BlockJukebox;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.discs.ItemDisc;

@Mixin(BlockJukebox.class)
public abstract class BlockJukeboxMixin {

    /** 1.7.10 counts from the id of its first disc, which makes no sense for items of mods. */
    @Inject(method = "getComparatorInputOverride", at = @At("HEAD"), cancellable = true)
    private void discs$signal(World world, int x, int y, int z, int side, CallbackInfoReturnable<Integer> cir) {
        if (!(world.getTileEntity(x, y, z) instanceof BlockJukebox.TileEntityJukebox jukebox)) return;
        ItemStack stack = jukebox.func_145856_a();
        if (stack != null && stack.getItem() instanceof ItemDisc disc) cir.setReturnValue(disc.signal);
    }
}
