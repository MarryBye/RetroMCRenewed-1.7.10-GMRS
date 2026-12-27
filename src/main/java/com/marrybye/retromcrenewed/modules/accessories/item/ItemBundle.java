package com.marrybye.retromcrenewed.modules.accessories.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.slots.SlotKinds;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.accessories.Supplies;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The bundles of 26.4 as a bag for supplies: a few kinds of things that stack, but many of each. It remembers the kinds
 * when it is empty, collects them on the belt and fills the hand again, see {@link Supplies}. The damage is 0 without a
 * colour, or that of the dye + 1.
 */
public class ItemBundle extends ItemPouch {

    /** So many stacks of each kind. */
    public static final int DEPTH = 4;
    private static final int KINDS = 3;
    private static final String KEPT = "Kept";

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemBundle() {
        super(KINDS);
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    public boolean accepts(ItemStack stack) {
        return super.accepts(stack) && stack.getMaxStackSize() > 1;
    }

    @Override
    public int getRoom(ItemStack holder, int slot, ItemStack stack) {
        ItemStack inside = getContents(holder).get(slot);
        if (inside != null) return stack.getMaxStackSize() * DEPTH - inside.stackSize;
        ItemStack kept = getKept(holder, slot);
        return kept == null || SlotKinds.isSame(kept, stack) ? stack.getMaxStackSize() * DEPTH : 0;
    }

    @Override
    public void setContents(ItemStack holder, List<ItemStack> contents) {
        List<ItemStack> before = getContents(holder);
        NBTTagList kept = new NBTTagList();
        for (int slot = 0; slot < contents.size(); slot++) {
            if (contents.get(slot) != null) continue;
            ItemStack kind = before.get(slot) == null ? getKept(holder, slot) : before.get(slot);
            // Old bundles may hold tools, which it does not accept any more.
            if (kind == null || !accepts(kind)) continue;
            kind = kind.copy();
            kind.stackSize = 1;
            NBTTagCompound tag = kind.writeToNBT(new NBTTagCompound());
            tag.setByte("Slot", (byte) slot);
            kept.appendTag(tag);
        }
        super.setContents(holder, contents);
        setKept(holder, kept);
    }

    private static NBTTagList getKept(ItemStack holder) {
        return holder.hasTagCompound() ? holder.getTagCompound()
            .getTagList(KEPT, 10) : new NBTTagList();
    }

    private static void setKept(ItemStack holder, NBTTagList kept) {
        NBTTagCompound tag = holder.hasTagCompound() ? holder.getTagCompound() : new NBTTagCompound();
        if (kept.tagCount() > 0) tag.setTag(KEPT, kept);
        else tag.removeTag(KEPT);
        holder.setTagCompound(tag.hasNoTags() ? null : tag);
    }

    @Override
    public ItemStack getKept(ItemStack holder, int slot) {
        NBTTagList kept = getKept(holder);
        for (int i = 0; i < kept.tagCount(); i++) {
            NBTTagCompound tag = kept.getCompoundTagAt(i);
            if (tag.getByte("Slot") == slot) return ItemStack.loadItemStackFromNBT(tag);
        }
        return null;
    }

    @Override
    public void forget(ItemStack holder, int slot) {
        NBTTagList kept = new NBTTagList();
        NBTTagList before = getKept(holder);
        for (int i = 0; i < before.tagCount(); i++) {
            NBTTagCompound tag = before.getCompoundTagAt(i);
            if (tag.getByte("Slot") != slot) kept.appendTag(tag);
        }
        setKept(holder, kept);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        super.addInformation(stack, player, tooltip, advanced);
        for (int slot = 0; slot < KINDS; slot++) {
            ItemStack kept = getKept(stack, slot);
            if (kept != null) tooltip.add("§8" + kept.getDisplayName() + " x0");
        }
        tooltip.add("§9" + StatCollector.translateToLocalFormatted("item.retromcrenewed.bundle.info", KINDS, DEPTH));
        tooltip.add("§9" + StatCollector.translateToLocal("item.retromcrenewed.bundle.info.belt"));
    }

    private static String getName(int damage) {
        return damage > 0 && damage <= DyeColors.COUNT ? DyeColors.getName(damage - 1) + "_bundle" : "bundle";
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item." + RetroMCRenewed.MODID + "." + getName(stack.getItemDamage());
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
