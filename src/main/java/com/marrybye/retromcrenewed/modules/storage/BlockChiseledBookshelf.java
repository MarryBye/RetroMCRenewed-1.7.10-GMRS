package com.marrybye.retromcrenewed.modules.storage;

import java.util.Random;
import java.util.function.ObjIntConsumer;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.HorizontalFacing;
import com.marrybye.retromcrenewed.common.block.IPlacedModel;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.block.PlacedModelRenderTypes;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** ChiseledBookShelfBlock of 26.4: six books, each with a place of its own. */
public class BlockChiseledBookshelf extends Block implements IPlacedModel {

    private static final String[] SLOTS = { "top_left", "top_mid", "top_right", "bottom_left", "bottom_mid",
        "bottom_right" };
    private static final String SOUND = "retromcrenewed:block.chiseled_bookshelf.";

    @SideOnly(Side.CLIENT)
    private IIcon top;

    public BlockChiseledBookshelf() {
        super(Material.wood);
        this.setHardness(1.5F);
        this.setHarvestLevel("axe", 0);
        this.setStepSound(new ModernSound("chiseled_bookshelf"));
        ModernBlocks.setup(this, "chiseled_bookshelf", CreativeTabs.tabDecorations);
    }

    static boolean isBook(ItemStack stack) {
        return stack != null && (stack.getItem() == Items.book || stack.getItem() == Items.writable_book
            || stack.getItem() == Items.written_book
            || stack.getItem() == Items.enchanted_book);
    }

    static String getModelOf(int slot, boolean occupied) {
        return "chiseled_bookshelf_" + (occupied ? "occupied" : "empty") + "_slot_" + SLOTS[slot];
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return world == null ? "chiseled_bookshelf_inventory" : "chiseled_bookshelf";
    }

    @Override
    public int getModelRotation(int meta) {
        return HorizontalFacing.getRotation(meta);
    }

    @Override
    public void forEachModel(IBlockAccess world, int x, int y, int z, int meta, ObjIntConsumer<String> models) {
        int rotation = this.getModelRotation(meta);
        models.accept(this.getModel(world, x, y, z, meta), rotation);
        TileEntityBookshelf shelf = world.getTileEntity(x, y, z) instanceof TileEntityBookshelf tile ? tile : null;
        for (int slot = 0; slot < SLOTS.length; slot++)
            models.accept(getModelOf(slot, shelf != null && shelf.getStackInSlot(slot) != null), rotation);
    }

    @Override
    public int getRenderType() {
        return PlacedModelRenderTypes.model;
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityBookshelf();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getOpposite(HorizontalFacing.getLooking(placer)), 2);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        int slot = HorizontalFacing.getHitSlot(world.getBlockMetadata(x, y, z), side, hitX, hitY, hitZ, 3, 2);
        if (slot < 0 || !(world.getTileEntity(x, y, z) instanceof TileEntityBookshelf shelf)) return false;
        ItemStack held = player.getHeldItem();
        ItemStack book = shelf.getStackInSlot(slot);
        if (world.isRemote) return true;
        if (book != null) {
            shelf.setInventorySlotContents(slot, null);
            play(world, x, y, z, "pickup", book);
            if (!player.inventory.addItemStackToInventory(book)) player.dropPlayerItemWithRandomChoice(book, false);
            player.inventoryContainer.detectAndSendChanges();
        } else if (isBook(held)) {
            ItemStack added = held.copy();
            added.stackSize = 1;
            shelf.setInventorySlotContents(slot, added);
            play(world, x, y, z, "insert", added);
            if (!player.capabilities.isCreativeMode && --held.stackSize <= 0)
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
        return true;
    }

    private static void play(World world, int x, int y, int z, String action, ItemStack book) {
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            SOUND + action + (book.getItem() == Items.enchanted_book ? ".enchanted" : ""),
            1,
            1);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world.getTileEntity(x, y, z) instanceof TileEntityBookshelf shelf) shelf.dropContents();
        super.breakBlock(world, x, y, z, block, meta);
        world.removeTileEntity(x, y, z);
    }

    /** Like a bookshelf it is only kept with silk touch. */
    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public boolean canSilkHarvest(World world, EntityPlayer player, int x, int y, int z, int meta) {
        return true;
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(this);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return world.getTileEntity(x, y, z) instanceof TileEntityBookshelf shelf ? shelf.getLastSlot() + 1 : 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.blockIcon = register.registerIcon("retromcrenewed:chiseled_bookshelf_side");
        this.top = register.registerIcon("retromcrenewed:chiseled_bookshelf_top");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side < 2 ? this.top : this.blockIcon;
    }
}
