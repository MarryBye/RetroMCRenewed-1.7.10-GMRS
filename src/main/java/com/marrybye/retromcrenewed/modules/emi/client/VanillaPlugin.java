package com.marrybye.retromcrenewed.modules.emi.client;

import static com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories.ANVIL_REPAIRING;
import static com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories.BREWING;
import static com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories.CRAFTING;
import static com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories.FUEL;
import static com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories.INFO;
import static com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories.SMELTING;
import static com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories.WORLD_INTERACTION;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiRepair;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.RecipeFireworks;
import net.minecraft.item.crafting.RecipesArmorDyes;
import net.minecraft.item.crafting.RecipesMapCloning;
import net.minecraft.item.crafting.RecipesMapExtending;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.marrybye.retromcrenewed.api.emi.EmiInitRegistry;
import com.marrybye.retromcrenewed.api.emi.EmiPlugin;
import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiCraftingRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeSorting;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiWorldInteractionRecipe;
import com.marrybye.retromcrenewed.api.emi.render.EmiRenderable;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.item.ItemStacks;
import com.marrybye.retromcrenewed.api.emi.shim.recipe.CookingRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.ItemKey;
import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.TagKey;
import com.marrybye.retromcrenewed.api.emi.stack.Comparison;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiRegistryAdapter;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.FluidEmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.ItemEmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.ListEmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.TagEmiIngredient;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.api.emi.widget.GeneratedSlotWidget;
import com.marrybye.retromcrenewed.common.recipe.SmeltingRecipes;
import com.marrybye.retromcrenewed.mixins.early.emi.ItemToolAccessor;
import com.marrybye.retromcrenewed.mixins.early.emi.client.GuiContainerAccessor;
import com.marrybye.retromcrenewed.modules.emi.client.config.FluidUnit;
import com.marrybye.retromcrenewed.modules.emi.client.handler.CookingRecipeHandler;
import com.marrybye.retromcrenewed.modules.emi.client.handler.CraftingRecipeHandler;
import com.marrybye.retromcrenewed.modules.emi.client.handler.InventoryRecipeHandler;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiAgnos;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.EmiAnvilRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.EmiCookingRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.EmiFuelRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.EmiReadRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.EmiShapedRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.EmiShapelessRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.EmiTagRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.forge.EmiShapedOreRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.forge.EmiShapelessOreRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.special.EmiAnvilEnchantRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.special.EmiAnvilRepairItemRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.special.EmiArmorDyeRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.special.EmiFireworkRocketRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.special.EmiFireworkStarFadeRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.special.EmiFireworkStarRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.special.EmiMapCloningRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.recipe.special.EmiRepairItemRecipe;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiTags;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiLog;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiReloadLog;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiTagKey;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.ProxyRecipeManager;
import com.marrybye.retromcrenewed.modules.emi.client.stack.serializer.FluidEmiStackSerializer;
import com.marrybye.retromcrenewed.modules.emi.client.stack.serializer.ItemEmiStackSerializer;
import com.marrybye.retromcrenewed.modules.emi.client.stack.serializer.ListEmiIngredientSerializer;
import com.marrybye.retromcrenewed.modules.emi.client.stack.serializer.TagEmiIngredientSerializer;

public class VanillaPlugin implements EmiPlugin {

    public static EmiRecipeCategory TAG = new EmiRecipeCategory(
        EmiPort.id("emi:tag"),
        EmiStack.of(Items.name_tag),
        simplifiedRenderer(240, 208),
        EmiRecipeSorting.none());

    public static EmiRecipeCategory INGREDIENT = new EmiRecipeCategory(
        EmiPort.id("emi:ingredient"),
        EmiStack.of(Items.compass),
        simplifiedRenderer(240, 208));
    public static EmiRecipeCategory RESOLUTION = new EmiRecipeCategory(
        EmiPort.id("emi:resolution"),
        EmiStack.of(Items.compass),
        simplifiedRenderer(240, 208));

