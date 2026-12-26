package com.marrybye.retromcrenewed.modules.nei.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.banners.BannerData;
import com.marrybye.retromcrenewed.modules.banners.BannerPattern;
import com.marrybye.retromcrenewed.modules.banners.ItemLoomPattern;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.potions.Brewing;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationBlocks;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockComposter;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockFurnaceMachine.FurnaceKind;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockStonecutter;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityMachineFurnace;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiFletchingTable;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiSmithingTable;
import com.marrybye.retromcrenewed.modules.workstations.client.gui.GuiStonecutter;
import com.marrybye.retromcrenewed.modules.workstations.recipe.CuttingRecipes;
import com.marrybye.retromcrenewed.modules.workstations.recipe.FletchingRecipes;
import com.marrybye.retromcrenewed.modules.workstations.recipe.SmithingRecipe;
import com.marrybye.retromcrenewed.modules.workstations.recipe.SmithingRecipes;

/** The stations and what they make. */
final class Stations {

    private static final int AWKWARD_POTION = 16;
    private static final int CAMPFIRE_SECONDS = 30;
    private static final String ID = "retromcrenewed.";

    static final Station STONECUTTER = new Station(
        ID + "stonecutting",
        nameOf(getStonecutter()),
        1,
        () -> cut(CuttingRecipes.STONECUTTER)).opensFrom(GuiStonecutter.class, 20, 33);
    static final Station SAWMILL = new Station(
        ID + "sawing",
        nameOf(getSawmill()),
        1,
        () -> cut(CuttingRecipes.SAWMILL));
    static final Station SMITHING = new Station(
        ID + "smithing",
        nameOf(new ItemStack(WorkstationBlocks.smithingTable)),
        3,
        Stations::smith).opensFrom(GuiSmithingTable.class, 8, 48);
    static final Station FLETCHING = new Station(
        ID + "fletching",
        nameOf(new ItemStack(WorkstationBlocks.fletchingTable)),
        3,
        Stations::fletch).opensFrom(GuiFletchingTable.class, 35, 35);
    static final Station LOOM = new Station(
        ID + "weaving",
        nameOf(new ItemStack(WorkstationBlocks.loom)),
        3,
        Stations::weave);
    static final Station CARTOGRAPHY = new Station(
        ID + "cartography",
        nameOf(new ItemStack(WorkstationBlocks.cartographyTable)),
        2,
        Stations::drawMaps).withNotes();
    static final Station SMOKER = furnace("smoking", WorkstationBlocks.smoker, FurnaceKind.SMOKER);
    static final Station BLAST_FURNACE = furnace("blasting", WorkstationBlocks.blastFurnace, FurnaceKind.BLAST_FURNACE);
    static final Station CAMPFIRE = new Station(
        ID + "campfire",
        nameOf(ModernBlocks.getStack("campfire", 1)),
        1,
        Stations::roast).withNotes();
    static final Station COMPOSTER = new Station(
        ID + "composting",
        nameOf(new ItemStack(WorkstationBlocks.composter)),
        1,
        Stations::compost).withNotes();
    /** Those that vanilla does not know, on another page of the brewing stand. */
    static final Station BREWING = new Station(
        "brewing",
        () -> StatCollector.translateToLocal("container.brewing"),
        2,
        Stations::brew).looksLike("brewing_stand", 70, 97, 35, new int[] { 51, 35 }, new int[] { 74, 6 });

    static {
        LOOM.making = Stations::unweave;
        LOOM.using = Stations::weaveWith;
    }

    private static List<ItemStack> fuels;

    private Stations() {}

    static ItemStack getStonecutter() {
        return new ItemStack(WorkstationBlocks.stonecutter);
    }

    static ItemStack getSawmill() {
        return new ItemStack(WorkstationBlocks.stonecutter, 1, BlockStonecutter.SAWMILL);
    }

    private static Supplier<String> nameOf(ItemStack stack) {
        return stack::getDisplayName;
    }

    private static Station furnace(String id, Block block, FurnaceKind kind) {
        Station station = new Station(ID + id, nameOf(new ItemStack(block)), 1, () -> smelt(kind))
            .looksLike("furnace", 74, 111, 24, new int[] { 51, 6 });
        station.burnsFuel = true;
        return station;
    }

    static synchronized ItemStack[] getFuels() {
        if (fuels == null)
            fuels = Arrays.asList(KnownItems.find(stack -> TileEntityFurnace.getItemBurnTime(stack) > 0));
        return fuels.toArray(new ItemStack[0]);
    }

    private static List<StationRecipe> cut(CuttingRecipes recipes) {
        List<ItemStack> inputs = recipes.getInputs();
        for (ItemStack stack : KnownItems.all()) {
            if (inputs.stream()
                .noneMatch(stack::isItemEqual) && recipes.hasRecipes(stack)) inputs.add(stack);
        }
        List<StationRecipe> pages = new ArrayList<>();
        for (ItemStack input : inputs) {
            for (ItemStack output : recipes.get(input)) pages.add(StationRecipe.of(output, input));
        }
        return pages;
    }

