package com.marrybye.retromcrenewed.modules.trims;

import java.util.Locale;

import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.item.OreNames;
import com.marrybye.retromcrenewed.modules.materials.MaterialItems;

/** The materials of 26.4. The colours of their names are the nearest that 1.7.10 has. */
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
    REDSTONE("dustRedstone", EnumChatFormatting.DARK_RED),
    RESIN(null, EnumChatFormatting.GOLD);

    /** The ore dictionary has no names for them that are ours only. */
    private static final String SHARD = "amethyst_shard";
    private static final String BRICK = "resin_brick";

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
        for (TrimMaterial material : values()) {
            boolean fits = material.ore == null ? isOwn(stack, material == RESIN ? BRICK : SHARD)
                : OreNames.is(stack, material.ore);
            if (fits) return material;
        }
        return null;
    }

    private static boolean isOwn(ItemStack stack, String name) {
        ItemStack own = ModernItems.find(name, 1);
        return own != null && stack.getItem() == own.getItem();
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
