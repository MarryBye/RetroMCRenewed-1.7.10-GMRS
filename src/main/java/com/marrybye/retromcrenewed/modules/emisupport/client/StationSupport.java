package com.marrybye.retromcrenewed.modules.emisupport.client;

import static com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories.CRAFTING;
import static com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories.FUEL;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.handler.EmiCraftContext;
import com.marrybye.retromcrenewed.api.emi.shim.recipe.CookingRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.recipe.Compostables;
import com.marrybye.retromcrenewed.common.recipe.CuttingRecipes;
import com.marrybye.retromcrenewed.common.recipe.SmithingRecipe;
import com.marrybye.retromcrenewed.common.recipe.SmithingRecipes;
import com.marrybye.retromcrenewed.common.util.DyeColors;
import com.marrybye.retromcrenewed.modules.banners.BannerData;
import com.marrybye.retromcrenewed.modules.banners.BannerPattern;
import com.marrybye.retromcrenewed.modules.banners.ItemLoomPattern;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.EmiBrewingRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.EmiCookingRecipe;
import com.marrybye.retromcrenewed.modules.emisupport.client.handler.StationHandler;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.MatchedEmiRecipe;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.StationEmiRecipe;
import com.marrybye.retromcrenewed.modules.potions.Brewing;
import com.marrybye.retromcrenewed.modules.potions.PotionItems;
import com.marrybye.retromcrenewed.modules.redstone.RedstoneBlocks;
import com.marrybye.retromcrenewed.modules.redstone.crafter.ContainerCrafter;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationBlocks;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockFurnaceMachine.FurnaceKind;
import com.marrybye.retromcrenewed.modules.workstations.block.BlockStonecutter;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityMachineFurnace;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerCartographyTable;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerFletchingTable;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerLoom;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerMachineFurnace;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerSmithingTable;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerStonecutter;
import com.marrybye.retromcrenewed.modules.workstations.network.WorkstationsNetwork;
import com.marrybye.retromcrenewed.modules.workstations.recipe.FletchingRecipes;

/** The stations and what they make. */
final class StationSupport {

    private static final int AWKWARD_POTION = 16;
    private static final int CAMPFIRE_TIME = 600;
    private static final int BONE_MEAL = 15;

    private final EmiRegistry registry;

    private StationSupport(EmiRegistry registry) {
        this.registry = registry;
    }

    static void register(EmiRegistry registry) {
        StationSupport support = new StationSupport(registry);
        support.addCutting();
        support.addSmithing();
        support.addFletching();
        support.addLoom();
        support.addMaps();
        support.addCooking();
        support.addCompost();
        support.addBrewing();
        support.addCrafter();
    }

    /** With the station as its icon and as what it is done with. */
    private EmiRecipeCategory add(String domain, String name, ItemStack station) {
        EmiRecipeCategory category = Emi.category(domain, name, station);
        this.registry.addCategory(category);
        this.registry.addWorkstation(category, EmiStack.of(station));
        return category;
    }

    private void addCutting() {
        EmiRecipeCategory stones = add("minecraft", "stonecutting", new ItemStack(WorkstationBlocks.stonecutter));
        EmiRecipeCategory woods = add(
            "retromcrenewed",
            "sawing",
            new ItemStack(WorkstationBlocks.stonecutter, 1, BlockStonecutter.SAWMILL));
        cut(stones, CuttingRecipes.STONECUTTER);
        cut(woods, CuttingRecipes.SAWMILL);
        this.registry.addRecipeHandler(
            ContainerStonecutter.class,
            new StationHandler<ContainerStonecutter>(
                1,
                true,
                (container, category) -> container.isSawmill() == (category == woods),
                stones,
                woods) {

                /** The station has to know which of its recipes is meant. */
                @Override
                public boolean craft(EmiRecipe recipe, EmiCraftContext<ContainerStonecutter> context) {
                    if (!super.craft(recipe, context)) return false;
                    CuttingRecipes recipes = recipe.getCategory() == woods ? CuttingRecipes.SAWMILL
                        : CuttingRecipes.STONECUTTER;
                    ItemStack wanted = recipe.getOutputs()
                        .get(0)
                        .getItemStack();
                    List<ItemStack> outputs = recipes.get(
                        recipe.getInputs()
                            .get(0)
                            .getEmiStacks()
                            .get(0)
                            .getItemStack());
                    for (int i = 0; i < outputs.size(); i++) {
                        if (!ItemStack.areItemStacksEqual(outputs.get(i), wanted)) continue;
                        context.getScreenHandler()
                            .setSelectedRecipe(i);
                        WorkstationsNetwork.sendSelectStationRecipe(i);
                    }
                    return true;
                }
            });
    }

