package com.marrybye.retromcrenewed.modules.trims;

import java.util.Locale;

import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.item.OreNames;
import com.marrybye.retromcrenewed.modules.materials.MaterialItems;

/** The materials of 26.4 without resin. The colours of their names are the nearest that 1.7.10 has. */
public enum TrimMaterial {

    AMETHYST(null, EnumChatFormatting.DARK_PURPLE),
    COPPER("ingotCopper", EnumChatFormatting.GOLD),
    DIAMOND("gemDiamond", EnumChatFormatting.AQUA),
    EMERALD("gemEmerald", EnumChatFormatting.DARK_GREEN),
    GOLD("ingotGold", EnumChatFormatting.YELLOW),
    IRON("ingotIron", EnumChatFormatting.WHITE),
    LAPIS("gemLapis", EnumChatFormatting.BLUE),
    NETHERITE("ingotNetherite", EnumChatFormatting.DARK_GRAY),
    QUARTZ("gemQuartz", EnumChatFormatting.GRAY),
    REDSTONE("dustRedstone", EnumChatFormatting.DARK_RED);

    /** The ore dictionary has no name for amethyst that is ours only. */
    private static final String SHARD = "amethyst_shard";

    public final EnumChatFormatting color;
    private final String ore;

    TrimMaterial(String ore, EnumChatFormatting color) {
        this.ore = ore;
        this.color = color;
    }

    public String getName() {
        return this.name()
            .toLowerCase(Locale.ROOT);
    }

    static TrimMaterial of(ItemStack stack) {
        ItemStack shard = ModernItems.find(SHARD, 1);
        for (TrimMaterial material : values()) {
            boolean fits = material.ore == null ? shard != null && stack.getItem() == shard.getItem()
                : OreNames.is(stack, material.ore);
            if (fits) return material;
        }
        return null;
    }

    /** Whether there is armour of it. */
    public boolean isMetal() {
        return this == COPPER || this == DIAMOND || this == GOLD || this == IRON || this == NETHERITE;
    }

    /** trim_overrides: a trim of the metal of the armour is darker, or it could not be seen. */
    public boolean isDarkerOn(ArmorMaterial armor) {
        return switch (this) {
            case COPPER -> armor == MaterialItems.COPPER_ARMOR;
            case DIAMOND -> armor == ArmorMaterial.DIAMOND;
            case GOLD -> armor == ArmorMaterial.GOLD;
            case IRON -> armor == ArmorMaterial.IRON;
            case NETHERITE -> armor == MaterialItems.NETHERITE_ARMOR;
            default -> false;
        };
    }
}
