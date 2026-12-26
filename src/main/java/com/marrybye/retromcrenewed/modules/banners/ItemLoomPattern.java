package com.marrybye.retromcrenewed.modules.banners;

import java.util.Arrays;
import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.common.item.ItemVariants;

/**
 * Banner pattern item; the loom does not use it up. Neither the class nor the unlocalized name contains "banner",
 * because shields take any such item for a banner when it decorates shields.
 */
public class ItemLoomPattern extends ItemVariants {

    /** By damage. A pattern with an item that is added later has to come after the others. */
    private static final BannerPattern[] PATTERNS = Arrays.stream(BannerPattern.values())
        .filter(BannerPattern::needsItem)
        .toArray(BannerPattern[]::new);

    public ItemLoomPattern() {
        super(
            "loom_pattern",
            CreativeTabs.tabMisc,
            Arrays.stream(PATTERNS)
                .map(BannerPattern::getItemName)
                .toArray(String[]::new));
        this.setMaxStackSize(1);
        for (BannerPattern pattern : PATTERNS) this.add(pattern.getItemName(), pattern.getItemName());
    }

    public static BannerPattern getPattern(ItemStack stack) {
        return PATTERNS[MathHelper.clamp_int(stack.getItemDamage(), 0, PATTERNS.length - 1)];
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return this.getUnlocalizedName();
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add(
            EnumChatFormatting.GRAY + StatCollector
                .translateToLocal("item.retromcrenewed.loom_pattern." + getPattern(stack).getAssetName() + ".desc"));
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        switch (getPattern(stack)) {
            case CREEPER:
            case SKULL:
                return EnumRarity.uncommon;
            case MOJANG:
                return EnumRarity.epic;
            default:
                return EnumRarity.common;
        }
    }
}