    private void cut(EmiRecipeCategory category, CuttingRecipes recipes) {
        List<ItemStack> inputs = recipes.getInputs();
        for (ItemStack stack : KnownItems.all()) {
            if (inputs.stream()
                .noneMatch(stack::isItemEqual) && recipes.hasRecipes(stack)) inputs.add(stack);
        }
        for (ItemStack input : inputs) for (ItemStack output : recipes.get(input)) this.registry.addRecipe(
            new StationEmiRecipe(
                category,
                Emi.id(
                    category.getId()
                        .getResourcePath(),
                    input,
                    output),
                EmiStack.of(output),
                EmiStack.of(input)));
    }

    private void addSmithing() {
        EmiRecipeCategory category = add("minecraft", "smithing", new ItemStack(WorkstationBlocks.smithingTable));
        for (SmithingRecipe recipe : SmithingRecipes.getAll()) {
            List<ItemStack> bases = KnownItems.find(recipe::isBase);
            List<ItemStack> additions = KnownItems.find(recipe::isAddition);
            for (ItemStack template : KnownItems.find(recipe::isTemplate))
                smith(category, recipe, template, bases, additions);
        }
        this.registry.addRecipeHandler(
            ContainerSmithingTable.class,
            new StationHandler<ContainerSmithingTable>(3, true, category));
    }

    private void smith(EmiRecipeCategory category, SmithingRecipe recipe, ItemStack template, List<ItemStack> bases,
        List<ItemStack> additions) {
        List<ItemStack> usedBases = new ArrayList<>();
        List<ItemStack> usedAdditions = new ArrayList<>();
        List<ItemStack> results = new ArrayList<>();
        for (ItemStack base : bases) for (ItemStack addition : additions) {
            ItemStack result = recipe.craft(template, base, addition);
            if (result == null) continue;
            if (!recipe.fitsManyItems()) {
                this.registry.addRecipe(
                    new StationEmiRecipe(
                        category,
                        Emi.id("smithing", template, base, addition),
                        EmiStack.of(result),
                        EmiStack.of(template),
                        EmiStack.of(base),
                        EmiStack.of(addition)));
                continue;
            }
            usedBases.add(base);
            usedAdditions.add(addition);
            results.add(result);
        }
        if (results.isEmpty()) return;
        this.registry.addRecipe(
            new MatchedEmiRecipe(
                category,
                Emi.id("smithing", template),
                Arrays.asList(Collections.nCopies(results.size(), template), usedBases, usedAdditions),
                results));
    }

    private void addFletching() {
        EmiRecipeCategory category = add(
            "retromcrenewed",
            "fletching",
            new ItemStack(WorkstationBlocks.fletchingTable));
        List<ItemStack> shafts = KnownItems.find(stack -> FletchingRecipes.isIngredient(FletchingRecipes.SHAFT, stack));
        for (ItemStack tip : KnownItems.find(stack -> FletchingRecipes.isIngredient(FletchingRecipes.TIP, stack)))
            this.registry.addRecipe(
                new StationEmiRecipe(
                    category,
                    Emi.id("fletching", tip),
                    EmiStack.of(FletchingRecipes.getResult(tip)),
                    EmiStack.of(tip),
                    Emi.any(shafts),
                    EmiStack.of(Items.feather)));
        this.registry.addRecipeHandler(
            ContainerFletchingTable.class,
            new StationHandler<ContainerFletchingTable>(3, true, category));
    }

    private static ItemStack getPatternItem(BannerPattern pattern) {
        List<ItemStack> items = KnownItems
            .find(stack -> stack.getItem() instanceof ItemLoomPattern && ItemLoomPattern.getPattern(stack) == pattern);
        return items.isEmpty() ? null : items.get(0);
    }

