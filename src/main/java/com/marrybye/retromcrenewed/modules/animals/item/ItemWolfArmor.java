package com.marrybye.retromcrenewed.modules.animals.item;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.Cauldrons;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Wolf armor of 26.4. What a wolf does with it is in {@code WolfArmor}. Its colour is saved like that of leather. */
public class ItemWolfArmor extends Item {

    private static final int DURABILITY = 64;
    private static final String DISPLAY = "display";
    private static final String COLOR = "color";

    @SideOnly(Side.CLIENT)
    private IIcon overlay;

    public ItemWolfArmor() {
        this.setMaxStackSize(1);
        this.setMaxDamage(DURABILITY);
        this.setUnlocalizedName(RetroMCRenewed.MODID + ".wolf_armor");
        this.setTextureName(RetroMCRenewed.MODID + ":wolf_armor");
        this.setCreativeTab(CreativeTabs.tabCombat);
    }

    /** The colour of the dye, or -1. */
    public static int getColor(ItemStack stack) {
        if (!stack.hasTagCompound()) return -1;
        NBTTagCompound display = stack.getTagCompound()
            .getCompoundTag(DISPLAY);
        return display.hasKey(COLOR, Constants.NBT.TAG_INT) ? display.getInteger(COLOR) : -1;
    }

    /** @param color -1 for none */
    public static void setColor(ItemStack stack, int color) {
        NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
        NBTTagCompound display = tag.getCompoundTag(DISPLAY);
        if (color < 0) display.removeTag(COLOR);
        else display.setInteger(COLOR, color);
        if (display.hasNoTags()) tag.removeTag(DISPLAY);
        else tag.setTag(DISPLAY, display);
        stack.setTagCompound(tag.hasNoTags() ? null : tag);
    }

    @Override
    public boolean getIsRepairable(ItemStack stack, ItemStack material) {
        return material.getItem() == AnimalItems.armadilloScute;
    }

    /** Water of a cauldron washes the colour out. */
    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        int water = Cauldrons.getWater(world, x, y, z);
        // The client has to send the click.
        if (world.isRemote || water == 0 || getColor(stack) < 0) return false;
        setColor(stack, -1);
        Cauldrons.set(world, x, y, z, Cauldrons.WATER, water - 1);
        return true;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        this.overlay = register.registerIcon(this.getIconString() + "_overlay");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(ItemStack stack, int pass) {
        return pass == 0 || getColor(stack) < 0 ? this.itemIcon : this.overlay;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        int color = getColor(stack);
        return pass == 0 || color < 0 ? 0xFFFFFF : color;
    }
}
