package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.ItemList;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.ICraftingHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IRecipeHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IUsageHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.TemplateRecipeHandler;

/** One kind of recipes of another mod. */
final class NeiPage {

    /** The parent that answers for recipes, and the mod it is from. */
    final IRecipeHandler handler;
    final String mod;
    final List<ItemStack> stations = new ArrayList<>();
    private long lastTick;

    NeiPage(IRecipeHandler handler, String mod) {
        this.handler = handler;
        this.mod = mod.toLowerCase(Locale.ROOT)
            .replace(' ', '_');
    }

    /** The names under which other pages and screens lead to this one. */
    List<String> getNames() {
        List<String> names = new ArrayList<>();
        if (!(this.handler instanceof TemplateRecipeHandler template)) return names;
        for (TemplateRecipeHandler.RecipeTransferRect rect : template.transferRects)
            if (rect.outputId != null && !names.contains(rect.outputId)) names.add(rect.outputId);
        String overlay = template.getOverlayIdentifier();
        if (overlay != null && !names.contains(overlay)) names.add(overlay);
        return names;
    }

    String getName() {
        String name = this.handler.getRecipeName();
        return name == null || name.trim()
            .isEmpty() ? this.handler.getClass()
                .getSimpleName() : name.trim();
    }

    /**
     * Gives every recipe. A page is made to answer what makes one item. Most of them also know a name for all of their
     * recipes, which is the one that the arrow in the picture leads to; the others are asked for every item.
     */
    void forEach(BiConsumer<IRecipeHandler, Integer> recipes) {
        int found = 0;
        for (String name : this.getNames()) found += give(this.ask(false, name), recipes);
        for (int i = 0; i < 2 && found == 0; i++)
            for (ItemStack stack : ItemList.items) found += give(this.ask(i == 1, "item", stack.copy()), recipes);
    }

    private IRecipeHandler ask(boolean uses, String id, Object... arguments) {
        try {
            if (!uses && this.handler instanceof ICraftingHandler crafting)
                return crafting.getRecipeHandler(id, arguments);
            if (uses && this.handler instanceof IUsageHandler usage) return usage.getUsageHandler(id, arguments);
        } catch (RuntimeException | LinkageError e) {
            // Many expect an item whatever they are asked for.
            LogManager.getLogger("RetroMC Renewed")
                .debug("{} does not know {}", this.handler.getClass(), id, e);
        }
        return null;
    }

    private static int give(IRecipeHandler answer, BiConsumer<IRecipeHandler, Integer> recipes) {
        int count = answer == null ? 0 : answer.numRecipes();
        for (int i = 0; i < count; i++) recipes.accept(answer, i);
        return count;
    }

    /** What moves in the pictures counts the ticks of the screen. */
    void update(IRecipeHandler answer) {
        long tick = Minecraft.getSystemTime() / 50;
        if (tick == this.lastTick) return;
        this.lastTick = tick;
        answer.onUpdate();
    }
}
