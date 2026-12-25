package com.marrybye.retromcrenewed.modules.nether.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemCarrotOnAStick;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.nether.entity.EntityStrider;

/** FoodOnAStickItem of 26.4 for striders. */
public class ItemFungusOnAStick extends ItemCarrotOnAStick {

    public ItemFungusOnAStick() {
        this.setMaxDamage(100);
        this.setUnlocalizedName("retromcrenewed.warped_fungus_on_a_stick");
        this.setTextureName("retromcrenewed:warped_fungus_on_a_stick");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote || !(player.ridingEntity instanceof EntityStrider strider) || !strider.boost()) return stack;
        stack.damageItem(1, player);
        return stack.stackSize == 0 ? new ItemStack(Items.fishing_rod) : stack;
    }
}
