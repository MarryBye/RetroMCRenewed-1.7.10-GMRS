package com.marrybye.retromcrenewed.modules.storage;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.ObjIntConsumer;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.util.Facing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.block.BlockPlacedModel;
import com.marrybye.retromcrenewed.common.block.BrokenTiles;
import com.marrybye.retromcrenewed.common.block.HorizontalFacing;
import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.waterlogging.IWaterloggable;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * ShelfBlock of 26.4. With redstone up to three shelves are connected, and a click swaps their items with the hotbar.
 * The metadata is the front; all else is in the tile entity.
 */
public class BlockShelf extends BlockPlacedModel implements IVariantNames, IWaterloggable {

    public static final String[] WOODS = { "oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove",
        "cherry", "bamboo", "crimson", "warped", "poplar", "pale_oak" };
    private static final int CRIMSON = 9;
    private static final int WARPED = 10;
    private static final int MAX_CHAIN = 3;
    private static final int HOTBAR = 9;
    private static final float DEPTH = 5 / 16F;
    /** Models of the middle, by the bits of the chain. */
    private static final String[] MIDDLES = { "_unconnected", "_left", "_right", "_center" };

    public BlockShelf() {
        super(Material.wood, "stripped_oak_log", null);
        this.setHardness(2);
        // 3 in 26.4: vanilla multiplies this by three and divides it by five.
        this.setResistance(5);
        this.setHarvestLevel("axe", 0);
        this.setStepSound(new ModernSound("shelf"));
        ModernBlocks.setup(this, "shelf", CreativeTabs.tabDecorations);
    }

    private static TileEntityShelf getTile(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityShelf shelf ? shelf : null;
    }

    private static boolean isFireproof(IBlockAccess world, int x, int y, int z) {
        int wood = getWood(world, x, y, z);
        return wood == CRIMSON || wood == WARPED;
    }

    private static int getWood(IBlockAccess world, int x, int y, int z) {
        TileEntityShelf shelf = getTile(world, x, y, z);
        return shelf == null ? 0 : shelf.getWood();
    }

    @Override
    public String getVariantName(int damage) {
        return WOODS[damage >= 0 && damage < WOODS.length ? damage : 0] + "_shelf";
    }

    @Override
    public String getModel(IBlockAccess world, int x, int y, int z, int meta) {
        return world == null ? this.getVariantName(meta) + "_inventory" : this.getVariantName(getWood(world, x, y, z));
    }

    @Override
    public int getModelRotation(int meta) {
        return HorizontalFacing.getRotation(meta);
    }

    @Override
    public void forEachModel(IBlockAccess world, int x, int y, int z, int meta, ObjIntConsumer<String> models) {
        int rotation = this.getModelRotation(meta);
        String body = this.getModel(world, x, y, z, meta);
        models.accept(body, rotation);
        TileEntityShelf shelf = getTile(world, x, y, z);
        models.accept(body + (shelf != null && shelf.isPowered() ? MIDDLES[shelf.getChain()] : "_unpowered"), rotation);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        switch (HorizontalFacing.getSide(world.getBlockMetadata(x, y, z))) {
            case 2 -> this.setBlockBounds(0, 0, 1 - DEPTH, 1, 1, 1);
            case 3 -> this.setBlockBounds(0, 0, 0, 1, 1, DEPTH);
            case 4 -> this.setBlockBounds(1 - DEPTH, 0, 0, 1, 1, 1);
            default -> this.setBlockBounds(0, 0, 0, DEPTH, 1, 1);
        }
    }

    @Override
    public void setBlockBoundsForItemRender() {
        this.setBlockBounds(0, 0, 0, 1, 1, 1);
    }

