package com.marrybye.retromcrenewed.modules.animals.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.world.World;

/** Honey in a bottle: feeds, and ends a poisoning. */
public class ItemHoneyBottle extends ItemFood {

    public ItemHoneyBottle() {
        super(6, 0.1F, false);
        this.setAlwaysEdible();
        this.setMaxStackSize(16);
        this.setContainerItem(Items.glass_bottle);
        this.setTextureName("retromcrenewed:honey_bottle");
        this.setUnlocalizedName("retromcrenewed.honey_bottle");
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.drink;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 40;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onEaten(stack, world, player);
        if (!world.isRemote) player.removePotionEffect(Potion.poison.id);
        ItemStack empty = new ItemStack(Items.glass_bottle);
        if (stack.stackSize <= 0) return empty;
        if (!world.isRemote && !player.capabilities.isCreativeMode && !player.inventory.addItemStackToInventory(empty))
            player.dropPlayerItemWithRandomChoice(empty, false);
        return stack;
    }
}
