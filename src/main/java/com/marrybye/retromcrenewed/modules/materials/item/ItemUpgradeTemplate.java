package com.marrybye.retromcrenewed.modules.materials.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/** The template that turns diamond into netherite; SmithingTemplateItem of 26.4. */
public class ItemUpgradeTemplate extends Item {

    private static final String KEY = "item.retromcrenewed.smithing_template.";

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.uncommon;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(EnumChatFormatting.GRAY + text("netherite_upgrade"));
        lines.add("");
        lines.add(EnumChatFormatting.GRAY + text("applies_to"));
        lines.add(" " + EnumChatFormatting.BLUE + text("netherite_upgrade.applies_to"));
        lines.add(EnumChatFormatting.GRAY + text("ingredients"));
        lines.add(" " + EnumChatFormatting.BLUE + text("netherite_upgrade.ingredients"));
    }

    private static String text(String key) {
        return StatCollector.translateToLocal(KEY + key);
    }
}
