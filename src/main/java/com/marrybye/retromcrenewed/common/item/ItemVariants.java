package com.marrybye.retromcrenewed.common.item;

import java.util.Arrays;
import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.registry.MergedBlocks;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Items that are the same but for their look and share an id. The place of a name in the list is the damage. */
public class ItemVariants extends Item {

    private final List<String> names;
    /** Those that were added, by damage. A module that is not there leaves a gap. */
    private final boolean[] added;
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    /** @param names those of 26.4; worlds save their place, so new ones go to the end */
    public ItemVariants(String id, CreativeTabs tab, String... names) {
        this.names = Arrays.asList(names);
        this.added = new boolean[names.length];
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setUnlocalizedName(RetroMCRenewed.MODID + "." + id);
        this.setCreativeTab(tab);
        GameRegistry.registerItem(this, id);
    }

    /** @param oldId the item had an id of its own with this name */
    protected ItemStack add(String name, String oldId) {
        int damage = this.names.indexOf(name);
        if (damage < 0) throw new IllegalArgumentException("No number for the item " + name);
        this.added[damage] = true;
        ItemStack stack = new ItemStack(this, 1, damage);
        ModernItems.add(name, stack);
        MergedBlocks.addItem(name, this, damage);
        MergedBlocks.addItem(oldId, this, damage);
        return stack;
    }

    public final String getName(int damage) {
        return damage >= 0 && damage < this.names.size() ? this.names.get(damage) : this.names.get(0);
    }

    public final int getVariantCount() {
        return this.added.length;
    }

    public final boolean hasVariant(int damage) {
        return damage >= 0 && damage < this.added.length && this.added[damage];
    }

    protected String getTexture(String name) {
        return name;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item." + RetroMCRenewed.MODID + "." + this.getName(stack.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int damage = 0; damage < this.added.length; damage++)
            if (this.added[damage]) list.add(new ItemStack(item, 1, damage));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[this.added.length];
        for (int damage = 0; damage < this.icons.length; damage++) if (this.added[damage]) this.icons[damage] = register
            .registerIcon(RetroMCRenewed.MODID + ":" + this.getTexture(this.names.get(damage)));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return damage >= 0 && damage < this.icons.length ? this.icons[damage] : null;
    }
}