    /** One page for each pattern, with all colours in turns. */
    private void addLoom() {
        EmiRecipeCategory category = add("retromcrenewed", "weaving", new ItemStack(WorkstationBlocks.loom));
        for (BannerPattern pattern : BannerPattern.values()) {
            List<ItemStack> banners = new ArrayList<>();
            List<ItemStack> dyes = new ArrayList<>();
            List<ItemStack> results = new ArrayList<>();
            for (int color = 0; color < DyeColors.COUNT; color++) {
                // One on which the colour can be seen.
                int base = color == 0 ? DyeColors.COUNT - 1 : 0;
                banners.add(BannerData.create(1, base, Collections.emptyList()));
                dyes.add(getDye(color));
                results
                    .add(BannerData.create(1, base, Collections.singletonList(new BannerData.Layer(pattern, color))));
            }
            List<List<ItemStack>> choices = new ArrayList<>(Arrays.asList(banners, dyes));
            ItemStack item = pattern.needsItem() ? getPatternItem(pattern) : null;
            if (item != null) choices.add(Collections.nCopies(results.size(), item));
            this.registry.addRecipe(
                new MatchedEmiRecipe(
                    category,
                    Emi.id(
                        "weaving",
                        pattern.name()
                            .toLowerCase(java.util.Locale.ROOT)),
                    choices,
                    results));
        }
        this.registry.addRecipeHandler(ContainerLoom.class, new StationHandler<ContainerLoom>(3, true, category));
    }

    static ItemStack getDye(int color) {
        return new ItemStack(Items.dye, 1, DyeColors.COUNT - 1 - color);
    }

    private void addMaps() {
        EmiRecipeCategory category = add(
            "retromcrenewed",
            "cartography",
            new ItemStack(WorkstationBlocks.cartographyTable));
        addMap(category, "copy", new ItemStack(Items.map), 2);
        addMap(category, "scale", new ItemStack(Items.paper), 1);
        addMap(category, "lock", new ItemStack(Blocks.glass_pane), 1);
        this.registry.addRecipeHandler(
            ContainerCartographyTable.class,
            new StationHandler<ContainerCartographyTable>(2, true, category));
    }

    private void addMap(EmiRecipeCategory category, String work, ItemStack addition, int count) {
        this.registry.addRecipe(
            new StationEmiRecipe(
                category,
                Emi.id("cartography", work),
                EmiStack.of(new ItemStack(Items.filled_map, count)),
                EmiStack.of(Items.filled_map),
                EmiStack.of(addition)) {

                /** A map only changes, so it is no way to get one. */
                @Override
                public boolean supportsRecipeTree() {
                    return false;
                }
            }.withNote(Text.translatable("emi.retromcrenewed.map." + work)));
    }

    @SuppressWarnings("unchecked")
    private void addCooking() {
        EmiRecipeCategory smoking = add("minecraft", "smoking", new ItemStack(WorkstationBlocks.smoker));
        EmiRecipeCategory blasting = add("minecraft", "blasting", new ItemStack(WorkstationBlocks.blastFurnace));
        EmiRecipeCategory roasting = add("minecraft", "campfire_cooking", ModernBlocks.getStack("campfire", 1));
        this.registry.addWorkstation(roasting, EmiStack.of(ModernBlocks.getStack("soul_campfire", 1)));
        this.registry.addWorkstation(FUEL, EmiStack.of(new ItemStack(WorkstationBlocks.smoker)));
        this.registry.addWorkstation(FUEL, EmiStack.of(new ItemStack(WorkstationBlocks.blastFurnace)));
        ((Map<ItemStack, ItemStack>) FurnaceRecipes.smelting()
            .getSmeltingList()).forEach((input, result) -> {
                if (input == null || result == null) return;
                if (TileEntityMachineFurnace.makes(FurnaceKind.SMOKER, input, result))
                    cook(smoking, input, result, TileEntityMachineFurnace.COOK_TIME);
                if (TileEntityMachineFurnace.makes(FurnaceKind.BLAST_FURNACE, input, result))
                    cook(blasting, input, result, TileEntityMachineFurnace.COOK_TIME);
                if (result.getItem() instanceof ItemFood) cook(roasting, input, result, CAMPFIRE_TIME);
            });
        this.registry.addRecipeHandler(
            ContainerMachineFurnace.class,
            new StationHandler<ContainerMachineFurnace>(
                1,
                false,
                (container, category) -> container.getKind()
                    == (category == smoking ? FurnaceKind.SMOKER : FurnaceKind.BLAST_FURNACE),
                smoking,
                blasting));
    }

