package com.marrybye.retromcrenewed.api.emi.shim.registry.tag;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.github.bsideup.jabel.Desugar;

/** An item with what tells it apart from others. The wear of tools and armour does not. */
@Desugar
public record ItemKey(Item item, int meta) {

    public ItemKey {
        if (meta != 0 && item.isDamageable()) {
            meta = 0;
        }
    }

    public static ItemKey of(ItemStack stack) {
        return new ItemKey(stack.getItem(), stack.getItemDamage());
    }

    public ItemStack toStack() {
        return new ItemStack(item, 1, meta);
    }

}