    private static List<StationRecipe> smith() {
        List<StationRecipe> pages = new ArrayList<>();
        for (SmithingRecipe recipe : SmithingRecipes.getAll()) {
            ItemStack[] bases = KnownItems.find(recipe::isBase);
            ItemStack[] additions = KnownItems.find(recipe::isAddition);
            for (ItemStack template : KnownItems.find(recipe::isTemplate)) {
                List<ItemStack> usedBases = new ArrayList<>();
                List<ItemStack> usedAdditions = new ArrayList<>();
                List<ItemStack> results = new ArrayList<>();
                for (ItemStack base : bases) {
                    for (ItemStack addition : additions) {
                        ItemStack result = recipe.craft(template, base, addition);
                        if (result == null) continue;
                        usedBases.add(base);
                        usedAdditions.add(addition);
                        results.add(result);
                    }
                    if (recipe.fitsManyItems()) continue;
                    addPage(pages, template, usedBases, usedAdditions, results);
                    usedBases.clear();
                    usedAdditions.clear();
                    results.clear();
                }
                addPage(pages, template, usedBases, usedAdditions, results);
            }
        }
        return pages;
    }

    private static void addPage(List<StationRecipe> pages, ItemStack template, List<ItemStack> bases,
        List<ItemStack> additions, List<ItemStack> results) {
        if (results.isEmpty()) return;
        pages.add(
            new StationRecipe(
                Arrays.asList(new ItemStack[] { template }, toArray(bases), toArray(additions)),
                toArray(results),
                null));
    }

    private static ItemStack[] toArray(List<ItemStack> stacks) {
        return stacks.toArray(new ItemStack[0]);
    }

    private static List<StationRecipe> fletch() {
        List<StationRecipe> pages = new ArrayList<>();
        ItemStack[] shafts = KnownItems.find(stack -> FletchingRecipes.isIngredient(FletchingRecipes.SHAFT, stack));
        for (ItemStack tip : KnownItems.find(stack -> FletchingRecipes.isIngredient(FletchingRecipes.TIP, stack))) {
            pages.add(
                new StationRecipe(
                    Arrays.asList(new ItemStack[] { tip }, shafts, new ItemStack[] { new ItemStack(Items.feather) }),
                    new ItemStack[] { FletchingRecipes.getResult(tip) },
                    null));
        }
        return pages;
    }

    private static ItemStack getDye(int color) {
        return new ItemStack(Items.dye, 1, DyeColors.COUNT - 1 - color);
    }

    private static ItemStack getPatternItem(BannerPattern pattern) {
        ItemStack[] items = KnownItems
            .find(stack -> stack.getItem() instanceof ItemLoomPattern && ItemLoomPattern.getPattern(stack) == pattern);
        return items.length == 0 ? null : items[0];
    }

    private static ItemStack weave(ItemStack banner, BannerPattern pattern, int color) {
        List<BannerData.Layer> layers = new ArrayList<>(BannerData.getLayers(banner));
        layers.add(new BannerData.Layer(pattern, color));
        ItemStack result = banner.copy();
        result.stackSize = 1;
        BannerData.setLayers(result, layers);
        return result;
    }

    /** One page for each pattern, with all colours in turns. */
    private static List<StationRecipe> weave() {
        return weaveOn(null);
    }

    /** @param banner null for one on which the colour can be seen */
    private static List<StationRecipe> weaveOn(ItemStack banner) {
        List<StationRecipe> pages = new ArrayList<>();
        for (BannerPattern pattern : BannerPattern.values()) {
            ItemStack[] banners = new ItemStack[DyeColors.COUNT];
            ItemStack[] dyes = new ItemStack[DyeColors.COUNT];
            ItemStack[] results = new ItemStack[DyeColors.COUNT];
            for (int color = 0; color < DyeColors.COUNT; color++) {
                banners[color] = banner != null ? banner
                    : BannerData.create(1, color == 0 ? DyeColors.COUNT - 1 : 0, Collections.emptyList());
                dyes[color] = getDye(color);
                results[color] = weave(banners[color], pattern, color);
            }
            ItemStack item = pattern.needsItem() ? getPatternItem(pattern) : null;
            pages.add(
                new StationRecipe(
                    Arrays.asList(banners, dyes, item == null ? null : new ItemStack[] { item }),
                    results,
                    null));
        }
        return pages;
    }

