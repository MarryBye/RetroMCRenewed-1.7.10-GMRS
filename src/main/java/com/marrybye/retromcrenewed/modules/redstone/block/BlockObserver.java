package com.marrybye.retromcrenewed.modules.redstone.block;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.IPlacedModel;
import com.marrybye.retromcrenewed.common.block.PlacedModelRenderTypes;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** ObserverBlock of 26.4: gives a short signal behind it when the block in front of it changes. */
public class BlockObserver extends Block implements IPlacedModel {

    private static final int POWERED = 8;
    private static final int DELAY = 2;
    /** Turns of the model for down, up, north, south, west and east. */
    private static final int[] ROTATIONS = { 1, 3, 0, 2 << 2, 3 << 2, 1 << 2 };
    /** Sides as {@code canConnectRedstone} counts them: south, west, north and east of the wire. */
    private static final int[] WIRE_SIDES = { 3, 4, 2, 5 };

    @SideOnly(Side.CLIENT)
    private IIcon top;
    @SideOnly(Side.CLIENT)
    private IIcon front;
    @SideOnly(Side.CLIENT)
    private IIcon back;

    public BlockObserver() {
        super(Material.rock);
        this.setHardness(3);
        this.setHarvestLevel("pickaxe", 0);
        this.setStepSound(soundTypePiston);
        this.setBlockName("retromcrenewed.observer");
        this.setCreativeTab(CreativeTabs.tabRedstone);
    }

    private static int getFacing(int meta) {
        return meta & 7;
    }

    /** A block changed, also if only its metadata did: {@code updateShape} of the observers around it. */
    public static void onChanged(World world, Chunk chunk, int x, int y, int z) {
        for (int side = 0; side < 6; side++) {
            int nx = x + Facing.offsetsXForSide[side];
            int ny = y + Facing.offsetsYForSide[side];
            int nz = z + Facing.offsetsZForSide[side];
            if (ny < 0 || ny > 255) continue;
            boolean inside = nx >> 4 == chunk.xPosition && nz >> 4 == chunk.zPosition;
            if (!inside && !world.blockExists(nx, ny, nz)) continue;
            Block block = inside ? chunk.getBlock(nx & 15, ny, nz & 15) : world.getBlock(nx, ny, nz);
            if (block instanceof BlockObserver observer
                && world.getBlockMetadata(nx, ny, nz) == Facing.oppositeSide[side]) observer.start(world, nx, ny, nz);
        }
    }

    /** Also when a piston has moved it. */
    public void start(World world, int x, int y, int z) {
        world.scheduleBlockUpdate(x, y, z, this, DELAY);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z);
        world.setBlockMetadataWithNotify(x, y, z, meta ^ POWERED, 2);
        if ((meta & POWERED) == 0) world.scheduleBlockUpdate(x, y, z, this, DELAY);
        this.updateBehind(world, x, y, z, meta);
    }

    private void updateBehind(World world, int x, int y, int z, int meta) {
        int facing = getFacing(meta);
        int bx = x - Facing.offsetsXForSide[facing];
        int by = y - Facing.offsetsYForSide[facing];
        int bz = z - Facing.offsetsZForSide[facing];
        world.notifyBlockOfNeighborChange(bx, by, bz, this);
        world.notifyBlocksOfNeighborChange(bx, by, bz, this, facing);
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    @Override
    public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
        return world.getBlockMetadata(x, y, z) == (side | POWERED) ? 15 : 0;
    }

    @Override
    public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side) {
        return this.isProvidingWeakPower(world, x, y, z, side);
    }

    @Override
    public boolean canConnectRedstone(IBlockAccess world, int x, int y, int z, int side) {
        return side >= 0 && side < WIRE_SIDES.length
            && getFacing(world.getBlockMetadata(x, y, z)) == Facing.oppositeSide[WIRE_SIDES[side]];
    }

    /** One that a piston has moved while it was powered has no tick to turn it off. */
    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        if (world.isRemote || (meta & POWERED) == 0) return;
        world.setBlockMetadataWithNotify(x, y, z, getFacing(meta), 2);
        this.updateBehind(world, x, y, z, meta);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if ((meta & POWERED) != 0) this.updateBehind(world, x, y, z, meta);
        super.breakBlock(world, x, y, z, block, meta);
    }

    /** It watches what the player looks at. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        world.setBlockMetadataWithNotify(x, y, z, getLooking(placer), 2);
    }

    /** {@code Entity.getNearestViewDirection}. */
    public static int getLooking(EntityLivingBase entity) {
        float yaw = entity.rotationYaw * (float) Math.PI / 180.0F;
        float pitch = entity.rotationPitch * (float) Math.PI / 180.0F;
        float flat = MathHelper.cos(pitch);
        float x = -MathHelper.sin(yaw) * flat;
        float y = -MathHelper.sin(pitch);
        float z = MathHelper.cos(yaw) * flat;
        if (Math.abs(y) > Math.max(Math.abs(x), Math.abs(z))) return y < 0 ? 0 : 1;
        return Math.abs(x) > Math.abs(z) ? x < 0 ? 4 : 5 : z < 0 ? 2 : 3;
    }

    @Override
    public boolean isNormalCube(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return true;
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return (meta & POWERED) != 0 ? "observer_on" : "observer";
    }

    @Override
    public int getModelRotation(int meta) {
        return ROTATIONS[getFacing(meta) % 6];
    }

    @Override
    public int getRenderType() {
        return PlacedModelRenderTypes.model;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("retromcrenewed:observer_side");
        this.top = register.registerIcon("retromcrenewed:observer_top");
        this.front = register.registerIcon("retromcrenewed:observer_front");
        this.back = register.registerIcon("retromcrenewed:observer_back");
    }

    /** For particles, and for renderers that do not know models. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        int facing = getFacing(meta) % 6;
        if (side == facing) return this.front;
        if (side == Facing.oppositeSide[facing]) return this.back;
        return side < 2 || facing < 2 && side < 4 ? this.top : this.blockIcon;
    }
}
