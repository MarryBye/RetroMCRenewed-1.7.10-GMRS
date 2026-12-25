package com.marrybye.retromcrenewed.modules.storage;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The sherds of 26.4; the damage is the pattern. New ones go to the end. */
public class ItemPotterySherd extends Item {

    public static final String[] NAMES = { "angler", "archer", "arms_up", "blade", "brewer", "burn", "danger",
        "explorer", "flow", "friend", "guster", "heart", "heartbreak", "howl", "miner", "mourner", "plenty", "prize",
        "scrape", "sheaf", "shelter", "skull", "snort" };

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemPotterySherd() {
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setUnlocalizedName(RetroMCRenewed.MODID + ".pottery_sherd");
        this.setCreativeTab(CreativeTabs.tabMaterials);
    }

    static String getName(int damage) {
        return NAMES[damage >= 0 && damage < NAMES.length ? damage : 0] + "_pottery_sherd";
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item." + RetroMCRenewed.MODID + "." + getName(stack.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int i = 0; i < NAMES.length; i++) list.add(new ItemStack(item, 1, i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[NAMES.length];
        for (int i = 0; i < NAMES.length; i++)
            this.icons[i] = register.registerIcon(RetroMCRenewed.MODID + ":" + getName(i));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[damage >= 0 && damage < NAMES.length ? damage : 0];
    }
}
