package com.marrybye.retromcrenewed.modules.animals.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.modules.animals.AnimalItems;
import com.marrybye.retromcrenewed.modules.animals.AnimalsModule;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityBee;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Bee nest and beehive of 26.4. Metadata: the front as a side minus 2, and 4 when it is full of honey. */
public class BlockBeehive extends BlockContainer {

    static final int FULL = 4;
    /** The fronts of a player who looks south, west, north and east. */
    private static final int[] FRONTS = { 0, 3, 1, 2 };
    private static final int HONEYCOMBS = 3;

    private final String name;
    private final boolean natural;

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockBeehive(String name, boolean natural) {
        super(Material.wood);
        this.name = name;
        this.natural = natural;
        this.setHardness(natural ? 0.3F : 0.6F);
        this.setStepSound(soundTypeWood);
        this.setHarvestLevel("axe", 0);
        this.setBlockName("retromcrenewed." + name);
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    public static ForgeDirection getFront(int meta) {
        return ForgeDirection.getOrientation((meta & 3) + 2);
    }

    /** Metadata for a front. */
    public static int getMeta(ForgeDirection front) {
        return front.ordinal() - 2;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityBeehive();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int front = FRONTS[MathHelper.floor_double(placer.rotationYaw * 4 / 360 + 0.5D) & 3];
        if (!(world.getTileEntity(x, y, z) instanceof TileEntityBeehive hive)) return;
        if (stack.hasTagCompound()) hive.readContent(
            stack.getTagCompound()
                .getCompoundTag("BlockEntityTag"));
        int full = hive.getHoney() >= TileEntityBeehive.MAX_HONEY ? FULL : 0;
        world.setBlockMetadataWithNotify(x, y, z, front | full, 2);
    }

    // Honey

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        ItemStack held = player.getHeldItem();
        if (held == null || (world.getBlockMetadata(x, y, z) & FULL) == 0) return false;
        boolean shears = held.getItem() == Items.shears;
        if (!shears && held.getItem() != Items.glass_bottle) return false;
        if (world.isRemote || !(world.getTileEntity(x, y, z) instanceof TileEntityBeehive hive)) return true;
        player.addStat(StatList.objectUseStats[Item.getIdFromItem(held.getItem())], 1);
        if (shears) {
            this.shear(world, x, y, z);
            held.damageItem(1, player);
        } else {
            world.playSoundAtEntity(player, "retromcrenewed:item.bottle.fill", 1, 1);
            ItemStack bottle = new ItemStack(AnimalItems.honeyBottle);
            if (!player.capabilities.isCreativeMode) held.stackSize--;
            if (held.stackSize <= 0) player.inventory.setInventorySlotContents(player.inventory.currentItem, bottle);
            else if (!player.inventory.addItemStackToInventory(bottle))
                player.dropPlayerItemWithRandomChoice(bottle, false);
            player.inventoryContainer.detectAndSendChanges();
        }
        hive.harvest(player);
        return true;
    }

