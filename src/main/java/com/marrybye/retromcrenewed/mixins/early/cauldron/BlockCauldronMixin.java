package com.marrybye.retromcrenewed.mixins.early.cauldron;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.common.block.Cauldrons;
import com.marrybye.retromcrenewed.modules.cauldron.CauldronContent;
import com.marrybye.retromcrenewed.modules.cauldron.CauldronInteractions;
import com.marrybye.retromcrenewed.modules.cauldron.TileEntityCauldron;

@Mixin(BlockCauldron.class)
public abstract class BlockCauldronMixin extends Block {

    private BlockCauldronMixin(Material material) {
        super(material);
    }

    @Inject(method = "func_150027_b", at = @At("HEAD"), cancellable = true)
    private static void cauldron$getLevel(int meta, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(Cauldrons.getLevel(meta));
    }

    /** Whoever sets the level this way means water. */
    @Inject(method = "func_150024_a", at = @At("HEAD"), cancellable = true)
    private void cauldron$setWater(World world, int x, int y, int z, int level, CallbackInfo ci) {
        Cauldrons.set(world, x, y, z, Cauldrons.WATER, level);
        ci.cancel();
    }

    @Inject(method = "onEntityCollidedWithBlock", at = @At("HEAD"), cancellable = true)
    private void cauldron$touch(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
        CauldronContent.touch(world, x, y, z, entity);
        ci.cancel();
    }

    @Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
    private void cauldron$use(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY,
        float hitZ, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(world.isRemote || CauldronInteractions.use(world, x, y, z, player));
    }

    /** Snow comes here as well, see {@code WorldServerMixin}. */
    @Inject(method = "fillWithRain", at = @At("HEAD"), cancellable = true)
    private void cauldron$fillWithRain(World world, int x, int y, int z, CallbackInfo ci) {
        CauldronContent.precipitate(world, x, y, z);
        ci.cancel();
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        // Chunks ask while they are loaded as well, when another block may still be there.
        if (world.getBlock(x, y, z) != this) return super.getLightValue(world, x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        return Cauldrons.getLevel(meta) > 0 && Cauldrons.getContent(meta) == Cauldrons.LAVA ? 15 : 0;
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return Cauldrons.getLevel(meta) > 0 && Cauldrons.getContent(meta) == Cauldrons.POTION;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return this.hasTileEntity(meta) ? new TileEntityCauldron() : null;
    }
}
