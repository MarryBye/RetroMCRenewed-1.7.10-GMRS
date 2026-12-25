package com.marrybye.retromcrenewed.modules.end.item;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.IWearable;
import com.marrybye.retromcrenewed.modules.movement.IGliderItem;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Worn on the chest. It stops working before it breaks, so it is never lost. */
public class ItemElytra extends Item implements IGliderItem, IWearable {

    /** Number of the chest for {@code isValidArmor} and its index in the inventory. */
    private static final int CHEST_TYPE = 1;
    private static final int CHEST_SLOT = 2;

    @SideOnly(Side.CLIENT)
    private IIcon brokenIcon;

    public ItemElytra() {
        this.setUnlocalizedName("retromcrenewed.elytra");
        this.setTextureName("retromcrenewed:elytra");
        this.setMaxStackSize(1);
        this.setMaxDamage(432);
        this.setCreativeTab(CreativeTabs.tabTransport);
    }

    @Override
    public boolean canGlide(ItemStack stack) {
        return stack.getItemDamage() < stack.getMaxDamage() - 1;
    }

    @Override
    public String getEquipSound() {
        return "retromcrenewed:item.armor.equip_elytra";
    }

    @Override
    public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) {
        return armorType == CHEST_TYPE;
    }

    /** Changes places with what is worn. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        ItemStack worn = player.inventory.armorInventory[CHEST_SLOT];
        player.inventory.armorInventory[CHEST_SLOT] = stack.copy();
        if (worn != null) return worn;
        stack.stackSize = 0;
        return stack;
    }

    /** 26.4 takes the membranes of phantoms, which this mod does not have. */
    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack material) {
        return material.getItem() == Items.leather;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.epic;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        this.brokenIcon = register.registerIcon("retromcrenewed:elytra_broken");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return damage < this.getMaxDamage() - 1 ? this.itemIcon : this.brokenIcon;
    }
}
