package com.marrybye.retromcrenewed.modules.accessories.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.modules.workstations.item.ItemSmithingTemplate;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Templates that make a satchel larger, one for every {@link ChestTier}. */
public class ItemSatchelTemplate extends ItemSmithingTemplate {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemSatchelTemplate() {
        super("satchel_upgrade", new String[] { "satchel" }, new String[] { "ingot", "diamond" });
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
    }

    @Override
    protected String getUse(ItemStack stack) {
        return ChestTier.get(stack.getItemDamage())
            .getName() + "_satchel_upgrade";
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("unchecked")
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (ChestTier tier : ChestTier.values()) list.add(new ItemStack(item, 1, tier.ordinal()));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[ChestTier.values().length];
        for (ChestTier tier : ChestTier.values()) this.icons[tier.ordinal()] = register
            .registerIcon("retromcrenewed:" + tier.getName() + "_satchel_smithing_template");
        this.itemIcon = this.icons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[ChestTier.get(damage)
            .ordinal()];
    }
}