    static {
        CRAFTING = new EmiRecipeCategory(
            EmiPort.id("minecraft:crafting"),
            EmiStack.of(Blocks.crafting_table),
            simplifiedRenderer(240, 240),
            EmiRecipeSorting.compareOutputThenInput());
        SMELTING = new EmiRecipeCategory(
            EmiPort.id("minecraft:smelting"),
            EmiStack.of(Blocks.furnace),
            simplifiedRenderer(224, 240),
            EmiRecipeSorting.compareOutputThenInput());
        ANVIL_REPAIRING = new EmiRecipeCategory(
            EmiPort.id("emi:anvil_repairing"),
            EmiStack.of(Blocks.anvil),
            simplifiedRenderer(240, 224),
            EmiRecipeSorting.none());
        BREWING = new EmiRecipeCategory(
            EmiPort.id("minecraft:brewing"),
            EmiStack.of(Items.brewing_stand),
            simplifiedRenderer(224, 224),
            EmiRecipeSorting.none());
        WORLD_INTERACTION = new EmiRecipeCategory(
            EmiPort.id("emi:world_interaction"),
            EmiStack.of(Blocks.grass),
            simplifiedRenderer(208, 224),
            EmiRecipeSorting.none());
        EmiRenderable flame = (matrices, x, y, delta) -> {
            EmiTexture.FULL_FLAME.render(matrices, x + 1, y + 1, delta);
        };
        FUEL = new EmiRecipeCategory(EmiPort.id("emi:fuel"), flame, flame, EmiRecipeSorting.compareInputThenOutput());
        INFO = new EmiRecipeCategory(
            EmiPort.id("emi:info"),
            EmiStack.of(Items.writable_book),
            simplifiedRenderer(208, 224),
            EmiRecipeSorting.none());
    }

    @Override
    public void initialize(EmiInitRegistry registry) {
        registry.addIngredientSerializer(ItemEmiStack.class, new ItemEmiStackSerializer());
        registry.addIngredientSerializer(FluidEmiStack.class, new FluidEmiStackSerializer());
        registry.addIngredientSerializer(TagEmiIngredient.class, new TagEmiIngredientSerializer());
        registry.addIngredientSerializer(ListEmiIngredient.class, new ListEmiIngredientSerializer());

        registry.addRegistryAdapter(
            EmiRegistryAdapter.simple(
                ItemKey.class,
                TagKey.Type.ITEM,
                (key, nbt, amount) -> EmiStack.of(key.item(), nbt, amount, key.meta())));
        registry.addRegistryAdapter(EmiRegistryAdapter.simple(Fluid.class, TagKey.Type.FLUID, EmiStack::of));
    }

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(CRAFTING);
        registry.addCategory(SMELTING);
        registry.addCategory(ANVIL_REPAIRING);
        registry.addCategory(BREWING);
        registry.addCategory(WORLD_INTERACTION);
        registry.addCategory(FUEL);
        registry.addCategory(INFO);
        registry.addCategory(TAG);
        registry.addCategory(INGREDIENT);
        registry.addCategory(RESOLUTION);

        registry.addWorkstation(CRAFTING, EmiStack.of(Blocks.crafting_table));
        registry.addWorkstation(SMELTING, EmiStack.of(Blocks.furnace));
        registry.addWorkstation(ANVIL_REPAIRING, EmiStack.of(Blocks.anvil));
        registry.addWorkstation(ANVIL_REPAIRING, EmiStack.of(new ItemStack(Blocks.anvil, 1, 1)));
        registry.addWorkstation(ANVIL_REPAIRING, EmiStack.of(new ItemStack(Blocks.anvil, 1, 2)));
        registry.addWorkstation(BREWING, EmiStack.of(Items.brewing_stand));

        registry.addRecipeHandler(ContainerPlayer.class, new InventoryRecipeHandler());
        registry.addRecipeHandler(ContainerWorkbench.class, new CraftingRecipeHandler());
        registry.addRecipeHandler(ContainerFurnace.class, new CookingRecipeHandler<>(SMELTING));

        registry.addRecipeArea(GuiCrafting.class, new Bounds(90, 35, 22, 15), CRAFTING);
        registry.addRecipeArea(GuiFurnace.class, new Bounds(79, 34, 24, 17), SMELTING);
        registry.addRecipeArea(GuiFurnace.class, new Bounds(56, 36, 14, 14), FUEL);
        registry.addRecipeArea(GuiBrewingStand.class, new Bounds(97, 16, 9, 28), BREWING);
        registry.addRecipeArea(GuiRepair.class, new Bounds(102, 48, 22, 15), ANVIL_REPAIRING);

