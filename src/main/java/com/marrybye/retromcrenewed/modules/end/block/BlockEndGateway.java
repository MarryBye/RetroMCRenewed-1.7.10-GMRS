package com.marrybye.retromcrenewed.modules.end.block;

import java.util.Random;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityEndGateway;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** EndGatewayBlock of 26.4. */
public class BlockEndGateway extends BlockContainer {

    private static final int INVISIBLE = -1;

    public BlockEndGateway() {
        super(Material.portal);
        this.setBlockUnbreakable();
        this.setResistance(6000000);
        this.setLightLevel(1);
        this.setBlockName(RetroMCRenewed.MODID + ".end_gateway");
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityEndGateway();
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return INVISIBLE;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("obsidian");
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && !entity.isDead && world.getTileEntity(x, y, z) instanceof TileEntityEndGateway gateway)
            gateway.teleport(entity);
    }

    /** Whether something of the block is seen on this side. */
    public static boolean isOpen(World world, int x, int y, int z, ForgeDirection side) {
        return !world.getBlock(x + side.offsetX, y + side.offsetY, z + side.offsetZ)
            .isOpaqueCube();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (!isOpen(world, x, y, z, side)) continue;
            double atX = x + random.nextDouble();
            double atY = y + random.nextDouble();
            double atZ = z + random.nextDouble();
            double motionX = (random.nextDouble() - 0.5D) * 0.5D;
            double motionY = (random.nextDouble() - 0.5D) * 0.5D;
            double motionZ = (random.nextDouble() - 0.5D) * 0.5D;
            int flip = random.nextInt(2) * 2 - 1;
            if (random.nextBoolean()) {
                atZ = z + 0.5D + 0.25D * flip;
                motionZ = random.nextFloat() * 2 * flip;
            } else {
                atX = x + 0.5D + 0.25D * flip;
                motionX = random.nextFloat() * 2 * flip;
            }
            world.spawnParticle("portal", atX, atY, atZ, motionX, motionY, motionZ);
        }
    }
}
