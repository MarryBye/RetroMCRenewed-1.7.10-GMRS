package com.marrybye.retromcrenewed.modules.accessories.item;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.accessories.Quiver;

/** Holds arrows. A click with it collects those of the inventory, a click while sneaking takes them out. */
public class ItemQuiver extends Item {

    public ItemQuiver() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabCombat);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return stack;
        boolean hasChanged = player.isSneaking() ? Quiver.empty(stack, player) : Quiver.fill(stack, player);
        if (hasChanged) {
            world.playSoundAtEntity(player, "random.pop", 0.2F, 1);
            player.inventoryContainer.detectAndSendChanges();
        }
        return stack;
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        for (ItemStack arrows : Quiver.getArrows(stack))
            tooltip.add("§7" + arrows.getDisplayName() + " x" + arrows.stackSize);
        tooltip.add("§8" + Quiver.count(stack) + "/" + Quiver.CAPACITY);
        tooltip.add("§8" + StatCollector.translateToLocal("item.retromcrenewed.quiver.info"));
    }
}
