package com.marrybye.retromcrenewed.mixins.early.waterlogging;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.BlockFluidFinite;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.marrybye.retromcrenewed.modules.waterlogging.BlockChangeListener;
import com.marrybye.retromcrenewed.modules.waterlogging.FluidlogData;
import com.marrybye.retromcrenewed.modules.waterlogging.FluidlogManager;
import com.marrybye.retromcrenewed.modules.waterlogging.IWaterCellBlock;
import com.marrybye.retromcrenewed.modules.waterlogging.WaterHelper;

@Mixin(World.class)
public class WorldMixin {

    @Unique
    private int aqua$depth;
    @Unique
    private Block[] aqua$prevBlocks = new Block[16];
    @Unique
    private int[] aqua$prevMetas = new int[16];
    @Unique
    private boolean[] aqua$prevWaterlogged = new boolean[16];
    @Unique
    private int[] aqua$prevWaterLevels = new int[16];
    @Unique
    private boolean[] aqua$prevPremarked = new boolean[16];

    @Inject(method = "handleMaterialAcceleration", at = @At("RETURN"), cancellable = true)
    private void aqua$waterloggedAcceleration(AxisAlignedBB box, Material material, Entity entity,
        CallbackInfoReturnable<Boolean> cir) {
        if (material == Material.water && !Boolean.TRUE.equals(cir.getReturnValue())
            && FluidlogManager.isAnyWaterloggedInAABB((World) (Object) this, box)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "setBlock", at = @At("HEAD"), cancellable = true)
    private void aqua$captureBlockBeforeSet(int x, int y, int z, Block block, int meta, int flags,
        CallbackInfoReturnable<Boolean> cir) {
        World world = (World) (Object) this;
        FluidlogData fdata = FluidlogManager.enabled() ? FluidlogManager.getData(world) : null;
        Block previous = world.getBlock(x, y, z);
        int previousMeta = world.getBlockMetadata(x, y, z);

        // Low-level atomic replacement (matches 1.13+ FluidState): when a source-waterlogged block is replaced with
        // air (broken), substitute water BEFORE Blocks.air is ever written to the chunk on either client or server.
        // This eliminates the 1-tick air flicker completely, preserves breakBlock() cleanup, and lets bubble columns
        // reform seamlessly when soul sand or magma sits below.
        int previousWaterCellLevel = previous != null ? aqua$waterCellLevel(previous, previousMeta) : -1;
        if (block != null && block.getMaterial() == Material.air
            && previous != null
            && previous != block
            && FluidlogManager.isFluidloggable(previous)
            && FluidlogManager.getWaterLevel(world, x, y, z) >= 0) {
            int waterLevel = FluidlogManager.getWaterLevel(world, x, y, z);
            FluidlogManager.discardWaterlog(world, x, y, z);
            Block replacement = waterLevel == 0 ? WaterHelper.getWaterAround(world, x, y, z) : Blocks.flowing_water;
            if (replacement == Blocks.water && !world.isRemote) replacement = Blocks.flowing_water;
            cir.setReturnValue(world.setBlock(x, y, z, replacement, waterLevel, flags));
            return;
        }

        if (this.aqua$depth < 0 || this.aqua$depth > 1024) {
            this.aqua$depth = 0;
        }
        int idx = this.aqua$depth++;
        if (idx >= this.aqua$prevBlocks.length) {
            int newLen = this.aqua$prevBlocks.length * 2;
            this.aqua$prevBlocks = java.util.Arrays.copyOf(this.aqua$prevBlocks, newLen);
            this.aqua$prevMetas = java.util.Arrays.copyOf(this.aqua$prevMetas, newLen);
            this.aqua$prevWaterlogged = java.util.Arrays.copyOf(this.aqua$prevWaterlogged, newLen);
            this.aqua$prevWaterLevels = java.util.Arrays.copyOf(this.aqua$prevWaterLevels, newLen);
            this.aqua$prevPremarked = java.util.Arrays.copyOf(this.aqua$prevPremarked, newLen);
        }

        this.aqua$prevBlocks[idx] = previous;
        this.aqua$prevMetas[idx] = previousMeta;
        this.aqua$prevPremarked[idx] = false;
        boolean dataEmpty = fdata == null || fdata.isEmpty();
        int prevLevel = dataEmpty ? -1 : fdata.level(FluidlogData.key(x, y, z));
        if (!world.isRemote && prevLevel >= 0 && !FluidlogManager.isFluidloggable(previous)) {
            // Data left by an older save, or by a block that has already disappeared. Never let it waterlog a new
            // block that is placed in the same cell later.
            FluidlogManager.discardWaterlog(world, x, y, z);
            this.aqua$prevWaterlogged[idx] = false;
            this.aqua$prevWaterLevels[idx] = -1;
        } else {
            this.aqua$prevWaterlogged[idx] = prevLevel >= 0;
            this.aqua$prevWaterLevels[idx] = prevLevel;
        }

        // Pre-mark fluidlog data before chunk rebuild when placing a waterloggable block into any water cell (source,
        // flowing or bubble column), so the very first rendered frame on the client already has the water volume baked
        // in at the old liquid level instead of showing a dry cell until the next fluid tick.
        if (block != null && previous != block
            && FluidlogManager.isFluidloggable(block)
            && previousWaterCellLevel >= 0) {
            FluidlogManager.preMarkWaterlogged(world, x, y, z, previousWaterCellLevel);
            this.aqua$prevPremarked[idx] = true;
        }
    }

    @Inject(method = "setBlock", at = @At("RETURN"))
    private void aqua$afterSetBlock(int x, int y, int z, Block block, int meta, int flags,
        CallbackInfoReturnable<Boolean> cir) {
        if (this.aqua$depth <= 0) return;
        int idx = --this.aqua$depth;
        Block previous = this.aqua$prevBlocks[idx];
        int previousMeta = this.aqua$prevMetas[idx];
        boolean wasWaterlogged = this.aqua$prevWaterlogged[idx];
        int previousWaterLevel = this.aqua$prevWaterLevels[idx];
        boolean premarked = this.aqua$prevPremarked[idx];
        this.aqua$prevBlocks[idx] = null;
        this.aqua$prevWaterlogged[idx] = false;
        this.aqua$prevWaterLevels[idx] = -1;
        this.aqua$prevPremarked[idx] = false;

        World world = (World) (Object) this;
        if (cir.getReturnValue() == null || !cir.getReturnValue()) {
            if (premarked) {
                FluidlogManager.restoreWaterlogged(world, x, y, z, wasWaterlogged ? previousWaterLevel : -1);
            }
            return;
        }
        if (block == null) return;
        int previousWaterCellLevel = previous != null ? aqua$waterCellLevel(previous, previousMeta) : -1;

        if (previous != null && previous != block) {
            if (wasWaterlogged) {
                if (FluidlogManager.isFluidloggable(block)) {
                    // Replacing a waterloggable block with another one keeps the water in the cell.
                    FluidlogManager.setWaterLevel(world, x, y, z, previousWaterLevel);
                } else {
                    FluidlogManager.setWaterLevel(world, x, y, z, -1);
                }
            } else if (FluidlogManager.isFluidloggable(block) && previousWaterCellLevel >= 0) {
                FluidlogManager.setWaterLevel(world, x, y, z, previousWaterCellLevel);
            }
        }

        if (!world.isRemote) {
            FluidlogManager.scheduleAround(world, x, y, z);
            if (block.getMaterial() == Material.air && aqua$hasWaterNeighbour(world, x, y, z)) {
                FluidlogManager.onAirOpened(world, x, y, z);
            }
        }
        if (world.isRemote) return;

        BlockChangeListener listener = FluidlogManager.getBlockChangeListener();
        if (listener != null) listener.onBlockChanged(world, x, y, z, previous, block, meta);
    }

    /** Level of the water that fills the cell of a block by itself, or -1. */
    @Unique
    private static int aqua$waterCellLevel(Block block, int meta) {
        if (!WaterHelper.isWater(block)) return -1;
        if (block instanceof BlockFluidFinite) return 0;
        return block instanceof net.minecraft.block.BlockLiquid || block instanceof BlockFluidClassic ? meta & 15 : 0;
    }

    private static boolean aqua$hasWaterNeighbour(World world, int x, int y, int z) {
        int[][] offsets = { { 1, 0, 0 }, { -1, 0, 0 }, { 0, 1, 0 }, { 0, -1, 0 }, { 0, 0, 1 }, { 0, 0, -1 } };
        for (int[] offset : offsets) {
            int nx = x + offset[0];
            int ny = y + offset[1];
            int nz = z + offset[2];
            if (!world.blockExists(nx, ny, nz)) continue;
            Block neighbor = world.getBlock(nx, ny, nz);
            if (neighbor.getMaterial() == Material.water || neighbor instanceof IWaterCellBlock
                || FluidlogManager.getWaterLevel(world, nx, ny, nz) >= 0) {
                return true;
            }
        }
        return false;
    }

    @Inject(method = "isMaterialInBB", at = @At("HEAD"), cancellable = true)
    private void aqua$waterloggedInBB(AxisAlignedBB box, Material material, CallbackInfoReturnable<Boolean> cir) {
        if (material == Material.water && FluidlogManager.isAnyWaterloggedInAABB((World) (Object) this, box)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "isAABBInMaterial", at = @At("HEAD"), cancellable = true)
    private void aqua$waterloggedInAABB(AxisAlignedBB box, Material material, CallbackInfoReturnable<Boolean> cir) {
        if (material == Material.water && FluidlogManager.isAnyWaterloggedInAABB((World) (Object) this, box)) {
            cir.setReturnValue(true);
        }
    }
}
