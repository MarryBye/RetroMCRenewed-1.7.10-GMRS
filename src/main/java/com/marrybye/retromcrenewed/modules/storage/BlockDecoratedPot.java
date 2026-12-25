package com.marrybye.retromcrenewed.modules.storage;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.BrokenTiles;
import com.marrybye.retromcrenewed.common.block.HorizontalFacing;
import com.marrybye.retromcrenewed.common.block.IProjectileTarget;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.waterlogging.IWaterloggable;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** DecoratedPotBlock of 26.4. The metadata is where the player looked that placed it. */
public class BlockDecoratedPot extends Block implements IProjectileTarget, IWaterloggable {

    private static final float EDGE = 1 / 16F;

    public BlockDecoratedPot() {
        super(Material.circuits);
        this.setHardness(0);
        this.setStepSound(new ModernSound("decorated_pot"));
        this.setLightOpacity(0);
        this.setBlockBounds(EDGE, 0, EDGE, 1 - EDGE, 1, 1 - EDGE);
        ModernBlocks.setup(this, "decorated_pot", CreativeTabs.tabDecorations);
    }

    private static TileEntityDecoratedPot getTile(World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityDecoratedPot pot ? pot : null;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    /** The renderer of its tile entity draws it. */
    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityDecoratedPot();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getLooking(placer), 2);
        TileEntityDecoratedPot pot = getTile(world, x, y, z);
        if (pot != null) pot.setSides(PotDecorations.read(stack));
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        TileEntityDecoratedPot pot = getTile(world, x, y, z);
        if (pot == null) return false;
        if (world.isRemote) return true;
        ItemStack held = player.getHeldItem();
        ItemStack inside = pot.getStackInSlot(0);
        boolean fits = held != null
            && (inside == null || inside.isItemEqual(held) && ItemStack.areItemStackTagsEqual(inside, held)
                && inside.stackSize < inside.getMaxStackSize());
        if (!fits) {
            play(world, x, y, z, "insert_fail", 1);
            pot.wobble(TileEntityDecoratedPot.NEGATIVE);
            return true;
        }
        ItemStack added = held.copy();
        added.stackSize = inside == null ? 1 : inside.stackSize + 1;
        pot.setInventorySlotContents(0, added);
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0)
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        pot.wobble(TileEntityDecoratedPot.POSITIVE);
        play(world, x, y, z, "insert", 0.7F + 0.5F * added.stackSize / added.getMaxStackSize());
        return true;
    }

    private static void play(World world, int x, int y, int z, String sound, float pitch) {
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "retromcrenewed:block.decorated_pot." + sound, 1, pitch);
    }

    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int event, int data) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile != null && tile.receiveClientEvent(event, data);
    }

    /** The tag {@code breaks_decorated_pots}. */
    private static boolean isTool(ItemStack stack) {
        return stack != null && (stack.getItem() instanceof ItemTool || stack.getItem() instanceof ItemSword
            || stack.getItem() instanceof ItemHoe
            || !stack.getItem()
                .getToolClasses(stack)
                .isEmpty());
    }

    @Override
    public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
        if (isTool(player.getHeldItem()) && !EnchantmentHelper.getSilkTouchModifier(player)) crack(world, x, y, z);
    }

    private static void crack(World world, int x, int y, int z) {
        TileEntityDecoratedPot pot = getTile(world, x, y, z);
        if (world.isRemote || pot == null) return;
        pot.cracked = true;
        play(world, x, y, z, "shatter", 1);
    }

    @Override
    public void onProjectileHit(World world, int x, int y, int z, Entity projectile, Vec3 hit, int side) {
        crack(world, x, y, z);
        world.func_147480_a(x, y, z, true);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BrokenTiles.remember(world, x, y, z);
        TileEntityDecoratedPot pot = getTile(world, x, y, z);
        if (pot != null) pot.dropContents();
        super.breakBlock(world, x, y, z, block, meta);
        world.removeTileEntity(x, y, z);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        TileEntityDecoratedPot pot = BrokenTiles.find(world, x, y, z) instanceof TileEntityDecoratedPot tile ? tile
            : null;
        int[] sides = pot == null ? PotDecorations.none() : pot.getSides();
        if (pot != null && pot.cracked) for (int side : sides) drops.add(PotDecorations.toItem(side));
        else drops.add(PotDecorations.createPot(sides));
        return drops;
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
        TileEntityDecoratedPot pot = getTile(world, x, y, z);
        return PotDecorations.createPot(pot == null ? PotDecorations.none() : pot.getSides());
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntityDecoratedPot pot = getTile(world, x, y, z);
        return pot == null ? 0 : pot.getFullness();
    }

    /** For the particles. */
    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("hardened_clay");
    }
}
