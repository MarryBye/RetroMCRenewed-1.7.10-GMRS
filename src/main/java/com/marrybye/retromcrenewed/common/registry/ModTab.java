package com.marrybye.retromcrenewed.common.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.RetroMCRenewed;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A creative tab that several modules fill. */
public final class ModTab extends CreativeTabs {

    private final List<Enchantment> books = new ArrayList<>();
    private Supplier<Item> icon = () -> Items.emerald;

    ModTab(String name) {
        super(RetroMCRenewed.MODID + "." + name);
    }

    public void setIcon(Supplier<Item> icon) {
        this.icon = icon;
    }

    /** Shows the book of an enchantment at its highest level. */
    public void addBook(Enchantment enchantment) {
        if (enchantment != null) this.books.add(enchantment);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public Item getTabIconItem() {
        return this.icon.get();
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    @SideOnly(Side.CLIENT)
    @Override
    public void displayAllReleventItems(List items) {
        super.displayAllReleventItems(items);
        for (Enchantment book : this.books) {
            ItemStack stack = Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(book, book.getMaxLevel()));
            items.add(stack);
        }
    }
}
