package com.marrybye.retromcrenewed.modules.animals.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Bags for horses and camels, which 26.4 does not have. They hold a third of what a chest does. The damage value is the
 * colour of the cloth.
 */
public class ItemSaddlebags extends Item {

    private static final int SLOTS = 9;

    @SideOnly(Side.CLIENT)
    private IIcon cloth;

    public ItemSaddlebags() {
        this.setHasSubtypes(true);
        this.setMaxStackSize(1);
        this.setUnlocalizedName(RetroMCRenewed.MODID + ".saddlebags");
        this.setTextureName(RetroMCRenewed.MODID + ":saddlebags");
        this.setCreativeTab(CreativeTabs.tabTransport);
    }

    /** How much more an animal can carry with this item, 0 if it is something else. */
    public static int getSlots(ItemStack stack) {
        return stack.getItem() == AnimalItems.saddlebags ? SLOTS : 0;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item." + RetroMCRenewed.MODID + "." + DyeColors.getName(stack.getItemDamage()) + "_saddlebags";
    }

    @SideOnly(Side.CLIENT)
    @Override
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int color = 0; color < DyeColors.COUNT; color++) list.add(new ItemStack(item, 1, color));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        this.cloth = register.registerIcon(this.getIconString() + "_cloth");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        return pass == 0 ? this.itemIcon : this.cloth;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return pass == 0 ? 0xFFFFFF : DyeColors.getTint(stack.getItemDamage());
    }
}
