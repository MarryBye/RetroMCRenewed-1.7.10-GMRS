package com.marrybye.retromcrenewed.modules.emisupport.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiCraftingRecipe;
import com.marrybye.retromcrenewed.api.emi.stack.Comparison;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.accessories.AccessoryItems;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;
import com.marrybye.retromcrenewed.modules.animals.item.ItemWolfArmor;
import com.marrybye.retromcrenewed.modules.banners.BannerData;
import com.marrybye.retromcrenewed.modules.banners.BannerPattern;
import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;
import com.marrybye.retromcrenewed.modules.potions.PotionItems;
import com.marrybye.retromcrenewed.modules.potions.PotionType;

/** The recipes of the workbench whose result depends on what is in it, so that they do not name it themselves. */
final class CraftingSupport {

    private static final int GRID = 9;
    private static final int MIDDLE = 4;

    private final EmiRegistry registry;

    private CraftingSupport(EmiRegistry registry) {
        this.registry = registry;
    }

    static void register(EmiRegistry registry) {
        // Potions of ours have the same damage and another tag.
        Comparison byPotion = Comparison
            .of((a, b) -> PotionType.of(a.getItemStack()) == PotionType.of(b.getItemStack()));
        registry.setDefaultComparison(PotionItems.lingeringPotion, byPotion);
        registry.setDefaultComparison(PotionItems.tippedArrow, byPotion);
        CraftingSupport support = new CraftingSupport(registry);
        support.addDyeing();
        support.addWolfArmor();
        support.addArrows();
        support.addBanners();
    }

    private void addDyeing() {
        ItemStack[] beds = new ItemStack[DyeColors.COUNT];
        ItemStack[] bundles = new ItemStack[DyeColors.COUNT + 1];
        for (int color = 0; color < DyeColors.COUNT; color++)
            beds[color] = color == ModernBlocks.RED ? new ItemStack(Items.bed)
                : ModernBlocks.getStack(ModernBlocks.COLORS[color] + "_bed", 1);
        for (int kind = 0; kind < bundles.length; kind++) bundles[kind] = new ItemStack(AccessoryItems.bundle, 1, kind);
        dye(beds, 0);
        dye(bundles, 1);
        List<ChestTier> tiers = new ArrayList<>(Arrays.asList(ChestTier.values()));
        // Boxes that have no tier yet.
        tiers.add(0, null);
        for (ChestTier tier : tiers) {
            List<ItemStack> found = KnownItems
                .find(stack -> BlockShulkerBox.isBox(stack) && BlockShulkerBox.getTier(stack) == tier);
            if (found.isEmpty()) continue;
            ItemStack[] boxes = new ItemStack[DyeColors.COUNT + 1];
            for (int kind = 0; kind < boxes.length; kind++) boxes[kind] = new ItemStack(
                found.get(0)
                    .getItem(),
                1,
                BlockShulkerBox.getDamage(kind == 0 ? BlockShulkerBox.NO_COLOR : kind - 1, tier));
            dye(boxes, 1);
        }
    }

    private static List<ItemStack> getDyes(int color) {
        List<ItemStack> dyes = new ArrayList<>();
        dyes.add(StationSupport.getDye(color));
        for (ItemStack dye : OreDictionary.getOres(DyeColors.getOre(color)))
            if (dye.getItem() != Items.dye) dyes.add(dye);
        return dyes;
    }

    /** @param first index of the first colour */
    private void dye(ItemStack[] variants, int first) {
        for (int color = 0; color < DyeColors.COUNT; color++) {
            ItemStack result = variants[first + color];
            if (result == null || result.getItem() == null) return;
            List<ItemStack> others = Arrays.stream(variants)
                .filter(stack -> stack != null && stack != result)
                .collect(Collectors.toList());
            this.registry.addRecipe(
                new EmiCraftingRecipe(
                    Arrays.asList(Emi.any(others), Emi.any(getDyes(color))),
                    EmiStack.of(result),
                    Emi.id("crafting/dyeing", result)));
        }
    }

    private void addWolfArmor() {
        for (int color = 0; color < DyeColors.COUNT; color++) {
            ItemStack dyed = new ItemStack(AnimalItems.wolfArmor);
            ItemWolfArmor.setColor(dyed, DyeColors.getTint(color));
            this.registry.addRecipe(
                new EmiCraftingRecipe(
                    Arrays.asList(EmiStack.of(AnimalItems.wolfArmor), Emi.any(getDyes(color))),
                    EmiStack.of(dyed),
                    Emi.id("crafting/wolf_armor", color)));
        }
    }

    private void addArrows() {
        List<ItemStack> potions = KnownItems.find(stack -> stack.getItem() == PotionItems.lingeringPotion);
        for (int i = 0; i < potions.size(); i++) {
            List<EmiIngredient> grid = new ArrayList<>(Collections.nCopies(GRID, EmiStack.of(Items.arrow)));
            grid.set(MIDDLE, EmiStack.of(potions.get(i)));
            PotionType type = PotionType.of(potions.get(i));
            this.registry.addRecipe(
                new EmiCraftingRecipe(
                    grid,
                    EmiStack.of(PotionItems.dipArrows(potions.get(i), GRID - 1)),
                    Emi.id(
                        "crafting/tipped_arrow",
                        potions.get(i)
                            .getItemDamage() + (type == null ? "" : "_" + type)),
                    false));
        }
    }

    /** The one with the pattern stays, so the blank one is what is used up. */
    private void addBanners() {
        for (int color = 0; color < DyeColors.COUNT; color++) {
            BannerData.Layer layer = new BannerData.Layer(BannerPattern.CREEPER, color == 0 ? DyeColors.COUNT - 1 : 0);
            ItemStack banner = BannerData.create(1, color, Collections.singletonList(layer));
            ItemStack two = banner.copy();
            two.stackSize = 2;
            this.registry.addRecipe(
                new EmiCraftingRecipe(
                    Arrays
                        .asList(EmiStack.of(banner), EmiStack.of(BannerData.create(1, color, Collections.emptyList()))),
                    EmiStack.of(two),
                    Emi.id("crafting/banner_copy", color)) {

                    @Override
                    public boolean supportsRecipeTree() {
                        return false;
                    }
                });
        }
    }
}
