package com.marrybye.retromcrenewed.modules.accessories.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.util.DyeColors;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The bundles of 26.4, but with three slots for whole stacks. The damage is 0 without a colour, or that of the dye + 1.
 */
public class ItemBundle extends ItemPouch {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemBundle() {
        super(3);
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