        registry.addExclusionArea(GuiContainerCreative.class, (screen, consumer) -> {
            int left = ((GuiContainerAccessor) screen).getGuiLeft();
            int top = ((GuiContainerAccessor) screen).getGuiTop();
            int width = ((GuiContainerAccessor) screen).getXSize();
            int bottom = top + ((GuiContainerAccessor) screen).getYSize();
            consumer.accept(new Bounds(left, top - 28, width, 28));
            consumer.accept(new Bounds(left, bottom, width, 28));
        });

        // Those without an effect, like water and the awkward potion, only differ in their number.
        Comparison potionComparison = Comparison.of((a, b) -> {
            int first = a.getItemStack()
                .getItemDamage();
            int second = b.getItemStack()
                .getItemDamage();
            if (first == second && Objects.equals(a.getNbt(), b.getNbt())) return true;
            return ItemPotion.isSplash(first) == ItemPotion.isSplash(second) && !RetroEMI.getEffects(a)
                .isEmpty()
                && RetroEMI.getEffects(a)
                    .equals(RetroEMI.getEffects(b));
        });

        registry.setDefaultComparison(Items.potionitem, potionComparison);
        registry.setDefaultComparison(Items.enchanted_book, EmiPort.compareStrict());

        Set<Item> hiddenItems = Immutable.setOf();

        List<Item> dyeableItems = RetroEMI.getAllItems()
            .stream()
            .filter(i -> i instanceof ItemArmor armor && armor.getArmorMaterial() == ItemArmor.ArmorMaterial.CLOTH)
            .collect(Collectors.toList());

        for (Item i : EmiRepairItemRecipe.TOOLS) {
            if (!hiddenItems.contains(i)) {
                addRecipeSafe(
                    registry,
                    () -> new EmiRepairItemRecipe(i, synthetic("crafting/repairing", EmiUtil.subId(i))));
            }
        }

        for (IRecipe recipe : (List<IRecipe>) registry.getRecipeManager()
            .getRecipeList()) {
            if (recipe instanceof RecipesMapExtending map) {
                EmiStack paper = EmiStack.of(Items.paper);
                addRecipeSafe(
                    registry,
                    () -> new EmiCraftingRecipe(
                        Immutable
                            .listOf(paper, paper, paper, paper, EmiStack.of(Items.map), paper, paper, paper, paper),
                        EmiStack.of(Items.filled_map),
                        new ResourceLocation("minecraft", "map_extending"),
                        false),
                    recipe);
            } else if (recipe instanceof ShapedRecipes shaped) {
                if (shaped.recipeWidth <= 3 && shaped.recipeHeight <= 3) {
                    addRecipeSafe(registry, () -> new EmiShapedRecipe(shaped), recipe);
                }
            } else if (recipe instanceof ShapelessRecipes shapeless && shapeless.getRecipeSize() <= 9) {
                addRecipeSafe(registry, () -> new EmiShapelessRecipe(shapeless), shapeless);
            } else if (recipe instanceof ShapedOreRecipe shaped) {
                int width = EmiShapedOreRecipe.getWidth(shaped);
                if (width <= 3 && shaped.getRecipeSize() / width <= 3) {
                    addRecipeSafe(registry, () -> new EmiShapedOreRecipe(shaped));
                }
            } else if (recipe instanceof ShapelessOreRecipe shapeless && recipe.getRecipeSize() <= 9) {
                addRecipeSafe(registry, () -> new EmiShapelessOreRecipe(shapeless));
            } else if (recipe.getClass() == RecipesArmorDyes.class) {
                for (Item i : dyeableItems) {
                    if (!hiddenItems.contains(i)) {
                        addRecipeSafe(
                            registry,
                            () -> new EmiArmorDyeRecipe(i, synthetic("crafting/dying", EmiUtil.subId(i))),
                            recipe);
                    }
                }
            } else if (recipe instanceof RecipeFireworks star) {
                addRecipeSafe(
                    registry,
                    () -> new EmiFireworkStarRecipe(EmiPort.id("minecraft", "firework_star")),
                    recipe);
                addRecipeSafe(
                    registry,
                    () -> new EmiFireworkStarFadeRecipe(synthetic("crafting/firework_star_fade", "firework_star_fade")),
                    recipe);
                addRecipeSafe(
                    registry,
                    () -> new EmiFireworkRocketRecipe(synthetic("crafting/firework_rocket", "firework_rocket")),
                    recipe);
            } else if (recipe instanceof RecipesMapCloning map) {
                addRecipeSafe(registry, () -> new EmiMapCloningRecipe(EmiPort.id("minecraft", "map_cloning")), recipe);
            } else {
                EmiCraftingRecipe read = EmiReadRecipe.read(recipe, Minecraft.getMinecraft().theWorld);
                if (read != null) registry.addRecipe(read);
            }
        }

