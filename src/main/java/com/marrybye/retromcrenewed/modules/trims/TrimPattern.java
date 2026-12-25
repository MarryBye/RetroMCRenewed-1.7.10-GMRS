package com.marrybye.retromcrenewed.modules.trims;

import java.util.Locale;

import net.minecraft.init.Blocks;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

/** The patterns of 26.4. Their order is the metadata of the templates, so new ones go to the end. */
public enum TrimPattern {

    SENTRY("cobblestone"),
    VEX("cobblestone", EnumRarity.rare),
    WILD("mossy_cobblestone"),
    COAST("cobblestone"),
    DUNE("sandstone"),
    WAYFINDER("terracotta"),
    RAISER("terracotta"),
    SHAPER("terracotta"),
    HOST("terracotta"),
    WARD("cobbled_deepslate", EnumRarity.rare),
    SILENCE("cobbled_deepslate", EnumRarity.epic),
    TIDE("prismarine"),
    SNOUT("blackstone"),
    RIB("netherrack"),
    EYE("end_stone", EnumRarity.rare),
    SPIRE("purpur_block", EnumRarity.rare),
    /** Its copies need the rod of a breeze, which we do not have. */
    FLOW("breeze_rod"),
    BOLT("copper_block");

    public final EnumRarity rarity;
    private final String copiedWith;

    TrimPattern(String copiedWith) {
        this(copiedWith, EnumRarity.uncommon);
    }

    TrimPattern(String copiedWith, EnumRarity rarity) {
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
        return values()[meta >= 0 && meta < values().length ? meta : 0];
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
