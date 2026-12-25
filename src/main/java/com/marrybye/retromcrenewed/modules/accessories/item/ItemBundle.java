package com.marrybye.retromcrenewed.modules.accessories.item;

import java.util.Arrays;
import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.slots.IItemWithSlots;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The bundles of 26.4, but with two slots for whole stacks. The damage is 0 without a colour, or that of the dye + 1.
 */
public class ItemBundle extends Item implements IItemWithSlots {

    private static final int SLOTS = 2;
    private static final String ITEMS = "Items";

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemBundle() {
        this.setMaxStackSize(1);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    private static String getName(int damage) {
        return damage > 0 && damage <= DyeColors.COUNT ? DyeColors.getName(damage - 1) + "_bundle" : "bundle";
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item." + RetroMCRenewed.MODID + "." + getName(stack.getItemDamage());
    }

    @Override
    public List<ItemStack> getContents(ItemStack holder) {
        ItemStack[] contents = new ItemStack[SLOTS];
        if (holder.hasTagCompound()) {
            NBTTagList list = holder.getTagCompound()
                .getTagList(ITEMS, 10);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound tag = list.getCompoundTagAt(i);
                int slot = tag.getByte("Slot");
                if (slot >= 0 && slot < SLOTS) contents[slot] = ItemStack.loadItemStackFromNBT(tag);
            }
        }
        return Arrays.asList(contents);
    }

    @Override
    public void setContents(ItemStack holder, List<ItemStack> contents) {
        NBTTagList list = new NBTTagList();
        for (int slot = 0; slot < contents.size(); slot++) {
            ItemStack stack = contents.get(slot);
            if (stack == null) continue;
            NBTTagCompound tag = stack.writeToNBT(new NBTTagCompound());
            tag.setByte("Slot", (byte) slot);
            list.appendTag(tag);
        }
        NBTTagCompound tag = holder.hasTagCompound() ? holder.getTagCompound() : new NBTTagCompound();
        if (list.tagCount() > 0) tag.setTag(ITEMS, list);
        else tag.removeTag(ITEMS);
        holder.setTagCompound(tag.hasNoTags() ? null : tag);
    }

    /** No containers in containers. */
    @Override
    public boolean accepts(ItemStack stack) {
        return !(stack.getItem() instanceof IItemWithSlots) && stack.getItem() != ModernBlocks.getItem("shulker_box");
    }

    @Override
    public int getRoom(ItemStack holder, int slot, ItemStack stack) {
        ItemStack inside = getContents(holder).get(slot);
        return stack.getMaxStackSize() - (inside == null ? 0 : inside.stackSize);
    }

    @Override
    public ItemStack getExample() {
        return null;
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        for (ItemStack inside : getContents(stack))
            if (inside != null) tooltip.add("§7" + inside.getDisplayName() + " x" + inside.stackSize);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int damage = 0; damage <= DyeColors.COUNT; damage++) list.add(new ItemStack(item, 1, damage));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[DyeColors.COUNT + 1];
        for (int damage = 0; damage < this.icons.length; damage++)
            this.icons[damage] = register.registerIcon(RetroMCRenewed.MODID + ":" + getName(damage));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[damage >= 0 && damage < this.icons.length ? damage : 0];
    }
}
