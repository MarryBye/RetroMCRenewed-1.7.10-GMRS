package com.marrybye.retromcrenewed.modules.nei.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.accessories.AccessoryItems;
import com.marrybye.retromcrenewed.modules.banners.BannerData;
import com.marrybye.retromcrenewed.modules.banners.BannerPattern;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;
import com.marrybye.retromcrenewed.modules.potions.PotionItems;

/** The recipes of the workbench whose result depends on what is in it, so that they do not name it themselves. */
final class SpecialCrafting {

    private static final int[][] GRID = new int[9][];

    static {
        for (int slot = 0; slot < GRID.length; slot++) GRID[slot] = new int[] { 25 + slot % 3 * 18, 6 + slot / 3 * 18 };
    }

    static final Station STATION = new Station(
        "crafting",
        () -> StatCollector.translateToLocal("container.crafting"),
        GRID.length,
        SpecialCrafting::getAll).looksLike("crafting_table", 84, 119, 24, GRID);

    static {
        STATION.making = SpecialCrafting::copyBanner;
    }

    private SpecialCrafting() {}

    private static List<StationRecipe> getAll() {
        List<StationRecipe> pages = new ArrayList<>();
        ItemStack[] beds = new ItemStack[DyeColors.COUNT];
        ItemStack[] bundles = new ItemStack[DyeColors.COUNT + 1];
        for (int color = 0; color < DyeColors.COUNT; color++)
            beds[color] = color == ModernBlocks.RED ? new ItemStack(Items.bed)
                : ModernBlocks.getStack(ModernBlocks.COLORS[color] + "_bed", 1);
        for (int kind = 0; kind < bundles.length; kind++) bundles[kind] = new ItemStack(AccessoryItems.bundle, 1, kind);
        addDyeing(pages, beds, 0);
        addDyeing(pages, bundles, 1);
        for (ChestTier tier : getTiers()) {
            ItemStack[] boxes = new ItemStack[DyeColors.COUNT + 1];
            ItemStack[] found = KnownItems
                .find(stack -> BlockShulkerBox.isBox(stack) && BlockShulkerBox.getTier(stack) == tier);
            if (found.length == 0) continue;
            for (int kind = 0; kind < boxes.length; kind++) boxes[kind] = new ItemStack(
                found[0].getItem(),
                1,
                BlockShulkerBox.getDamage(kind == 0 ? BlockShulkerBox.NO_COLOR : kind - 1, tier));
            addDyeing(pages, boxes, 1);
        }
        for (ItemStack potion : KnownItems.find(stack -> stack.getItem() == PotionItems.lingeringPotion)) {
            ItemStack[] slots = new ItemStack[GRID.length];
            Arrays.fill(slots, new ItemStack(Items.arrow));
            slots[4] = potion;
            pages.add(StationRecipe.of(PotionItems.dipArrows(potion, 8), slots));
        }
        for (int color = 0; color < DyeColors.COUNT; color++) {
            BannerData.Layer layer = new BannerData.Layer(BannerPattern.CREEPER, color == 0 ? DyeColors.COUNT - 1 : 0);
            pages.add(copy(BannerData.create(1, color, Collections.singletonList(layer))));
        }
        return pages;
    }

    private static List<ChestTier> getTiers() {
        List<ChestTier> tiers = new ArrayList<>(Arrays.asList(ChestTier.values()));
        // Boxes that have no tier yet.
        tiers.add(0, null);
        return tiers;
    }

    /** @param first index of the first colour */
    private static void addDyeing(List<StationRecipe> pages, ItemStack[] variants, int first) {
        for (int color = 0; color < DyeColors.COUNT; color++) {
            ItemStack result = variants[first + color];
            if (result == null || result.getItem() == null) return;
            ItemStack[] others = Arrays.stream(variants)
                .filter(stack -> stack != null && stack != result)
                .toArray(ItemStack[]::new);
            pages.add(
                new StationRecipe(Arrays.asList(others, Stations.getDyes(color)), new ItemStack[] { result }, null));
        }
    }

    private static StationRecipe copy(ItemStack banner) {
        ItemStack two = banner.copy();
        two.stackSize = 2;
        ItemStack blank = BannerData.create(1, BannerData.getBaseColor(banner), Collections.emptyList());
        return StationRecipe.of(two, banner, blank);
    }

    private static List<StationRecipe> copyBanner(ItemStack result) {
        if (!BannerData.isBanner(result)) return null;
        int layers = BannerData.getLayers(result)
            .size();
        if (layers == 0 || layers > BannerData.MAX_LAYERS) return Collections.emptyList();
        ItemStack banner = result.copy();
        banner.stackSize = 1;
        return Collections.singletonList(copy(banner));
    }
}