    /** Without the hollow of two pixels between its boards. */
    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return AxisAlignedBB
            .getBoundingBox(x + this.minX, y + this.minY, z + this.minZ, x + this.maxX, y + this.maxY, z + this.maxZ);
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return side.ordinal() == Facing.oppositeSide[HorizontalFacing.getSide(world.getBlockMetadata(x, y, z))];
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileEntityShelf();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        world.setBlockMetadataWithNotify(x, y, z, HorizontalFacing.getOpposite(HorizontalFacing.getLooking(placer)), 2);
        TileEntityShelf shelf = getTile(world, x, y, z);
        if (world.isRemote || shelf == null) return;
        shelf.setWood(stack.getItemDamage());
        if (world.isBlockIndirectlyGettingPowered(x, y, z)) powerUp(world, x, y, z, shelf);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        TileEntityShelf shelf = getTile(world, x, y, z);
        if (world.isRemote || shelf == null) return;
        boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
        if (powered == shelf.isPowered()) return;
        if (powered) powerUp(world, x, y, z, shelf);
        else {
            shelf.setPowered(false);
            disconnect(world, x, y, z);
        }
        play(world, x, y, z, powered ? "activate" : "deactivate");
    }

    // The side chain, SideChainPartBlock.

    /** The powered shelf with the same front some steps to the left or right of this one, or null. */
    private static TileEntityShelf getNext(World world, int x, int y, int z, boolean left, int steps) {
        int meta = world.getBlockMetadata(x, y, z) & 3;
        int direction = Direction.facingToDirection[HorizontalFacing.getSide(meta)];
        int side = left ? Direction.rotateRight[direction] : Direction.rotateLeft[direction];
        int nextX = x + Direction.offsetX[side] * steps;
        int nextZ = z + Direction.offsetZ[side] * steps;
        TileEntityShelf shelf = getTile(world, nextX, y, nextZ);
        return shelf != null && shelf.isPowered() && (world.getBlockMetadata(nextX, y, nextZ) & 3) == meta ? shelf
            : null;
    }

    /** All shelves of the chain from left to right. */
    private static List<TileEntityShelf> getChain(World world, TileEntityShelf shelf) {
        Deque<TileEntityShelf> chain = new ArrayDeque<>();
        chain.add(shelf);
        for (int side = 0; side < 2; side++) {
            boolean left = side == 0;
            for (int steps = 1; steps < MAX_CHAIN; steps++) {
                TileEntityShelf next = getNext(world, shelf.xCoord, shelf.yCoord, shelf.zCoord, left, steps);
                if (next == null) break;
                if ((next.getChain() & (left ? TileEntityShelf.TO_RIGHT : TileEntityShelf.TO_LEFT)) != 0) {
                    if (left) chain.addFirst(next);
                    else chain.addLast(next);
                }
                if (next.getChain() != (TileEntityShelf.TO_RIGHT | TileEntityShelf.TO_LEFT)) break;
            }
        }
        return new ArrayList<>(chain);
    }

    private static void powerUp(World world, int x, int y, int z, TileEntityShelf shelf) {
        shelf.setPowered(true);
        TileEntityShelf left = getNext(world, x, y, z, true, 1);
        TileEntityShelf right = getNext(world, x, y, z, false, 1);
        int toLeft = left == null ? 0 : getChain(world, left).size();
        int toRight = right == null ? 0 : getChain(world, right).size();
        int length = 1;
        int chain = 0;
        if (toLeft > 0 && length + toLeft <= MAX_CHAIN) {
            chain |= TileEntityShelf.TO_LEFT;
            left.setChain(left.getChain() | TileEntityShelf.TO_RIGHT);
            length += toLeft;
        }
        if (toRight > 0 && length + toRight <= MAX_CHAIN) {
            chain |= TileEntityShelf.TO_RIGHT;
            right.setChain(right.getChain() | TileEntityShelf.TO_LEFT);
        }
        shelf.setChain(chain);
    }

    private static void disconnect(World world, int x, int y, int z) {
        TileEntityShelf left = getNext(world, x, y, z, true, 1);
        TileEntityShelf right = getNext(world, x, y, z, false, 1);
        if (left != null) left.setChain(left.getChain() & ~TileEntityShelf.TO_RIGHT);
        if (right != null) right.setChain(right.getChain() & ~TileEntityShelf.TO_LEFT);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        int slot = HorizontalFacing
            .getHitSlot(world.getBlockMetadata(x, y, z), side, hitX, hitY, hitZ, TileEntityShelf.SIZE, 1);
        TileEntityShelf shelf = getTile(world, x, y, z);
        if (slot < 0 || shelf == null) return false;
        if (world.isRemote) return true;
        if (shelf.isPowered()) {
            if (swapHotbar(world, shelf, player.inventory)) play(world, x, y, z, "multi_swap");
        } else swapOne(world, shelf, slot, player);
        player.inventoryContainer.detectAndSendChanges();
        return true;
    }

    private static void swapOne(World world, TileEntityShelf shelf, int slot, EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        ItemStack removed = shelf.getStackInSlot(slot);
        if (held == null && removed == null) return;
        ItemStack added = held == null ? null : held.copy();
        shelf.setInventorySlotContents(slot, added);
        // In creative mode the stack in the hand is only copied into an empty place.
        if (removed != null || !player.capabilities.isCreativeMode)
            player.inventory.setInventorySlotContents(player.inventory.currentItem, removed);
        play(
            world,
            shelf.xCoord,
            shelf.yCoord,
            shelf.zCoord,
            removed == null ? "place_item" : held == null ? "take_item" : "single_swap");
    }

    private static boolean swapHotbar(World world, TileEntityShelf shelf, InventoryPlayer inventory) {
        boolean swapped = false;
        List<TileEntityShelf> chain = getChain(world, shelf);
        for (int i = 0; i < chain.size(); i++) {
            for (int slot = 0; slot < TileEntityShelf.SIZE; slot++) {
                int place = HOTBAR - (chain.size() - i) * TileEntityShelf.SIZE + slot;
                ItemStack added = inventory.getStackInSlot(place);
                ItemStack removed = chain.get(i)
                    .getStackInSlot(slot);
                if (added == null && removed == null) continue;
                chain.get(i)
                    .setInventorySlotContents(slot, added);
                inventory.setInventorySlotContents(place, removed);
                swapped = true;
            }
        }
        return swapped;
    }

    private static void play(World world, int x, int y, int z, String sound) {
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "retromcrenewed:block.shelf." + sound, 1, 1);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        BrokenTiles.remember(world, x, y, z);
        TileEntityShelf shelf = getTile(world, x, y, z);
        if (shelf != null) shelf.dropContents();
        if (shelf != null && shelf.isPowered()) disconnectBroken(world, x, y, z, meta);
        super.breakBlock(world, x, y, z, block, meta);
        world.removeTileEntity(x, y, z);
    }

    /** The block is already gone, only its old metadata tells where its neighbours are. */
    private static void disconnectBroken(World world, int x, int y, int z, int meta) {
        int direction = Direction.facingToDirection[HorizontalFacing.getSide(meta)];
        for (int turn = 0; turn < 2; turn++) {
            int side = turn == 0 ? Direction.rotateRight[direction] : Direction.rotateLeft[direction];
            int nextX = x + Direction.offsetX[side];
            int nextZ = z + Direction.offsetZ[side];
            TileEntityShelf next = getTile(world, nextX, y, nextZ);
            if (next != null && (world.getBlockMetadata(nextX, y, nextZ) & 3) == (meta & 3))
                next.setChain(next.getChain() & (turn == 0 ? TileEntityShelf.TO_LEFT : TileEntityShelf.TO_RIGHT));
        }
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<>();
        drops.add(
            new ItemStack(
                this,
                1,
                BrokenTiles.find(world, x, y, z) instanceof TileEntityShelf shelf ? shelf.getWood() : 0));
        return drops;
    }

    @Override
    public int getDamageValue(World world, int x, int y, int z) {
        return getWood(world, x, y, z);
    }

    @Override
    public int getFlammability(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        return isFireproof(world, x, y, z) ? 0 : super.getFlammability(world, x, y, z, face);
    }

    @Override
    public int getFireSpreadSpeed(IBlockAccess world, int x, int y, int z, ForgeDirection face) {
        return isFireproof(world, x, y, z) ? 0 : super.getFireSpreadSpeed(world, x, y, z, face);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    /** Only behind it: one bit for each stack. */
    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntityShelf shelf = getTile(world, x, y, z);
        if (shelf == null || Direction.directionToFacing[side]
            != Facing.oppositeSide[HorizontalFacing.getSide(world.getBlockMetadata(x, y, z))]) return 0;
        int signal = 0;
        for (int slot = 0; slot < TileEntityShelf.SIZE; slot++)
            if (shelf.getStackInSlot(slot) != null) signal |= 1 << slot;
        return signal;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int wood = 0; wood < WOODS.length; wood++) list.add(new ItemStack(item, 1, wood));
    }
}
