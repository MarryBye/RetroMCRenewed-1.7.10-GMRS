package com.marrybye.retromcrenewed.modules.building.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.BlockBed;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.ITemporaryBed;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.client.model.BlockModels;
import com.marrybye.retromcrenewed.common.client.model.IModelBlock;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * StrawBedBlock of 26.4: a bed for one night. It falls apart when its player leaves it and does not become the place to
 * respawn, see EntityPlayerMixin. In other dimensions it falls apart without an explosion.
 */
public class BlockStrawBed extends BlockBed implements IModelBlock, ITemporaryBed {

    /** Of the straw, on which one lies; the pillow is higher. */
    public static final float HEIGHT = 0.25F;
    private static final float PILLOW = 5 / 16F;
    private static final int[] FORWARD_X = { 0, -1, 0, 1 };
    private static final int[] FORWARD_Z = { 1, 0, -1, 0 };

    public BlockStrawBed() {
        this.setHardness(0.2F);
        this.setStepSound(new ModernSound("straw_bed"));
        this.disableStats();
        ModernBlocks.setup(this, "straw_bed", null);
    }

    /** Both halves at once, without drops. */
    public static void fallApart(World world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        int step = isBlockHeadOfBed(meta) ? -1 : 1;
        int otherX = x + step * FORWARD_X[getDirection(meta)];
        int otherZ = z + step * FORWARD_Z[getDirection(meta)];
        world
            .playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, RetroMCRenewed.MODID + ":block.straw_bed.break_leave", 1, 1);
        world.playAuxSFX(2001, x, y, z, getIdFromBlock(world.getBlock(x, y, z)) + (meta << 12));
        // Without telling the neighbours, or the other half would drop the item.
        boolean whole = world.getBlock(otherX, y, otherZ) instanceof BlockStrawBed;
        world.setBlock(x, y, z, Blocks.air, 0, 2);
        if (whole) world.setBlock(otherX, y, otherZ, Blocks.air, 0, 2);
        world.notifyBlockChange(x, y, z, Blocks.air);
        world.notifyBlockChange(otherX, y, otherZ, Blocks.air);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (world.provider.isSurfaceWorld())
            return super.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
        if (!world.isRemote) fallApart(world, x, y, z);
        return true;
    }

    @Override
    public boolean isBed(IBlockAccess world, int x, int y, int z, EntityLivingBase player) {
        return true;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        this.setBlockBounds(0, 0, 0, 1, isBlockHeadOfBed(world.getBlockMetadata(x, y, z)) ? PILLOW : HEIGHT, 1);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list,
        Entity entity) {
        this.setBlockBounds(0, 0, 0, 1, HEIGHT, 1);
        super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
        int meta = world.getBlockMetadata(x, y, z);
        if (!isBlockHeadOfBed(meta)) return;
        float forwardX = FORWARD_X[getDirection(meta)];
        float forwardZ = FORWARD_Z[getDirection(meta)];
        this.setBlockBounds(
            Math.max(0, forwardX / 2),
            0,
            Math.max(0, forwardZ / 2),
            Math.min(1, 1 + forwardX / 2),
            PILLOW,
            Math.min(1, 1 + forwardZ / 2));
        super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return isBlockHeadOfBed(meta) ? null : ModernBlocks.getItem("straw_bed");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getItem(World world, int x, int y, int z) {
        return ModernBlocks.getItem("straw_bed");
    }

    @Override
    public String getModel(int meta) {
        return isBlockHeadOfBed(meta) ? "straw_bed_head" : "straw_bed_foot";
    }

    /** Unlike the other beds, the model lies to the south. */
    @Override
    public int getModelRotation(int meta) {
        return getDirection(meta);
    }

    @Override
    public int getRenderType() {
        return ModernBlocks.modelRenderId;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return this.blockIcon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon(RetroMCRenewed.MODID + ":straw_bed_particle");
        BlockModels.load(register, "straw_bed_foot");
        BlockModels.load(register, "straw_bed_head");
    }
}
