package com.marrybye.retromcrenewed.modules.redstone.crafter;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.HorizontalFacing;
import com.marrybye.retromcrenewed.common.block.IPlacedModel;
import com.marrybye.retromcrenewed.common.block.PlacedModelRenderTypes;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.redstone.block.BlockObserver;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * CrafterBlock of 26.4. The metadata is the front and, if that is above or below, where the top points: 0 to 3 for the
 * horizontal ones, plus 4 up, plus 8 down.
 */
public class BlockCrafter extends Block implements IPlacedModel {

    public static final int GUI = 10;

    private static final int UP = 4;
    private static final int DOWN = 8;
    private static final int DELAY = 4;
    private static final int SPEED = 6;
    /** Turns around Y for a top in the north, south, west and east. */
    private static final int[] TURNS_UP = { 2, 0, 1, 3 };
    private static final int[] TURNS_DOWN = { 0, 2, 3, 1 };

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public BlockCrafter() {
        super(Material.rock);
        this.setHardness(1.5F);
        // 3.5 in 26.4: vanilla multiplies this by three and divides it by five.
        this.setResistance(3.5F * 5 / 3);
        this.setHarvestLevel("pickaxe", 0);
        this.setStepSound(soundTypePiston);
        ModernBlocks.setup(this, "crafter", CreativeTabs.tabRedstone);
    }

    static int getFront(int meta) {
        if ((meta & DOWN) != 0) return 0;
        return (meta & UP) != 0 ? 1 : HorizontalFacing.getSide(meta);
    }

    private static TileEntityCrafter getTile(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityCrafter crafter ? crafter : null;
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        TileEntityCrafter crafter = world == null ? null : getTile(world, x, y, z);
        if (crafter == null) return "crafter";
        return "crafter" + (crafter.isCrafting() ? "_crafting" : "") + (crafter.isTriggered() ? "_triggered" : "");
    }

    @Override
    public int getModelRotation(int meta) {
        if ((meta & DOWN) != 0) return 1 | TURNS_DOWN[meta & 3] << 2;
        return (meta & UP) != 0 ? 3 | TURNS_UP[meta & 3] << 2 : HorizontalFacing.getRotation(meta);
    }

    @Override
    public int getRenderType() {
        return PlacedModelRenderTypes.model;
    }

    @Override
    public boolean isNormalCube(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return true;
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityCrafter();
    }

    /** The front is towards the player. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int looking = HorizontalFacing.getLooking(placer);
        int meta = switch (BlockObserver.getLooking(placer)) {
            case 0 -> UP | looking;
            case 1 -> DOWN | HorizontalFacing.getOpposite(looking);
            default -> Facing.oppositeSide[BlockObserver.getLooking(placer)] - 2;
        };
        world.setBlockMetadataWithNotify(x, y, z, meta, 2);
        if (!world.isRemote) this.onNeighborBlockChange(world, x, y, z, this);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) player.openGui(RetroMCRenewed.instance, GUI, world, x, y, z);
        return true;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        TileEntityCrafter crafter = getTile(world, x, y, z);
        if (world.isRemote || crafter == null) return;
        boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
        if (powered == crafter.isTriggered()) return;
        if (powered) world.scheduleBlockUpdate(x, y, z, this, DELAY);
        crafter.setTriggered(powered);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        TileEntityCrafter crafter = getTile(world, x, y, z);
        if (world.isRemote || crafter == null) return;
        ItemStack result = crafter.findResult();
        if (result == null) {
            play(world, x, y, z, "fail");
            return;
        }
        crafter.startCrafting();
        int front = getFront(world.getBlockMetadata(x, y, z));
        ItemStack[] remains = new ItemStack[TileEntityCrafter.SIZE];
        for (int slot = 0; slot < remains.length; slot++) remains[slot] = getRemains(crafter.getStackInSlot(slot));
        dispense(world, x, y, z, front, crafter, result);
        for (ItemStack stack : remains) if (stack != null) dispense(world, x, y, z, front, crafter, stack);
        for (int slot = 0; slot < remains.length; slot++) crafter.decrStackSize(slot, 1);
    }

    /** What stays of an ingredient, like in {@code SlotCrafting}. */
    private static ItemStack getRemains(ItemStack stack) {
        if (stack == null || !stack.getItem()
            .hasContainerItem(stack)) return null;
        ItemStack remains = stack.getItem()
            .getContainerItem(stack);
        boolean worn = remains != null && remains.isItemStackDamageable()
            && remains.getItemDamage() > remains.getMaxDamage();
        return worn ? null : remains;
    }