        // Smelting recipes are compressed so things like charcoal don't get split, and they are missing tag support
        // like fuel recipes

        for (Map.Entry<ItemStack, ItemStack> recipe : SmeltingRecipes.getAll()
            .entrySet()) {
            ItemStack in = recipe.getKey();
            ItemStack out = recipe.getValue();
            float xp = FurnaceRecipes.smelting()
                .func_151398_b(out);
            addRecipeSafe(
                registry,
                () -> new EmiCookingRecipe(
                    new CookingRecipe(in, EmiStack.ofPotentialTag(in, 1), out, xp),
                    SMELTING,
                    1,
                    false));
        }

        safely("repair", () -> addRepair(registry, hiddenItems));
        safely("brewing", () -> EmiAgnos.addBrewingRecipes(registry));
        safely("world interaction", () -> addWorldInteraction(registry, hiddenItems, dyeableItems));
        safely("fuel", () -> addFuel(registry, hiddenItems));

        for (EmiTagKey<?> key : EmiTags.TAGS) {
            if (new TagEmiIngredient(key.raw(), 1).getEmiStacks()
                .size() > 1) {
                addRecipeSafe(registry, () -> new EmiTagRecipe(key.raw()));
            }
        }
    }

    private static void addRepair(EmiRegistry registry, Set<Item> hiddenItems) {
        List<Enchantment> targetedEnchantments = Lists.newArrayList();
        List<Enchantment> universalEnchantments = Lists.newArrayList();
        for (Enchantment enchantment : EmiPort.getEnchantmentRegistry()) {
            if (enchantment == null) continue;
            try {
                if (enchantment.canApply(new ItemStack(Blocks.air))) {
                    universalEnchantments.add(enchantment);
                    continue;
                }
            } catch (Throwable t) {}
            targetedEnchantments.add(enchantment);
            for (int i = 1; i <= enchantment.getMaxLevel(); i++) {
                registry.addEmiStack(
                    EmiStack.of(Items.enchanted_book.getEnchantedItemStack(new EnchantmentData(enchantment, i))));
            }
        }
        for (Item i : RetroEMI.getAllItems()) {
            if (hiddenItems.contains(i)) {
                continue;
            }
            try {
                if (i.getMaxDamage() > 0) {
                    if (i instanceof ItemArmor ai && ai.getArmorMaterial() != null
                        && ai.getArmorMaterial()
                            .func_151685_b() != null
                        && !ItemStacks.isEmpty(
                            ai.getArmorMaterial()
                                .func_151685_b())) {
                        ResourceLocation id = synthetic(
                            "anvil/repairing/material",
                            EmiUtil.subId(i) + "/"
                                + EmiUtil.subId(
                                    ai.getArmorMaterial()
                                        .func_151685_b()));
                        addRecipeSafe(
                            registry,
                            () -> new EmiAnvilRecipe(
                                EmiStack.of(i),
                                EmiStack.of(
                                    ai.getArmorMaterial()
                                        .func_151685_b()),
                                id));
                    } else if (i instanceof ItemToolAccessor ti && ti.getToolMaterial() != null) {
                        try {
                            ItemStack repair = ti.getToolMaterial()
                                .getRepairItemStack();
                            if (repair != null && !ItemStacks.isEmpty(repair)) {
                                ResourceLocation id = synthetic(
                                    "anvil/repairing/material",
                                    EmiUtil.subId(i) + "/" + EmiUtil.subId(repair.getItem()));
                                addRecipeSafe(
                                    registry,
                                    () -> new EmiAnvilRecipe(EmiStack.of(i), EmiStack.of(repair), id));
                            }
                        } catch (Throwable t) {}
                    }
                }
                if (i.isDamageable()) {
                    addRecipeSafe(
                        registry,
                        () -> new EmiAnvilRepairItemRecipe(i, synthetic("anvil/repairing/tool", EmiUtil.subId(i))));
                }
            } catch (Throwable t) {
                EmiLog.error("Exception thrown registering repair recipes", t);
            }
            try {
                ItemStack defaultStack = new ItemStack(i);
                int acceptableEnchantments = 0;
                Consumer<Enchantment> consumer = e -> {
                    int max = e.getMaxLevel();
                    addRecipeSafe(
                        registry,
                        () -> new EmiAnvilEnchantRecipe(
                            i,
                            e,
                            max,
                            synthetic("anvil/enchanting", EmiUtil.subId(i) + "/" + e.getName() + "/" + max)));
                };
                for (Enchantment e : targetedEnchantments) {
                    if (e.canApply(defaultStack) && EmiAgnos.isEnchantable(defaultStack, e)) {
                        consumer.accept(e);
                        acceptableEnchantments++;
                    }
                }
                if (acceptableEnchantments > 0) {
                    for (Enchantment e : universalEnchantments) {
                        if (e.canApply(defaultStack)) {
                            consumer.accept(e);
                            acceptableEnchantments++;
                        }
                    }
                }
            } catch (Throwable t) {
                EmiReloadLog.warn("Exception thrown registering enchantment recipes", t);
            }
        }
        List<ItemStack> stacks = new ArrayList<>();
        Blocks.double_plant.getSubBlocks(Item.getItemFromBlock(Blocks.double_plant), CreativeTabs.tabAllSearch, stacks);
        for (ItemStack stack : stacks) {
            if (stack.getItemDamage() != 2 && stack.getItemDamage() != 3) {
                addRecipeSafe(
                    registry,
                    () -> basicWorld(
                        EmiStack.of(stack)
                            .setRemainder(EmiStack.of(stack)),
                        EmiStack.of(Items.dye, 1, 15),
                        EmiStack.of(stack),
                        synthetic("world/flower_duping", EmiUtil.subId(stack)),
                        false));
            }
        }
    }

    private static void addWorldInteraction(EmiRegistry registry, Set<Item> hiddenItems, List<Item> dyeableItems) {

        EmiIngredient hoes = damagedTool(findIngredientByClass(ItemHoe.class, EmiStack.of(Items.iron_hoe)), 1);
        Map<ItemStack, EmiStack> tillingActions = Immutable.mapOf(
            new ItemStack(Blocks.dirt),
            EmiStack.of(Blocks.farmland),
            new ItemStack(Blocks.grass),
            EmiStack.of(Blocks.farmland),
            new ItemStack(Blocks.dirt, 1, 1),
            EmiStack.of(Blocks.dirt));
        for (Map.Entry<ItemStack, EmiStack> entry : tillingActions.entrySet()) {
            ItemStack i = entry.getKey();
            EmiStack o = entry.getValue();
            ResourceLocation id = synthetic("world/tilling", EmiUtil.subId(i));
            addRecipeSafe(registry, () -> basicWorld(EmiStack.of(i), hoes, o, id));
        }

        for (Item i : dyeableItems) {
            if (hiddenItems.contains(i)) {
                continue;
            }
            EmiStack cauldron = EmiStack.of(Items.cauldron);
            EmiStack waterThird = EmiStack.of(FluidRegistry.WATER, FluidUnit.BOTTLE);
            int uniq = EmiUtil.RANDOM.nextInt();
            addRecipeSafe(
                registry,
                () -> EmiWorldInteractionRecipe.builder()
                    .id(synthetic("world/cauldron_washing", EmiUtil.subId(i)))
                    .leftInput(EmiStack.EMPTY, s -> new GeneratedSlotWidget(r -> {
                        ItemStack stack = new ItemStack(i);
                        ((ItemArmor) i).func_82813_b(stack, r.nextInt(0xFFFFFF + 1));
                        return EmiStack.of(stack);
                    },
                        uniq,
                        s.getBounds()
                            .x(),
                        s.getBounds()
                            .y()))
                    .rightInput(cauldron, true)
                    .rightInput(waterThird, false)
                    .output(EmiStack.of(i))
                    .supportsRecipeTree(false)
                    .build());
        }

        EmiStack water = EmiStack.of(FluidRegistry.WATER, FluidUnit.BUCKET);
        EmiStack lava = EmiStack.of(FluidRegistry.LAVA, FluidUnit.BUCKET);
        EmiStack waterCatalyst = water.copy()
            .setRemainder(water);
        EmiStack lavaCatalyst = lava.copy()
            .setRemainder(lava);

        addRecipeSafe(
            registry,
            () -> EmiWorldInteractionRecipe.builder()
                .id(synthetic("world/fluid_spring", "minecraft/water"))
                .leftInput(waterCatalyst)
                .rightInput(waterCatalyst, false)
                .output(EmiStack.of(FluidRegistry.WATER, FluidUnit.BUCKET))
                .build());
        addRecipeSafe(
            registry,
            () -> EmiWorldInteractionRecipe.builder()
                .id(synthetic("world/fluid_interaction", "minecraft/cobblestone"))
                .leftInput(waterCatalyst)
                .rightInput(lavaCatalyst, false)
                .output(EmiStack.of(Blocks.cobblestone))
                .build());
        addRecipeSafe(
            registry,
            () -> EmiWorldInteractionRecipe.builder()
                .id(synthetic("world/fluid_interaction", "minecraft/stone"))
                .leftInput(waterCatalyst)
                .rightInput(lavaCatalyst, false)
                .output(EmiStack.of(Blocks.stone))
                .build());
        addRecipeSafe(
            registry,
            () -> EmiWorldInteractionRecipe.builder()
                .id(synthetic("world/fluid_interaction", "minecraft/obsidian"))
                .leftInput(lava)
                .rightInput(waterCatalyst, false)
                .output(EmiStack.of(Blocks.obsidian))
                .build());

        EmiPort.getFluidRegistry()
            .entrySet()
            .forEach(entry -> {
                Fluid fluid = entry.getValue();
                Item bucket = Arrays.stream(FluidContainerRegistry.getRegisteredFluidContainerData())
                    .filter(
                        data -> data.fluid.getFluid() == fluid && data.emptyContainer != null
                            && data.emptyContainer.getItem() == Items.bucket)
                    .findFirst()
                    .map(data -> data.filledContainer.getItem())
                    .orElse(null);
                if (fluid.getStillIcon() != null && !fluid.isGaseous()
                    && bucket != null
                    && fluid.canBePlacedInWorld()) {
                    addRecipeSafe(
                        registry,
                        () -> basicWorld(
                            EmiStack.of(Items.bucket),
                            EmiStack.of(fluid, FluidUnit.BUCKET),
                            EmiStack.of(bucket),
                            synthetic("emi", "bucket_filling/" + EmiUtil.subId(fluid)),
                            false));
                }
            });

        addRecipeSafe(
            registry,
            () -> basicWorld(
                EmiStack.of(Items.glass_bottle),
                water,
                EmiStack.of(Items.potionitem),
                synthetic("world/unique", "minecraft/water_bottle")));
    }

    private static EmiIngredient damagedTool(EmiIngredient tool, int damage) {
        for (EmiStack stack : tool.getEmiStacks()) {
            ItemStack is = stack.getItemStack()
                .copy();
            is.setItemDamage(damage);
            stack.setRemainder(EmiStack.of(is));
        }
        return tool;
    }

    private static EmiIngredient getPreferredTag(List<String> candidates, EmiIngredient fallback) {
        for (String id : candidates) {
            EmiIngredient potential = EmiIngredient.of(TagKey.of(ItemKey.class, EmiPort.id(id)));
            if (!potential.isEmpty()) {
                return potential;
            }
        }
        return fallback;
    }

    private static EmiIngredient findIngredientByClass(Class<?> clazz, EmiIngredient fallback) {
        EmiIngredient ingredient = EmiIngredient.of(
            RetroEMI.getAllItems()
                .stream()
                .filter(i -> clazz.isAssignableFrom(i.getClass()))
                .map(EmiStack::of)
                .collect(Collectors.toList()));
        if (!ingredient.isEmpty()) {
            return ingredient;
        }
        return fallback;
    }

    private static void addFuel(EmiRegistry registry, Set<Item> hiddenItems) {
        Map<ItemKey, Integer> fuelMap = EmiAgnos.getFuelMap();
        compressRecipesToTags(
            fuelMap.keySet()
                .stream()
                .collect(Collectors.toSet()),
            (a, b) -> { return Integer.compare(fuelMap.get(a), fuelMap.get(b)); },
            tag -> {
                EmiIngredient stack = EmiIngredient.of(tag.raw());
                Item item = stack.getEmiStacks()
                    .get(0)
                    .getItemStack()
                    .getItem();
                int time = fuelMap.get(
                    ItemKey.of(
                        stack.getEmiStacks()
                            .get(0)
                            .getItemStack()));
                registry.addRecipe(new EmiFuelRecipe(stack, time, synthetic("fuel/tag", EmiUtil.subId(tag.id()))));
            },
            item -> {
                if (!hiddenItems.contains(item.item())) {
                    int time = fuelMap.get(item);
                    registry.addRecipe(
                        new EmiFuelRecipe(
                            EmiStack.of(item.toStack()),
                            time,
                            synthetic("fuel/item", EmiUtil.subId(item.toStack()))));
                }
            });
    }

    private static void compressRecipesToTags(Set<ItemKey> stacks, Comparator<ItemKey> comparator,
        Consumer<EmiTagKey<ItemKey>> tagConsumer, Consumer<ItemKey> itemConsumer) {
        Set<ItemKey> handled = Sets.newHashSet();
        outer: for (EmiTagKey<ItemKey> key : (List<EmiTagKey<ItemKey>>) (List<?>) EmiTags.getTags(TagKey.Type.ITEM)) {
            List<ItemKey> items = key.getAll();
            if (items.size() < 2) {
                continue;
            }
            ItemKey base = items.get(0);
            if (!stacks.contains(base)) {
                continue;
            }
            for (int i = 1; i < items.size(); i++) {
                ItemKey item = items.get(i);
                if (!stacks.contains(item) || comparator.compare(base, item) != 0) {
                    continue outer;
                }
            }
            if (handled.containsAll(items)) {
                continue;
            }
            handled.addAll(items);
            tagConsumer.accept(key);
        }
        for (ItemKey item : stacks) {
            if (handled.contains(item)) {
                continue;
            }
            itemConsumer.accept(item);
        }
    }

    private static ResourceLocation synthetic(String type, String name) {
        return EmiPort.id("emi", "/" + type + "/" + name);
    }

    private static void safely(String name, Runnable runnable) {
        try {
            runnable.run();
        } catch (Throwable t) {
            EmiReloadLog.warn("Exception thrown when reloading " + name + " step in vanilla EMI plugin", t);
        }
    }

    private static void addRecipeSafe(EmiRegistry registry, Supplier<EmiRecipe> supplier) {
        try {
            registry.addRecipe(supplier.get());
        } catch (Throwable e) {
            EmiReloadLog.warn("Exception thrown when parsing EMI recipe (no ID available)", e);
        }
    }

    private static void addRecipeSafe(EmiRegistry registry, Supplier<EmiRecipe> supplier, IRecipe recipe) {
        try {
            registry.addRecipe(supplier.get());
        } catch (Throwable e) {
            EmiReloadLog.warn("Exception thrown when parsing vanilla recipe " + ProxyRecipeManager.getId(recipe), e);
        }
    }

    private static EmiRenderable simplifiedRenderer(int u, int v) {
        return (raw, x, y, delta) -> {
            EmiDrawContext context = EmiDrawContext.wrap(raw);
            context.drawTexture(EmiRenderHelper.WIDGETS, x, y, u, v, 16, 16);
        };
    }

    private static void addConcreteRecipe(EmiRegistry registry, ItemStack powder, EmiStack water, ItemStack result) {
        addRecipeSafe(
            registry,
            () -> basicWorld(
                EmiStack.of(powder),
                water,
                EmiStack.of(result),
                synthetic("world/concrete", EmiUtil.subId(result))));
    }

    private static EmiRecipe basicWorld(EmiIngredient left, EmiIngredient right, EmiStack output, ResourceLocation id) {
        return basicWorld(left, right, output, id, true);
    }

    private static EmiRecipe basicWorld(EmiIngredient left, EmiIngredient right, EmiStack output, ResourceLocation id,
        boolean catalyst) {
        return EmiWorldInteractionRecipe.builder()
            .id(id)
            .leftInput(left)
            .rightInput(right, catalyst)
            .output(output)
            .build();
    }
}
