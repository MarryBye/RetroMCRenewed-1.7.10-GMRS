package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ListMultimap;
import com.marrybye.retromcrenewed.api.emi.EmiPlugin;
import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiCraftingRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeSorting;
import com.marrybye.retromcrenewed.api.emi.recipe.VanillaEmiRecipeCategories;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiRecipeFiller;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiRecipes;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiStackList;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.ItemList;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.PositionedStack;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.API;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.INEIGuiHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.ItemInfo;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.GuiCraftingRecipe;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.GuiUsageRecipe;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IRecipeHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.RecipeInfo;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.ShapedRecipeHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.ShapelessRecipeHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.TemplateRecipeHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;

/** Tells EMI what the plugins for Not Enough Items know. */
final class NeiPlugin implements EmiPlugin {

    private static final int GRID = 3;
    private static final int SLOT = 18;
    private static final int GRID_X = 25;
    private static final int GRID_Y = 6;

    private EmiRegistry registry;
    /** Plugins with one class for many pages, and the names of these. */
    private final Map<Class<?>, Set<String>> shared = new HashMap<>();
    /** Crafting recipes that EMI has read itself, by what they make. */
    private ListMultimap<Object, EmiCraftingRecipe> known;

    @Override
    public void register(EmiRegistry registry) {
        this.registry = registry;
        this.known = ArrayListMultimap.create();
        for (EmiRecipe recipe : EmiRecipes.getAdded()) if (recipe instanceof EmiCraftingRecipe crafting) this.known.put(
            crafting.getOutputs()
                .get(0)
                .getKey(),
            crafting);
        listItems();
        NeiMods.load();
        NeiPages.clear();
        this.changeItems();
        List<IRecipeHandler> handlers = new ArrayList<>(GuiCraftingRecipe.craftinghandlers);
        Set<Class<?>> classes = new HashSet<>();
        this.shared.clear();
        for (IRecipeHandler handler : handlers)
            if (!classes.add(handler.getClass())) this.shared.put(handler.getClass(), new LinkedHashSet<>());
        for (IRecipeHandler handler : handlers) {
            Set<String> names = this.shared.get(handler.getClass());
            if (names != null) names.addAll(
                NeiPages.create(handler)
                    .getNames());
        }
        for (IRecipeHandler handler : GuiUsageRecipe.usagehandlers)
            if (classes.add(handler.getClass())) handlers.add(handler);
        for (IRecipeHandler handler : handlers) {
            try {
                NeiPage page = NeiPages.create(handler);
                if (!isCrafting(handler) || !this.addCrafting(page)) this.addPage(page);
            } catch (RuntimeException | LinkageError e) {
                LogManager.getLogger("RetroMC Renewed")
                    .error("The recipes of {} are missing in EMI", handler.getClass(), e);
            }
        }
        this.addScreens();
        this.known = null;
    }

    private static void listItems() {
        List<ItemStack> items = new ArrayList<>();
        ListMultimap<Item, ItemStack> byItem = ArrayListMultimap.create();
        for (EmiStack stack : EmiStackList.stacks) {
            ItemStack item = stack.getItemStack();
            if (item == null || item.getItem() == null) continue;
            items.add(item);
            byItem.put(item.getItem(), item);
        }
        ItemList.items = items;
        ItemList.itemMap = byItem;
    }

    private void changeItems() {
        API.aliases.forEach(
            (stack, names) -> {
                for (String name : names) this.registry.addAlias(EmiStack.of(stack), Text.literal(name));
            });
        for (ItemStack stack : ItemInfo.added) this.registry.addEmiStack(EmiStack.of(stack));
        ItemInfo.replaced.forEach((item, stacks) -> {
            EmiStackList.stacks.removeIf(
                stack -> stack.getKey() == EmiStack.of(item)
                    .getKey());
            for (ItemStack stack : stacks) this.registry.addEmiStack(EmiStack.of(stack));
        });
        if (!ItemInfo.hidden.isEmpty()) this.registry.removeEmiStacks(
            stack -> stack.getItemStack() != null && stack.getItemStack()
                .getItem() != null && ItemInfo.isHidden(stack.getItemStack()));
    }

