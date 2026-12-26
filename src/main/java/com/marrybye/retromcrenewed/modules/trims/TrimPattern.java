package com.marrybye.retromcrenewed.modules.trims;

import java.util.Locale;

import net.minecraft.init.Blocks;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

/** The patterns of 26.4 without those of the ancient city, whose numbers 9 and 10 stay free. */
public enum TrimPattern {

    SENTRY(0, "cobblestone"),
    VEX(1, "cobblestone", EnumRarity.rare),
    WILD(2, "mossy_cobblestone"),
    COAST(3, "cobblestone"),
    DUNE(4, "sandstone"),
    WAYFINDER(5, "terracotta"),
    RAISER(6, "terracotta"),
    SHAPER(7, "terracotta"),
    HOST(8, "terracotta"),
    TIDE(11, "prismarine"),
    SNOUT(12, "blackstone"),
    RIB(13, "netherrack"),
    EYE(14, "end_stone", EnumRarity.rare),
    SPIRE(15, "purpur_block", EnumRarity.rare),
    /** Its copies need the rod of a breeze, which we do not have. */
    FLOW(16, "breeze_rod"),
    BOLT(17, "copper_block");

    /** The metadata of the template. */
    public final int number;
    public final EnumRarity rarity;
    private final String copiedWith;

    TrimPattern(int number, String copiedWith) {
        this(number, copiedWith, EnumRarity.uncommon);
    }

    TrimPattern(int number, String copiedWith, EnumRarity rarity) {
        this.number = number;
        this.copiedWith = copiedWith;
        this.rarity = rarity;
    }

    public String getName() {
        return this.name()
            .toLowerCase(Locale.ROOT);
    }

    /** The name of its template in 26.4. */
    public String getItemName() {
        return this.getName() + "_armor_trim_smithing_template";
    }

    public static TrimPattern byMeta(int meta) {
        for (TrimPattern pattern : values()) if (pattern.number == meta) return pattern;
        return SENTRY;
    }

    /** The block that is needed to copy the template, or null. */
    ItemStack getCopiedWith() {
        return switch (this.copiedWith) {
            case "cobblestone" -> new ItemStack(Blocks.cobblestone);
            case "mossy_cobblestone" -> new ItemStack(Blocks.mossy_cobblestone);
            case "sandstone" -> new ItemStack(Blocks.sandstone);
            case "terracotta" -> new ItemStack(Blocks.hardened_clay);
            case "netherrack" -> new ItemStack(Blocks.netherrack);
            case "end_stone" -> new ItemStack(Blocks.end_stone);
            default -> ModernBlocks.getStack(this.copiedWith, 1);
        };
    }
}
