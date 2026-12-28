package com.marrybye.retromcrenewed.modules.neiplugins.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiCraftingRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiPlayerInventory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.handler.EmiCraftContext;
import com.marrybye.retromcrenewed.api.emi.recipe.handler.EmiRecipeHandler;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.OffsetPositioner;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IOverlayHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.api.IStackPositioner;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.DefaultOverlayHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.IRecipeHandler;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.RecipeInfo;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.recipe.ShapedRecipeHandler;

/** Puts ingredients into screens of other mods in the way that these mods have registered. */
final class NeiFilling implements EmiRecipeHandler<Container> {

    /** A crafting recipe of EMI for mods that expect one of Not Enough Items. */
    private static final class Crafting extends ShapedRecipeHandler {

        private Crafting(EmiCraftingRecipe recipe) {
            List<EmiIngredient> inputs = recipe.getInputs();
            Object[] items = new Object[9];
            for (int i = 0; i < Math.min(items.length, inputs.size()); i++) {
                List<ItemStack> kinds = new ArrayList<>();
                for (EmiStack stack : inputs.get(i)
                    .getEmiStacks())
                    if (stack.getItemStack() != null && stack.getItemStack()
                        .getItem() != null) kinds.add(stack.getItemStack());
                if (!kinds.isEmpty()) items[i] = kinds;
            }
            this.arecipes.add(
                new CachedShapedRecipe(
                    3,
                    3,
                    items,
                    recipe.getOutputs()
                        .get(0)
                        .getItemStack()));
        }
    }

    private final IOverlayHandler filler;
    private final IRecipeHandler handler;
    private final int number;

    private NeiFilling(IOverlayHandler filler, IRecipeHandler handler, int number) {
        this.filler = filler;
        this.handler = handler;
        this.number = number;
    }

    /** Null if no mod has said how. */
    static EmiRecipeHandler<?> find(Container container, EmiRecipe recipe) {
        GuiContainer screen = EmiApi.getHandledScreen();
        if (screen == null) return null;
        if (recipe instanceof NeiEmiRecipe nei) {
            for (String name : nei.page.getNames()) {
                IOverlayHandler filler = find(screen, name);
                if (filler != null) return new NeiFilling(filler, nei.handler, nei.number);
            }
            return null;
        }
        if (!(recipe instanceof EmiCraftingRecipe crafting)) return null;
        IOverlayHandler filler = find(screen, "crafting");
        if (filler == null && crafting.canFit(2, 2)) filler = find(screen, "crafting2x2");
        return filler == null ? null : new NeiFilling(filler, new Crafting(crafting), 0);
    }

    private static IOverlayHandler find(GuiContainer screen, String name) {
        IOverlayHandler filler = RecipeInfo.getOverlayHandler(screen, name);
        if (filler != null) return filler;
        IStackPositioner positioner = RecipeInfo.getStackPositioner(screen, name);
        return positioner instanceof OffsetPositioner offset ? new DefaultOverlayHandler(offset.offsetx, offset.offsety)
            : null;
    }

    @Override
    public EmiPlayerInventory getInventory(GuiContainer screen) {
        List<EmiStack> stacks = new ArrayList<>();
        for (ItemStack stack : Minecraft.getMinecraft().thePlayer.inventory.mainInventory)
            if (stack != null) stacks.add(EmiStack.of(stack));
        return new EmiPlayerInventory(stacks);
    }

    @Override
    public boolean supportsRecipe(EmiRecipe recipe) {
        return true;
    }

    /** Handlers of networks and the like find the items elsewhere, so only the mod can tell. */
    @Override
    public boolean canCraft(EmiRecipe recipe, EmiCraftContext<Container> context) {
        return this.filler.getClass() != DefaultOverlayHandler.class || context.getInventory()
            .canCraft(recipe);
    }

    @Override
    public boolean craft(EmiRecipe recipe, EmiCraftContext<Container> context) {
        Minecraft.getMinecraft()
            .displayGuiScreen(context.getScreen());
        this.filler.overlayRecipe(context.getScreen(), this.handler, this.number, context.getAmount() > 1);
        return true;
    }

}