    private void addPage(NeiPage page) {
        List<NeiEmiRecipe> recipes = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        String path = page.handler.getClass()
            .getName()
            .toLowerCase(Locale.ROOT)
            .replace('$', '.');
        if (this.shared.containsKey(page.handler.getClass()) && page.handler instanceof TemplateRecipeHandler template
            && template.getOverlayIdentifier() != null)
            path += "/" + template.getOverlayIdentifier()
                .toLowerCase(Locale.ROOT);
        String place = path;
        // The category wants an icon, which may come from its recipes.
        EmiRecipeCategory[] category = new EmiRecipeCategory[1];
        Set<String> related = this.shared.getOrDefault(page.handler.getClass(), Collections.emptySet());
        page.forEach(related, (handler, number) -> {
            NeiEmiRecipe draft = new NeiEmiRecipe(null, null, page, handler, number);
            String text = draft.describe();
            if (draft.getInputs()
                .isEmpty()
                && draft.getOutputs()
                    .isEmpty()
                || !seen.add(text)) return;
            if (category[0] == null) category[0] = this.createCategory(page, place, draft);
            // Favourites remember recipes by this name, so it only depends on what is in them.
            String id = "/" + place + "/" + Integer.toHexString(text.hashCode()) + "_" + text.length();
            recipes.add(new NeiEmiRecipe(category[0], new ResourceLocation(page.mod, id), page, handler, number));
        });
        if (recipes.isEmpty()) return;
        this.registry.addCategory(category[0]);
        NeiPages.setCategory(page, category[0]);
        for (ItemStack station : page.stations) this.registry.addWorkstation(category[0], EmiStack.of(station));
        for (NeiEmiRecipe recipe : recipes) this.registry.addRecipe(recipe);
        LogManager.getLogger("RetroMC Renewed")
            .info("{} recipes for {} ({})", recipes.size(), page.getName(), place);
    }

    private static boolean isEnglishOnly(String name) {
        return name.matches("[\\x00-\\x7f]*") && !Minecraft.getMinecraft()
            .getLanguageManager()
            .getCurrentLanguage()
            .getLanguageCode()
            .startsWith("en_");
    }

    private EmiRecipeCategory createCategory(NeiPage page, String path, NeiEmiRecipe first) {
        if (page.stations.isEmpty()) page.stations.addAll(Stations.getListed(path));
        if (page.stations.isEmpty() && page.info != null && page.info.getItemStack() != null)
            page.stations.add(page.info.getItemStack());
        ItemStack station = page.stations.isEmpty() ? Stations.find(page.getName(), ItemList.items) : null;
        if (station != null) page.stations.add(station);
        String name = station == null ? page.getName() : station.getDisplayName();
        // Some plugins are only in English, whatever language the player has.
        if (station == null && !page.stations.isEmpty() && isEnglishOnly(name)) name = page.stations.get(0)
            .getDisplayName();
        String title = name;
        EmiStack icon;
        if (page.stations.isEmpty()) {
            icon = first.getOutputs()
                .isEmpty()
                    ? first.getInputs()
                        .get(0)
                        .getEmiStacks()
                        .get(0)
                    : first.getOutputs()
                        .get(0);
        } else icon = EmiStack.of(page.stations.get(0));
        return new EmiRecipeCategory(
            new ResourceLocation(page.mod, path),
            icon,
            icon,
            EmiRecipeSorting.compareOutputThenInput()) {

            @Override
            public Text getName() {
                return Text.literal(title);
            }
        };
    }

    private static boolean isCrafting(IRecipeHandler handler) {
        return handler instanceof ShapedRecipeHandler
            || handler instanceof TemplateRecipeHandler template && "crafting".equals(template.getOverlayIdentifier());
    }

