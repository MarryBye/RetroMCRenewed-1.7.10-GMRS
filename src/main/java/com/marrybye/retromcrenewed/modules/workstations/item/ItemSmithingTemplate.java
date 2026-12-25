package com.marrybye.retromcrenewed.modules.workstations.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

/** SmithingTemplateItem of 26.4: it tells what the smithing table does with it. */
public class ItemSmithingTemplate extends Item {

    private static final String KEY = "item.retromcrenewed.smithing_template.";

    private final String use;
    /** Pictures in the empty slots of the table. */
    public final String[] baseIcons;
    public final String[] additionIcons;

    /** @param use part of the keys of its texts */
    public ItemSmithingTemplate(String use, String[] baseIcons, String[] additionIcons) {
        this.use = use;
        this.baseIcons = baseIcons;
        this.additionIcons = additionIcons;
    }

    public String getBaseHint() {
        return KEY + this.use + ".base_slot_description";
    }

    public String getAdditionHint() {
        return KEY + this.use + ".additions_slot_description";
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.uncommon;
    }

    /** Part of the keys of the lines in its description. */
    protected String getUse(ItemStack stack) {
        return this.use;
    }

    /** What it makes, below its name. */
    protected String getSubtitle(ItemStack stack) {
        return text(this.getUse(stack));
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(EnumChatFormatting.GRAY + this.getSubtitle(stack));
        lines.add("");
        lines.add(EnumChatFormatting.GRAY + text("applies_to"));
        lines.add(" " + EnumChatFormatting.BLUE + text(this.getUse(stack) + ".applies_to"));
        lines.add(EnumChatFormatting.GRAY + text("ingredients"));
        lines.add(" " + EnumChatFormatting.BLUE + text(this.getUse(stack) + ".ingredients"));
    }

    private static String text(String key) {
        return StatCollector.translateToLocal(KEY + key);
    }
}
