package com.marrybye.retromcrenewed.modules.end.item;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.Cauldrons;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.item.IStorageItem;
import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;

/** A shulker box in the inventory with what is in it. */
public class ItemShulkerBox extends ItemBlock implements IStorageItem {

    /** Where 1.11 kept it. */
    private static final String TAG = "BlockEntityTag";
    private static final String ITEMS = "Items";
    private static final int SHOWN = 5;

    public ItemShulkerBox(Block block) {
        super(block);
        this.setMaxStackSize(1);
        this.setHasSubtypes(true);
        BlockDispenser.dispenseBehaviorRegistry.putObject(this, new Dispense());
    }

    /** The metadata is the side of the lid, which {@code onBlockPlaced} finds. */
    @Override
    public int getMetadata(int damage) {
        return 0;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "tile.retromcrenewed." + BlockShulkerBox.getName(stack.getItemDamage());
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        String name = super.getItemStackDisplayName(stack);
        ChestTier tier = BlockShulkerBox.getTier(stack);
        return tier == null ? name
            : StatCollector
                .translateToLocalFormatted("tile.retromcrenewed." + tier.getName() + "_shulker_box.name", name);
    }

    public static NBTTagList getContents(ItemStack stack) {
        return stack.hasTagCompound() ? stack.getTagCompound()
            .getCompoundTag(TAG)
            .getTagList(ITEMS, 10) : new NBTTagList();
    }

    public static void setContents(ItemStack stack, NBTTagList items) {
        NBTTagCompound content = new NBTTagCompound();
        content.setTag(ITEMS, items);
        stack.setTagInfo(TAG, content);
    }

    public static void readItems(NBTTagList list, ItemStack[] items) {
        for (int i = 0; i < items.length; i++) items[i] = null;
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            int slot = tag.getByte("Slot") & 255;
            if (slot < items.length) items[slot] = ItemStack.loadItemStackFromNBT(tag);
        }
    }

    public static NBTTagList writeItems(ItemStack[] items) {
        NBTTagList list = new NBTTagList();
        for (int slot = 0; slot < items.length; slot++) {
            if (items[slot] == null) continue;
            NBTTagCompound tag = new NBTTagCompound();
            tag.setByte("Slot", (byte) slot);
            list.appendTag(items[slot].writeToNBT(tag));
        }
        return list;
    }

    /** When the box burns on the ground, its content falls out. */
    public static void dropContents(EntityItem entity) {
        ItemStack stack = entity.getEntityItem();
        ItemStack[] items = new ItemStack[ChestTier.getSlots(BlockShulkerBox.getTier(stack))];
        readItems(getContents(stack), items);
        for (ItemStack item : items) if (item != null) entity.worldObj
            .spawnEntityInWorld(new EntityItem(entity.worldObj, entity.posX, entity.posY, entity.posZ, item));
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        super.addInformation(stack, player, lines, advanced);
        NBTTagList items = getContents(stack);
        int shown = 0;
        int more = 0;
        for (int i = 0; i < items.tagCount(); i++) {
            ItemStack item = ItemStack.loadItemStackFromNBT(items.getCompoundTagAt(i));
            if (item == null) continue;
            if (shown == SHOWN) {
                more++;
                continue;
            }
            shown++;
            lines.add(
                StatCollector.translateToLocalFormatted(
                    "container.retromcrenewed.shulkerBox.itemCount",
                    item.getDisplayName(),
                    item.stackSize));
        }
        if (more > 0) lines.add(
            EnumChatFormatting.ITALIC
                + StatCollector.translateToLocalFormatted("container.retromcrenewed.shulkerBox.more", more));
    }

    /** Water takes the colour off. */
    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        int water = Cauldrons.getWater(world, x, y, z);
        if (world.isRemote || water == 0 || BlockShulkerBox.getColor(stack) == BlockShulkerBox.NO_COLOR) return false;
        ItemStack washed = recolor(stack, BlockShulkerBox.NO_COLOR);
        player.inventory.setInventorySlotContents(player.inventory.currentItem, washed);
        Blocks.cauldron.func_150024_a(world, x, y, z, water - 1);
        player.inventoryContainer.detectAndSendChanges();
        return true;
    }

    public static ItemStack recolor(ItemStack stack, int color) {
        return change(stack, color, BlockShulkerBox.getTier(stack));
    }

    /** Keeps the content and the name. */
    public static ItemStack change(ItemStack stack, int color, ChestTier tier) {
        ItemStack result = new ItemStack(stack.getItem(), 1, BlockShulkerBox.getDamage(color, tier));
        if (stack.hasTagCompound()) result.setTagCompound(
            (NBTTagCompound) stack.getTagCompound()
                .copy());
        return result;
    }

    /** ShulkerBoxDispenseBehavior of 26.4: places the box. */
    private static final class Dispense extends BehaviorDefaultDispenseItem {

        @Override
        protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
            World world = source.getWorld();
            EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
            int x = source.getXInt() + facing.getFrontOffsetX();
            int y = source.getYInt() + facing.getFrontOffsetY();
            int z = source.getZInt() + facing.getFrontOffsetZ();
            Block block = Block.getBlockFromItem(stack.getItem());
            int side = world.isAirBlock(x, y - 1, z) ? facing.ordinal() : 1;
            if (!world.canPlaceEntityOnSide(block, x, y, z, false, side, (Entity) null, stack)) return stack;
            world.setBlock(x, y, z, block, side, 3);
            block.onBlockPlacedBy(world, x, y, z, null, stack);
            stack.stackSize--;
            return stack;
        }
    }
}
