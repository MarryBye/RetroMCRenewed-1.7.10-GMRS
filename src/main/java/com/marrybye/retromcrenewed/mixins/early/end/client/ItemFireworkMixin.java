package com.marrybye.retromcrenewed.mixins.early.end.client;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFirework;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;

import com.marrybye.retromcrenewed.modules.end.Rockets;

@Mixin(ItemFirework.class)
public abstract class ItemFireworkMixin extends Item {

    /** One rocket for every duration, as in the creative inventory of 26.4. */
    @Override
    public void getSubItems(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (byte flight = 1; flight <= 3; flight++) {
            ItemStack stack = new ItemStack(item);
            Rockets.setFlight(stack, flight);
            list.add(stack);
        }
    }
}
