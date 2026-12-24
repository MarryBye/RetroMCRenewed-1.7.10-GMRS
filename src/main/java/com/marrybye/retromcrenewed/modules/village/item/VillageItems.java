package com.marrybye.retromcrenewed.modules.village.item;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.block.BlockDispenser;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.retromcrenewed.modules.banners.BannerPattern;
import com.marrybye.retromcrenewed.modules.banners.ItemLoomPattern;

import cpw.mods.fml.common.registry.GameRegistry;

/** Items of the illager update. */
public final class VillageItems {

    private static Item crossbow;
    private static Item totem;
    public static ItemIllagerEgg spawnEgg;
    private static final Map<BannerPattern, ItemLoomPattern> LOOM_PATTERNS = new EnumMap<BannerPattern, ItemLoomPattern>(
        BannerPattern.class);

    private VillageItems() {}

    public static void init() {
        crossbow = new ItemCrossbow();
        GameRegistry.registerItem(crossbow, "crossbow");
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                new ItemStack(crossbow),
                "#&#",
                "~$~",
                " # ",
                '#',
                "stickWood",
                '&',
                "ingotIron",
                '~',
                Items.string,
                '$',
                Blocks.tripwire_hook));
        totem = new ItemTotem();
        GameRegistry.registerItem(totem, "totem_of_undying");
        spawnEgg = new ItemIllagerEgg();
        GameRegistry.registerItem(spawnEgg, "illager_spawn_egg");
        BlockDispenser.dispenseBehaviorRegistry.putObject(spawnEgg, new ItemIllagerEgg.DispenserBehavior());

        for (BannerPattern pattern : BannerPattern.values()) {
            if (!pattern.needsItem()) {
                continue;
            }
            ItemLoomPattern item = new ItemLoomPattern(pattern);
            GameRegistry.registerItem(item, pattern.getItemName());
            LOOM_PATTERNS.put(pattern, item);
            ItemStack ingredient = pattern.getIngredient();
            if (ingredient != null) {
                GameRegistry.addRecipe(new ShapelessOreRecipe(new ItemStack(item), Items.paper, ingredient));
            }
        }
    }

    public static boolean isCrossbow(ItemStack stack) {
        return stack != null && stack.getItem() == crossbow;
    }

    public static boolean isTotem(ItemStack stack) {
        return stack != null && stack.getItem() == totem;
    }

    public static Item getCrossbow() {
        return crossbow;
    }

    public static ItemStack createCrossbow(int count) {
        return new ItemStack(crossbow, count);
    }

    public static ItemStack createTotem() {
        return new ItemStack(totem);
    }

    public static ItemStack createLoomPattern(BannerPattern pattern) {
        return new ItemStack(LOOM_PATTERNS.get(pattern));
    }
}
