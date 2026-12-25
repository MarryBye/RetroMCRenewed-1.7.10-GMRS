package com.marrybye.retromcrenewed.modules.nether.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.NetherModule;
import com.marrybye.retromcrenewed.modules.nether.entity.EntityHappyGhast;
import com.marrybye.retromcrenewed.modules.waterlogging.FluidlogManager;
import com.marrybye.retromcrenewed.modules.waterlogging.IWaterloggable;

/**
 * DriedGhastBlock of 26.4: in water it recovers step by step and becomes a ghastling. The direction is in the low two
 * bits of the metadata, the hydration in the high ones.
 */
public class BlockDriedGhast extends BlockPlacedModel implements IWaterloggable {

    private static final int TICKS = 5000;
    private static final int MAX_HYDRATION = 3;
    private static final String SOUND = "retromcrenewed:block.dried_ghast.";

    public BlockDriedGhast() {
        super(Material.cloth, "dried_ghast_hydration_0_north", null);
        this.setHardness(0);
        this.setBlockName(RetroMCRenewed.MODID + ".dried_ghast");
        this.setStepSound(new ModernSound("dried_ghast"));
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setPixelBounds(10, 0, 10);
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return "dried_ghast_hydration_" + (world == null ? 0 : meta >> 2);
    }

    @Override
    public int getModelRotation(int meta) {
        return (meta & 3) << 2;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return AxisAlignedBB
            .getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    /** It looks at whoever places it. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int look = MathHelper.floor_double(placer.rotationYaw * 4 / 360 + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, look, 2);
        if (!world.isRemote && FluidlogManager.isWaterlogged(world, x, y, z)) {
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, SOUND + "place_in_water", 1, 1);
            this.onWaterChanged(world, x, y, z);
        }
    }

    /**
     * In 26.4 a random tick starts the 5000 ticks to the next step. 1.7.10 cannot tell random ticks from scheduled
     * ones, so they start at once.
     */
    @Override
    public void onWaterChanged(World world, int x, int y, int z) {
        world.scheduleBlockUpdate(x, y, z, this, TICKS);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote) return;
        int meta = world.getBlockMetadata(x, y, z);
        int hydration = meta >> 2;
        if (!FluidlogManager.isWaterlogged(world, x, y, z)) {
            if (hydration == 0) return;
            world.setBlockMetadataWithNotify(x, y, z, meta - 4, 2);
            if (hydration == 1) return;
        } else if (hydration < MAX_HYDRATION) {
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, SOUND + "transition", 1, 1);
            world.setBlockMetadataWithNotify(x, y, z, meta + 4, 2);
        } else {
            this.spawnGhastling(world, x, y, z, meta & 3);
            return;
        }
        world.scheduleBlockUpdate(x, y, z, this, TICKS);
    }

    private void spawnGhastling(World world, int x, int y, int z, int direction) {
        world.setBlockToAir(x, y, z);
        EntityHappyGhast ghastling = new EntityHappyGhast(world);
        ghastling.setGrowingAge(-24000);
        ghastling.setLocationAndAngles(x + 0.5D, y, z + 0.5D, (direction * 90 + 180) % 360, 0);
        ghastling.rotationYawHead = ghastling.renderYawOffset = ghastling.rotationYaw;
        world.spawnEntityInWorld(ghastling);
        world.playSoundAtEntity(ghastling, "retromcrenewed:entity.ghastling.spawn", 1, 1);
    }

    /** animateTick */
    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        double midX = x + 0.5D;
        double midZ = z + 0.5D;
        if (!FluidlogManager.isWaterlogged(world, x, y, z)) {
            Block ground = world.getBlock(x, y - 1, z);
            if (random.nextInt(40) == 0 && (ground == Blocks.soul_sand || ground == NetherBlocks.soulSoil))
                world.playSound(midX, y + 0.5D, midZ, SOUND + "ambient", 1, 1, false);
            if (random.nextInt(6) == 0) NetherModule.get()
                .showWhiteSmoke(world, midX, y + 0.5D, midZ);
            return;
        }
        if (random.nextInt(40) == 0) world.playSound(midX, y + 0.5D, midZ, SOUND + "ambient_water", 1, 1, false);
        if (random.nextInt(6) == 0) world.spawnParticle(
            "happyVillager",
            midX + (random.nextFloat() * 2 - 1) / 3,
            y + 0.9D,
            midZ + (random.nextFloat() * 2 - 1) / 3,
            0,
            random.nextFloat(),
            0);
    }
}