    /** The last layer of a banner. */
    private static List<StationRecipe> unweave(ItemStack result) {
        if (!BannerData.isBanner(result)) return null;
        List<BannerData.Layer> layers = new ArrayList<>(BannerData.getLayers(result));
        if (layers.isEmpty() || layers.size() > BannerData.MAX_LAYERS) return Collections.emptyList();
        BannerData.Layer last = layers.remove(layers.size() - 1);
        ItemStack banner = BannerData.create(1, BannerData.getBaseColor(result), layers);
        ItemStack item = last.pattern.needsItem() ? getPatternItem(last.pattern) : null;
        ItemStack made = result.copy();
        made.stackSize = 1;
        return Collections.singletonList(StationRecipe.of(made, banner, getDye(last.color), item));
    }

    private static List<StationRecipe> weaveWith(ItemStack ingredient) {
        if (BannerData.isBanner(ingredient)) {
            if (BannerData.getLayers(ingredient)
                .size() >= BannerData.MAX_LAYERS) return Collections.emptyList();
            ItemStack banner = ingredient.copy();
            banner.stackSize = 1;
            return weaveOn(banner);
        }
        int color = DyeColors.ofDye(ingredient);
        ItemStack dye = color < 0 ? ingredient : getDye(color);
        List<StationRecipe> pages = new ArrayList<>();
        for (StationRecipe recipe : LOOM.all()) {
            StationRecipe part = recipe.using(dye);
            if (part != null) pages.add(part);
        }
        return pages;
    }

    private static List<StationRecipe> drawMaps() {
        List<StationRecipe> pages = new ArrayList<>();
        Map<ItemStack, String> additions = new LinkedHashMap<>();
        additions.put(new ItemStack(Items.map), "copy");
        additions.put(new ItemStack(Items.paper), "scale");
        additions.put(new ItemStack(Blocks.glass_pane), "lock");
        additions.forEach(
            (addition, note) -> pages.add(
                new StationRecipe(
                    Arrays.asList(new ItemStack[] { new ItemStack(Items.filled_map) }, new ItemStack[] { addition }),
                    new ItemStack[] { new ItemStack(Items.filled_map, note.equals("copy") ? 2 : 1) },
                    StatCollector.translateToLocal("nei.retromcrenewed.map." + note))));
        return pages;
    }

    @SuppressWarnings("unchecked")
    private static Map<ItemStack, ItemStack> getSmelting() {
        return FurnaceRecipes.smelting()
            .getSmeltingList();
    }

    private static List<StationRecipe> smelt(FurnaceKind kind) {
        List<StationRecipe> pages = new ArrayList<>();
        getSmelting().forEach(
            (input, result) -> {
                if (TileEntityMachineFurnace.makes(kind, result)) pages.add(StationRecipe.of(result, input));
            });
        return pages;
    }

    private static List<StationRecipe> roast() {
        List<StationRecipe> pages = new ArrayList<>();
        String note = StatCollector.translateToLocalFormatted("nei.retromcrenewed.seconds", CAMPFIRE_SECONDS);
        getSmelting().forEach((input, result) -> {
            if (result != null && result.getItem() instanceof ItemFood) pages.add(
                new StationRecipe(
                    Collections.singletonList(new ItemStack[] { input }),
                    new ItemStack[] { result },
                    note));
        });
        return pages;
    }

    /** One page for all items that fill the composter with the same chance. */
    private static List<StationRecipe> compost() {
        Map<Float, List<ItemStack>> byChance = new TreeMap<>(Collections.reverseOrder());
        for (ItemStack stack : KnownItems.all()) {
            float chance = BlockComposter.getCompostChance(stack);
            if (chance > 0) byChance.computeIfAbsent(chance, key -> new ArrayList<>())
                .add(stack);
        }
        List<StationRecipe> pages = new ArrayList<>();
        byChance.forEach(
            (chance, stacks) -> pages.add(
                new StationRecipe(
                    Collections.singletonList(toArray(stacks)),
                    new ItemStack[] { new ItemStack(Items.dye, 1, 15) },
                    Math.round(chance * 100) + "%")));
        return pages;
    }

    private static List<StationRecipe> brew() {
        List<ItemStack> bottles = new ArrayList<>(
            Arrays.asList(KnownItems.find(stack -> stack.getItem() instanceof ItemPotion)));
        bottles.add(new ItemStack(Items.potionitem, 1, AWKWARD_POTION));
        List<StationRecipe> pages = new ArrayList<>();
        for (Item ingredient : Brewing.getIngredients()) {
            ItemStack stack = new ItemStack(ingredient);
            for (ItemStack bottle : bottles) {
                ItemStack result = Brewing.brew(bottle, stack);
                if (result != null) pages.add(StationRecipe.of(result, bottle, stack));
            }
        }
        return pages;
    }

    static ItemStack[] getDyes(int color) {
        List<ItemStack> dyes = new ArrayList<>();
        dyes.add(getDye(color));
        for (ItemStack dye : OreDictionary.getOres(DyeColors.getOre(color))) {
            if (dye.getItem() != Items.dye) dyes.add(dye);
        }
        return toArray(dyes);
    }

}
