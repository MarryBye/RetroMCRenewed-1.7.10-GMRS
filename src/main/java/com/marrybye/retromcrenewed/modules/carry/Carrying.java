package com.marrybye.retromcrenewed.modules.carry;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.marrybye.retromcrenewed.common.entity.GameModes;

import cpw.mods.fml.common.eventhandler.Event;

/** Picks blocks up and puts them down, on the server. */
public final class Carrying {

    /** What the player is told; the names are in the language files. */
    public enum Result {
        DONE,
        /** Nothing that the player has to know. */
        IGNORED,
        IN_USE,
        PROTECTED,
        NO_ROOM
    }

    private static final int WORLD_HEIGHT = 256;

    private Carrying() {}

    private static boolean canReach(EntityPlayerMP player, int x, int y, int z) {
        double reach = player.theItemInWorldManager.getBlockReachDistance() + 1;
        return player.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D) < reach * reach;
    }

    private static boolean canAct(EntityPlayerMP player) {
        return player.isEntityAlive() && !player.isPlayerSleeping() && !GameModes.isSpectator(player);
    }

    /** The same questions that breaking a block asks, so everything that protects blocks works for this as well. */
    public static Result pickUp(EntityPlayerMP player, int x, int y, int z, int side) {
        World world = player.worldObj;
        Carrier carrier = Carrier.get(player);
        if (carrier == null || carrier.getBlock() != null
            || !canAct(player)
            || player.inventory.getCurrentItem() != null
            || player.openContainer != player.inventoryContainer
            || !canReach(player, x, y, z)
            || !world.blockExists(x, y, z)) return Result.IGNORED;
        Block block = world.getBlock(x, y, z);
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof IInventory inventory) || !CarryRules.own()
            .allows(block, Block.blockRegistry.getNameForObject(block))) return Result.IGNORED;
        if (isProtected(player, x, y, z) || isInteractionForbidden(player, x, y, z, side)) return Result.PROTECTED;
        if (isOpen(world, inventory)) return Result.IN_USE;
        if (ForgeHooks.onBlockBreakEvent(world, player.theItemInWorldManager.getGameType(), player, x, y, z)
            .isCanceled()) return Result.PROTECTED;
        // Somebody may have changed it because of the events.
        if (world.getBlock(x, y, z) != block || world.getTileEntity(x, y, z) != tile) return Result.IGNORED;

        int meta = world.getBlockMetadata(x, y, z);
        ItemStack item = getItem(world, block, meta, x, y, z);
        if (item == null) return Result.IGNORED;
        NBTTagCompound tag = new NBTTagCompound();
        tile.writeToNBT(tag);
        // Nothing falls out of a block whose tile entity is gone.
        world.removeTileEntity(x, y, z);
        if (!world.setBlock(x, y, z, Blocks.air, 0, 3)) {
            world.setTileEntity(x, y, z, TileEntity.createAndLoadEntity(tag));
            return Result.IGNORED;
        }
        carrier.setBlock(new CarriedBlock(block, meta, item, tag));
        player.clearItemInUse();
        player.addExhaustion(0.025F);
        playSound(world, block, x, y, z, block.stepSound.getStepResourcePath());
        return Result.DONE;
    }

    /** Block.getPickBlock fails on dedicated servers. */
    private static ItemStack getItem(World world, Block block, int meta, int x, int y, int z) {
        Item item = Item.getItemFromBlock(block);
        // A brewing stand has an item of its own, and a burning furnace becomes one that is out.
        if (item == null || block == Blocks.lit_furnace) {
            item = block.getItemDropped(meta, world.rand, 0);
            return item == null ? null : new ItemStack(item, 1, block.damageDropped(meta));
        }
        return new ItemStack(item, 1, block.getDamageValue(world, x, y, z));
    }

    private static boolean isProtected(EntityPlayerMP player, int x, int y, int z) {
        return !player.worldObj.canMineBlock(player, x, y, z) || MinecraftServer.getServer()
            .isBlockProtected(player.worldObj, x, y, z, player);
    }

    private static boolean isInteractionForbidden(EntityPlayerMP player, int x, int y, int z, int side) {
        PlayerInteractEvent event = ForgeEventFactory
            .onPlayerInteract(player, PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK, x, y, z, side, player.worldObj);
        return event.isCanceled() || event.useBlock == Event.Result.DENY;
    }

    /** Whether somebody looks into it, or into a double chest of which it is a half. */
    static boolean isOpen(World world, IInventory inventory) {
        for (Object other : world.playerEntities) {
            if (isShown(((EntityPlayer) other).openContainer.inventorySlots, inventory)) return true;
        }
        return false;
    }

    static boolean isShown(Iterable<?> slots, IInventory inventory) {
        for (Object slot : slots) {
            IInventory shown = ((Slot) slot).inventory;
            if (shown == inventory || shown instanceof InventoryLargeChest large && large.isPartOfLargeChest(inventory))
                return true;
        }
        return false;
    }

    /** As ItemBlock.onItemUse and ForgeHooks.onPlaceItemIntoWorld do it. The side is that of the block at the place. */
    public static Result putDown(EntityPlayerMP player, int x, int y, int z, int side) {
        World world = player.worldObj;
        Carrier carrier = Carrier.get(player);
        CarriedBlock carried = carrier == null ? null : carrier.getBlock();
        if (carried == null || !canAct(player)
            || side < 0
            || side > 5
            || !canReach(player, x, y, z)
            || !world.blockExists(x, y, z)) return Result.IGNORED;
        if (!world.getBlock(x, y, z)
            .isReplaceable(world, x, y, z)) {
            ForgeDirection direction = ForgeDirection.getOrientation(side);
            x += direction.offsetX;
            y += direction.offsetY;
            z += direction.offsetZ;
        }
        if (y < 0 || y >= WORLD_HEIGHT || !world.blockExists(x, y, z)) return Result.NO_ROOM;
        if (isProtected(player, x, y, z) || !player.canPlayerEdit(x, y, z, side, carried.item)) return Result.PROTECTED;
        // Without the player as the one who places it: they are no exception.
        if (!world.canPlaceEntityOnSide(carried.block, x, y, z, false, side, null, carried.item)) return Result.NO_ROOM;

        BlockSnapshot before = BlockSnapshot.getBlockSnapshot(world, x, y, z);
        if (!world.setBlock(x, y, z, carried.block, getMeta(world, x, y, z, side, carried), 3)
            || world.getBlock(x, y, z) != carried.block) {
            before.restore(true, false);
            return Result.NO_ROOM;
        }
        // It is empty until nobody can take it back.
        if (isPlacingForbidden(player, carried, before, side)) {
            before.restore(true, false);
            return Result.PROTECTED;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile == null) {
            before.restore(true, false);
            return Result.NO_ROOM;
        }
        carrier.setBlock(null);
        tile.readFromNBT(carried.getTile(x, y, z));
        // Turns it to the player and joins the halves of chests.
        carried.block.onBlockPlacedBy(world, x, y, z, player, carried.item.copy());
        carried.block.onPostBlockPlaced(world, x, y, z, world.getBlockMetadata(x, y, z));
        tile = world.getTileEntity(x, y, z);
        if (tile != null) tile.markDirty();
        world.markBlockForUpdate(x, y, z);
        world.func_147453_f(x, y, z, carried.block);
        playSound(world, carried.block, x, y, z, carried.block.stepSound.func_150496_b());
        return Result.DONE;
    }

    /** As ItemBlock does it: a hopper points to the block that was clicked. */
    private static int getMeta(World world, int x, int y, int z, int side, CarriedBlock carried) {
        return carried.block.onBlockPlaced(world, x, y, z, side, 0.5F, 0.5F, 0.5F, carried.meta);
    }

    /** Mods look at the held item to know what was placed. */
    private static boolean isPlacingForbidden(EntityPlayerMP player, CarriedBlock carried, BlockSnapshot before,
        int side) {
        ItemStack[] slots = player.inventory.mainInventory;
        int slot = player.inventory.currentItem;
        ItemStack held = slots[slot];
        slots[slot] = carried.item.copy();
        try {
            return ForgeEventFactory.onPlayerBlockPlace(player, before, ForgeDirection.getOrientation(side))
                .isCanceled();
        } finally {
            slots[slot] = held;
        }
    }

    private static void playSound(World world, Block block, int x, int y, int z, String sound) {
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            sound,
            (block.stepSound.getVolume() + 1.0F) / 2.0F,
            block.stepSound.getPitch() * 0.8F);
    }
}