    /** @return whether all of them fit on a crafting table; if not, the plugin shows them itself */
    private boolean addCrafting(NeiPage page) {
        List<EmiCraftingRecipe> recipes = new ArrayList<>();
        boolean[] isLarger = new boolean[1];
        boolean isShapeless = page.handler instanceof ShapelessRecipeHandler || page.handler.getClass()
            .getSimpleName()
            .contains("Shapeless");
        page.forEach(Collections.emptySet(), (handler, number) -> {
            PositionedStack result = handler.getResultStack(number);
            if (result == null || result.item == null) return;
            List<EmiIngredient> grid = new ArrayList<>();
            for (int i = 0; i < GRID * GRID; i++) grid.add(EmiStack.EMPTY);
            for (PositionedStack stack : handler.getIngredientStacks(number)) {
                int x = (stack.relx - GRID_X) / SLOT;
                int y = (stack.rely - GRID_Y) / SLOT;
                // Larger than a crafting table, so it is something else.
                if (x < 0 || y < 0 || x >= GRID || y >= GRID) {
                    isLarger[0] = true;
                    return;
                }
                grid.set(y * GRID + x, NeiEmiRecipe.toIngredient(stack));
            }
            EmiStack output = EmiStack.of(result.item);
            String text = grid + " > " + output;
            EmiCraftingRecipe recipe = new EmiCraftingRecipe(
                grid,
                output,
                new ResourceLocation(
                    page.mod,
                    "/crafting/" + Integer.toHexString(text.hashCode()) + "_" + text.length()),
                isShapeless);
            for (EmiCraftingRecipe other : this.known.get(output.getKey())) if (isSame(recipe, other)) return;
            this.known.put(output.getKey(), recipe);
            recipes.add(recipe);
        });
        if (isLarger[0] && !(page.handler instanceof ShapedRecipeHandler)) return false;
        for (EmiCraftingRecipe recipe : recipes) this.registry.addRecipe(recipe);
        NeiPages.setCategory(page, VanillaEmiRecipeCategories.CRAFTING);
        LogManager.getLogger("RetroMC Renewed")
            .info("{} crafting recipes of {}", recipes.size(), page.handler.getClass());
        return true;
    }

    /** Whether both make the same out of the same, wherever it lies. */
    static boolean isSame(EmiRecipe first, EmiRecipe second) {
        if (!first.getOutputs()
            .equals(second.getOutputs())) return false;
        List<EmiIngredient> left = new ArrayList<>(second.getInputs());
        left.removeIf(EmiIngredient::isEmpty);
        for (EmiIngredient input : first.getInputs()) {
            if (input.isEmpty()) continue;
            EmiIngredient same = null;
            for (EmiIngredient other : left) if (other.getEmiStacks()
                .stream()
                .anyMatch(input.getEmiStacks()::contains)) {
                    same = other;
                    break;
                }
            if (same == null) return false;
            left.remove(same);
        }
        return left.isEmpty();
    }

    private void addScreens() {
        for (Map.Entry<Class<? extends GuiContainer>, Set<RecipeTransferRect>> entry : RecipeTransferRectHandler.guiMap
            .entrySet()) {
            int[] offset = RecipeInfo.getOffset(entry.getKey());
            for (RecipeTransferRect rect : entry.getValue()) {
                EmiRecipeCategory category = NeiPages.getCategory(rect.outputId);
                if (category != null) this.registry.addRecipeArea(
                    entry.getKey(),
                    new Bounds(rect.rect.x + offset[0], rect.rect.y + offset[1], rect.rect.width, rect.rect.height),
                    category);
            }
        }
        EmiRecipeFiller.extraHandlers = NeiFilling::find;
        if (API.guiHandlers.isEmpty()) return;
        this.registry.addGenericDragDropHandler(NeiPlugin::drop);
        this.registry.addGenericExclusionArea(NeiCoveredArea::find);
    }

    private static boolean drop(GuiScreen screen, EmiIngredient ingredient, int x, int y) {
        ItemStack stack = ingredient.getEmiStacks()
            .get(0)
            .getItemStack();
        if (!(screen instanceof GuiContainer window) || stack == null) return false;
        for (INEIGuiHandler handler : API.guiHandlers)
            if (handler.handleDragNDrop(window, x, y, stack.copy(), 0)) return true;
        return false;
    }
}
