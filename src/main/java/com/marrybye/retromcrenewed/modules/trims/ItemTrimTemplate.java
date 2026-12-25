package com.marrybye.retromcrenewed.modules.trims;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.modules.workstations.item.ItemSmithingTemplate;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The templates of all patterns; the metadata tells which one it is. */
public class ItemTrimTemplate extends ItemSmithingTemplate {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    ItemTrimTemplate() {
        super(
            "armor_trim",
            new String[] { "helmet", "chestplate", "leggings", "boots" },
            new String[] { "ingot", "redstone_dust", "lapis_lazuli", "quartz", "diamond", "emerald",
                "amethyst_shard" });
        this.setHasSubtypes(true);
    }

    static String getPatternName(TrimPattern pattern) {
        return StatCollector.translateToLocal("trim_pattern.retromcrenewed." + pattern.getName());
    }

    @Override
    protected String getSubtitle(ItemStack stack) {
        return getPatternName(TrimPattern.byMeta(stack.getItemDamage()));
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return TrimPattern.byMeta(stack.getItemDamage()).rarity;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("unchecked")
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (TrimPattern pattern : TrimPattern.values()) list.add(new ItemStack(item, 1, pattern.ordinal()));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        TrimPattern[] patterns = TrimPattern.values();
        this.icons = new IIcon[patterns.length];
        for (int i = 0; i < patterns.length; ++i)
            this.icons[i] = register.registerIcon("retromcrenewed:" + patterns[i].getItemName());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int meta) {
        return this.icons[TrimPattern.byMeta(meta)
            .ordinal()];
    }
}