    private void shear(World world, int x, int y, int z) {
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "retromcrenewed:block.beehive.shear", 1, 1);
        this.dropBlockAsItem(world, x, y, z, new ItemStack(AnimalItems.honeycomb, HONEYCOMBS));
    }

    /** For dispensers. Gives whether there was honey. */
    public static boolean harvest(World world, int x, int y, int z, boolean shears) {
        if (!(world.getBlock(x, y, z) instanceof BlockBeehive block) || (world.getBlockMetadata(x, y, z) & FULL) == 0
            || !(world.getTileEntity(x, y, z) instanceof TileEntityBeehive hive)) return false;
        if (shears) block.shear(world, x, y, z);
        hive.harvest(null);
        return true;
    }

    /** Bees nearby attack one of the players nearby. */
    @SuppressWarnings("unchecked")
    static void angerBees(World world, int x, int y, int z) {
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1)
            .expand(8, 6, 8);
        List<EntityBee> bees = world.getEntitiesWithinAABB(EntityBee.class, area);
        List<EntityPlayer> players = world.getEntitiesWithinAABB(EntityPlayer.class, area);
        if (players.isEmpty()) return;
        for (EntityBee bee : bees)
            if (bee.getAttackTarget() == null) bee.attack(players.get(world.rand.nextInt(players.size())));
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return world.getTileEntity(x, y, z) instanceof TileEntityBeehive hive ? hive.getHoney() : 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if ((world.getBlockMetadata(x, y, z) & FULL) == 0 || random.nextFloat() < 0.3F) return;
        Block below = world.getBlock(x, y - 1, z);
        if (below.isOpaqueCube() || below.getMaterial()
            .isLiquid()) return;
        AnimalsModule.get()
            .showHoney(world, x + random.nextDouble(), y - 0.05D, z + random.nextDouble());
    }

    // Breaking

    private ItemStack createStack(TileEntityBeehive hive) {
        ItemStack stack = new ItemStack(this);
        if (hive != null && (!hive.isEmpty() || hive.getHoney() > 0))
            stack.setTagInfo("BlockEntityTag", hive.writeContent(new NBTTagCompound()));
        return stack;
    }

    @Override
    public void onBlockHarvested(World world, int x, int y, int z, int meta, EntityPlayer player) {
        if (world.isRemote || !player.capabilities.isCreativeMode) return;
        if (!(world.getTileEntity(x, y, z) instanceof TileEntityBeehive hive)) return;
        ItemStack stack = this.createStack(hive);
        if (stack.hasTagCompound()) this.dropBlockAsItem(world, x, y, z, stack);
    }

    /** The block stays until {@link #harvestBlock} has looked at its content. */
    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        return willHarvest || super.removedByPlayer(world, player, x, y, z, false);
    }

    /** Silk Touch takes the bees along, otherwise they come out. */
    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        player.addStat(StatList.mineBlockStatArray[getIdFromBlock(this)], 1);
        player.addExhaustion(0.025F);
        TileEntityBeehive hive = world.getTileEntity(x, y, z) instanceof TileEntityBeehive tile ? tile : null;
        boolean silk = EnchantmentHelper.getSilkTouchModifier(player);
        if (silk) this.dropBlockAsItem(world, x, y, z, this.createStack(hive));
        else if (!this.natural) this.dropBlockAsItem(world, x, y, z, new ItemStack(this));
        if (hive != null && !silk) {
            hive.releaseAll(player);
            angerBees(world, x, y, z);
        }
        world.setBlockToAir(x, y, z);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
        return this.natural ? new ArrayList<>() : super.getDrops(world, x, y, z, metadata, fortune);
    }

    @Override
    public void onBlockExploded(World world, int x, int y, int z, Explosion explosion) {
        if (!world.isRemote && world.getTileEntity(x, y, z) instanceof TileEntityBeehive hive) hive.releaseAll(null);
        super.onBlockExploded(world, x, y, z, explosion);
    }

    /** Drops a stack without the chance of an explosion. */
    @Override
    protected void dropBlockAsItem(World world, int x, int y, int z, ItemStack stack) {
        if (world.isRemote || !world.getGameRules()
            .getGameRuleBooleanValue("doTileDrops")) return;
        EntityItem item = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, stack);
        item.delayBeforeCanPickup = 10;
        world.spawnEntityInWorld(item);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        String path = "retromcrenewed:" + this.name;
        this.icons = new IIcon[] { register.registerIcon(path + (this.natural ? "_bottom" : "_end")),
            register.registerIcon(path + (this.natural ? "_top" : "_end")), register.registerIcon(path + "_side"),
            register.registerIcon(path + "_front"), register.registerIcon(path + "_front_honey") };
        this.blockIcon = this.icons[2];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (side < 2) return this.icons[side];
        if (side != (meta & 3) + 2) return this.icons[2];
        return this.icons[(meta & FULL) != 0 ? 4 : 3];
    }
}
