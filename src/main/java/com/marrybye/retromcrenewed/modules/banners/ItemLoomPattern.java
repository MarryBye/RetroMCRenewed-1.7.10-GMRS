package com.marrybye.retromcrenewed.modules.banners;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.common.registry.ModTabs;

/**
 * Banner pattern item; the loom does not use it up. Neither the class nor the unlocalized name contains "banner",
 * because Combat Backport takes any such item for a banner when it decorates shields.
 */
public class ItemLoomPattern extends Item {

    public final BannerPattern pattern;

    public ItemLoomPattern(BannerPattern pattern) {
        this.pattern = pattern;
        this.setUnlocalizedName("retromcrenewed.loom_pattern");
        this.setTextureName("retromcrenewed:" + pattern.getItemName());
        this.setMaxStackSize(1);
        this.setCreativeTab(ModTabs.VILLAGE);
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add(
            EnumChatFormatting.GRAY + StatCollector
                .translateToLocal("item.retromcrenewed.loom_pattern." + this.pattern.getAssetName() + ".desc"));
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        switch (this.pattern) {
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