    private void cook(EmiRecipeCategory category, ItemStack input, ItemStack result, int time) {
        boolean isFire = time == CAMPFIRE_TIME;
        this.registry.addRecipe(
            new EmiCookingRecipe(
                new CookingRecipe(
                    EmiStack.ofPotentialTag(input, 1),
                    result,
                    // Campfires give nothing.
                    isFire ? 0
                        : FurnaceRecipes.smelting()
                            .func_151398_b(result),
                    time,
                    CookingRecipe.createId(
                        "retromcrenewed",
                        category.getId()
                            .getResourcePath(),
                        input,
                        result)),
                category,
                2,
                isFire));
    }

    /** One page for all items that fill the composter with the same chance. */
    private void addCompost() {
        EmiRecipeCategory category = add("emi", "composting", new ItemStack(WorkstationBlocks.composter));
        Map<Integer, List<ItemStack>> byChance = new TreeMap<>(Collections.reverseOrder());
        for (ItemStack stack : KnownItems.all()) {
            int percent = Math.round(Compostables.getChance(stack) * 100);
            if (percent > 0) byChance.computeIfAbsent(percent, key -> new ArrayList<>())
                .add(stack);
        }
        byChance.forEach(
            (percent, stacks) -> this.registry.addRecipe(
                new StationEmiRecipe(
                    category,
                    Emi.id("composting", percent),
                    EmiStack.of(new ItemStack(Items.dye, 1, BONE_MEAL)),
                    Emi.any(stacks)) {

                    /** Several items are needed, and never the same number of them. */
                    @Override
                    public boolean supportsRecipeTree() {
                        return false;
                    }
                }.withNote(Text.translatable("emi.retromcrenewed.compost", percent))));
    }

    /** Those that the brewing stand of the game does not know. */
    private void addBrewing() {
        List<ItemStack> bottles = KnownItems.find(stack -> stack.getItem() instanceof ItemPotion);
        bottles.add(new ItemStack(Items.potionitem, 1, AWKWARD_POTION));
        // The creative inventory leaves out potions that have the same effect as another one.
        for (ItemStack lingering : KnownItems.find(stack -> stack.getItem() == PotionItems.lingeringPotion)) {
            ItemStack splash = new ItemStack(Items.potionitem, 1, lingering.getItemDamage());
            splash.setTagCompound(lingering.getTagCompound());
            if (bottles.stream()
                .noneMatch(bottle -> ItemStack.areItemStacksEqual(bottle, splash))) bottles.add(splash);
        }
        for (Item ingredient : Brewing.getIngredients()) {
            ItemStack stack = new ItemStack(ingredient);
            for (int i = 0; i < bottles.size(); i++) {
                ItemStack result = Brewing.brew(bottles.get(i), stack);
                if (result == null) continue;
                this.registry.addRecipe(
                    new EmiBrewingRecipe(
                        EmiStack.of(bottles.get(i)),
                        EmiStack.of(stack),
                        EmiStack.of(result),
                        Emi.id("brewing", stack, describe(bottles.get(i)))));
            }
        }
    }

    /** Our potions differ in their tags. */
    private static String describe(ItemStack potion) {
        String tags = potion.hasTagCompound() ? potion.getTagCompound()
            .toString()
            .replaceAll("[^A-Za-z0-9_]+", "_") : "";
        return potion.getItem() == Items.potionitem ? potion.getItemDamage() + tags
            : "lingering_" + potion.getItemDamage() + tags;
    }

    private void addCrafter() {
        this.registry.addWorkstation(CRAFTING, EmiStack.of(RedstoneBlocks.crafter));
        this.registry
            .addRecipeHandler(ContainerCrafter.class, new StationHandler<ContainerCrafter>(9, false, CRAFTING) {

                /** Its result comes after the inventory. */
                @Override
                @SuppressWarnings("unchecked")
                public List<Slot> getInputSources(ContainerCrafter container) {
                    return container.inventorySlots.subList(0, container.inventorySlots.size() - 1);
                }
            });
    }
}
