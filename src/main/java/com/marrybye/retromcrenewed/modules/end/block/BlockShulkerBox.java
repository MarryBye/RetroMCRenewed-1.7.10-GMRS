package com.marrybye.retromcrenewed.modules.end.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.IPlacedLook;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.end.EndGuis;
import com.marrybye.retromcrenewed.modules.end.ShulkerShape;
import com.marrybye.retromcrenewed.modules.end.item.ItemShulkerBox;
import com.marrybye.retromcrenewed.modules.end.tile.TileEntityShulkerBox;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** ShulkerBoxBlock of 26.4: a chest that keeps its content when it is broken. The metadata is the side of the lid. */
public class BlockShulkerBox extends BlockContainer implements IPlacedLook {

    public static final int NO_COLOR = -1;
    /** All colours and none. */
    private static final int LOOKS = DyeColors.COUNT + 1;
    /** Every tool and the hand get it, but only pickaxes are fast. */
    private static final Material SHELL = new Material(MapColor.purpleColor);

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockShulkerBox() {
        super(SHELL);
        this.setHardness(2);
        this.setStepSound(soundTypeStone);
        this.setLightOpacity(1);
        this.setHarvestLevel("pickaxe", 0);
        this.setBlockName("retromcrenewed.shulker_box");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    /** The larger boxes continue the numbers of the colours. Null for the box of 26.4. */
    public static ChestTier getTier(ItemStack stack) {
        return ChestTier.fromNumber(stack.getItemDamage() / LOOKS);
    }

    public static int getDamage(int color, ChestTier tier) {
        return color + 1 + ChestTier.toNumber(tier) * LOOKS;
    }

    /** The colour of wool or {@link #NO_COLOR}. */
    public static int getColor(ItemStack stack) {
        return stack.getItemDamage() % LOOKS - 1;
    }

    private static int getColor(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box ? box.getColor() : NO_COLOR;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int damage = 0; damage <= DyeColors.COUNT; damage++) list.add(new ItemStack(item, 1, damage));
        for (ChestTier tier : ChestTier.values()) list.add(new ItemStack(item, 1, getDamage(NO_COLOR, tier)));
    }

    public static ForgeDirection getFacing(int meta) {
        ForgeDirection facing = ForgeDirection.getOrientation(meta & 7);
        return facing == ForgeDirection.UNKNOWN ? ForgeDirection.UP : facing;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityShulkerBox();
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return side;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box) box.readFromItem(stack);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote && world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box
            && this.canOpen(world, x, y, z, box))
            player.openGui(RetroMCRenewed.instance, EndGuis.SHULKER_BOX, world, x, y, z);
        return true;
    }

    private boolean canOpen(World world, int x, int y, int z, TileEntityShulkerBox box) {
        return !box.isClosed() || ShulkerShape
            .isFree(world, ShulkerShape.getLidPath(x, y, z, getFacing(world.getBlockMetadata(x, y, z)), 0, 0.5D));
    }

    private ItemStack createStack(TileEntityShulkerBox box) {
        ItemStack stack = new ItemStack(this, 1, box == null ? 0 : getDamage(box.getColor(), box.getTier()));
        if (box != null) box.writeToItem(stack);
        return stack;
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        drops.add(this.createStack(world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box ? box : null));
        return drops;
    }

    /** Explosions do not destroy it. */
    @Override
    public void dropBlockAsItemWithChance(World world, int x, int y, int z, int meta, float chance, int fortune) {
        super.dropBlockAsItemWithChance(world, x, y, z, meta, 1, fortune);
    }

    @Override
    public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
        if (world.isRemote || !player.capabilities.isCreativeMode) return;
        if (world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box && !box.isEmpty())
            this.dropBlockAsItem(world, x, y, z, this.createStack(box));
    }

    /** The block stays until {@link #harvestBlock} has asked for the drops, which are in the tile entity. */
    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        return willHarvest || super.removedByPlayer(world, player, x, y, z, false);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        super.harvestBlock(world, player, x, y, z, meta);
        world.setBlockToAir(x, y, z);
    }

    @Override
    protected boolean canSilkHarvest() {
        return false;
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
        return new ItemStack(
            this,
            1,
            world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box ? getDamage(box.getColor(), box.getTier())
                : 0);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        super.breakBlock(world, x, y, z, block, meta);
        world.func_147453_f(x, y, z, block);
    }

    private static AxisAlignedBB getBox(IBlockAccess world, int x, int y, int z) {
        double open = world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box ? box.getProgress(1) * 0.5D : 0;
        return ShulkerShape.getBox(0, 0, 0, getFacing(world.getBlockMetadata(x, y, z)), open);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        AxisAlignedBB box = getBox(world, x, y, z);
        this.setBlockBounds(
            (float) box.minX,
            (float) box.minY,
            (float) box.minZ,
            (float) box.maxX,
            (float) box.maxY,
            (float) box.maxZ);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return getBox(world, x, y, z).offset(x, y, z);
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list,
        Entity entity) {
        AxisAlignedBB box = this.getCollisionBoundingBoxFromPool(world, x, y, z);
        if (mask.intersectsWith(box)) list.add(box);
    }

    @Override
    public void setBlockBoundsForItemRender() {
        this.setBlockBounds(0, 0, 0, 1, 1, 1);
    }

    /** While it is open, only its bottom carries something. */
    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return !(world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box) || box.isClosed()
            || side == getFacing(world.getBlockMetadata(x, y, z)).getOpposite();
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box
            ? Container.calcRedstoneFromInventory(box)
            : 0;
    }

    /** Pistons break it. */
    @Override
    public int getMobilityFlag() {
        return 1;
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
        return -1;
    }

    /** For the particles. */
    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.icons = new IIcon[DyeColors.COUNT + 1];
        for (int i = 0; i < this.icons.length; i++)
            this.icons[i] = register.registerIcon("retromcrenewed:" + getName(i));
        this.blockIcon = this.icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        return this.icons[getColor(world, x, y, z) + 1];
    }

    /** By the damage of the item. */
    public static String getName(int damage) {
        int color = damage % LOOKS - 1;
        return color >= 0 ? DyeColors.getName(color) + "_shulker_box" : "shulker_box";
    }

    public static boolean isBox(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemShulkerBox;
    }
}