    private static void dispense(World world, int x, int y, int z, int front, TileEntityCrafter crafter,
        ItemStack stack) {
        int nextX = x + Facing.offsetsXForSide[front];
        int nextY = y + Facing.offsetsYForSide[front];
        int nextZ = z + Facing.offsetsZForSide[front];
        IInventory into = TileEntityHopper.func_145893_b(world, nextX, nextY, nextZ);
        ItemStack left = stack.copy();
        if (into != null) {
            // Another crafter gets them one by one, so that it spreads them.
            boolean single = into instanceof TileEntityCrafter || left.stackSize > into.getInventoryStackLimit();
            int side = Facing.oppositeSide[front];
            while (left != null) {
                int before = left.stackSize;
                ItemStack part = left.splitStack(single ? 1 : before);
                ItemStack rest = TileEntityHopper.func_145889_a(into, part, side);
                left.stackSize += rest == null ? 0 : rest.stackSize;
                if (left.stackSize == before) break;
                if (left.stackSize <= 0) left = null;
            }
        }
        if (left == null) return;
        spawn(world, x, y, z, front, left);
        play(world, x, y, z, "craft");
        world.playAuxSFX(2000, x, y, z, Facing.offsetsXForSide[front] + 1 + (Facing.offsetsZForSide[front] + 1) * 3);
    }

    /** {@code DropItemDispenseBehavior.spawnItem}. */
    private static void spawn(World world, int x, int y, int z, int front, ItemStack stack) {
        EntityItem item = new EntityItem(
            world,
            x + 0.5D + Facing.offsetsXForSide[front] * 0.7D,
            y + 0.5D + Facing.offsetsYForSide[front] * 0.7D - (front < 2 ? 0.125D : 0.15625D),
            z + 0.5D + Facing.offsetsZForSide[front] * 0.7D,
            stack);
        double speed = world.rand.nextDouble() * 0.1D + 0.2D;
        double spread = 0.0172275D * SPEED;
        item.motionX = triangle(world.rand, Facing.offsetsXForSide[front] * speed, spread);
        item.motionY = triangle(world.rand, 0.2D, spread);
        item.motionZ = triangle(world.rand, Facing.offsetsZForSide[front] * speed, spread);
        world.spawnEntityInWorld(item);
    }

    private static double triangle(Random random, double middle, double spread) {
        return middle + spread * (random.nextDouble() - random.nextDouble());
    }

    private static void play(World world, int x, int y, int z, String sound) {
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "retromcrenewed:block.crafter." + sound, 1, 1);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntityCrafter crafter = getTile(world, x, y, z);
        if (crafter != null) crafter.dropContents();
        super.breakBlock(world, x, y, z, block, meta);
        world.removeTileEntity(x, y, z);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntityCrafter crafter = getTile(world, x, y, z);
        return crafter == null ? 0 : crafter.getSignal();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        String[] sides = { "bottom", "top", "north", "south", "west", "east" };
        this.icons = new IIcon[sides.length];
        for (int i = 0; i < sides.length; i++)
            this.icons[i] = register.registerIcon("retromcrenewed:crafter_" + sides[i]);
        this.blockIcon = this.icons[2];
    }

    /** For particles, and for renderers that do not know models. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return this.icons[side];
    }
}
