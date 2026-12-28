package com.marrybye.retromcrenewed.modules.emi.client.widget;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.DrawContext;
import com.marrybye.retromcrenewed.api.emi.shim.client.gui.tooltip.TooltipComponent;
import com.marrybye.retromcrenewed.api.emi.shim.client.util.math.MatrixStack;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.EmiRenderHelper;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiScreenshotRecorder;

public class RecipeScreenshotButtonWidget extends RecipeButtonWidget {

    public RecipeScreenshotButtonWidget(int x, int y, EmiRecipe recipe) {
        super(x, y, 60, 0, recipe);
    }

    @Override
    public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
        return Immutable
            .listOf(TooltipComponent.of(EmiPort.ordered(EmiPort.translatable("tooltip.emi.recipe_screenshot"))));
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        this.playButtonSound();

        ResourceLocation id = recipe.getId();
        String path;
        if (id == null) {
            path = "unknown-recipe";
        } else {
            // Note that saveScreenshot treats `/`s as indicating subdirectories.
            // We don't want to keep `/` in paths because we want all recipe images in consistent directory locations.
            path = id.getResourceDomain() + "/"
                + id.getResourcePath()
                    .replace("/", "_");
        }

        int width = recipe.getDisplayWidth() + 8;
        int height = recipe.getDisplayHeight() + 8;
        Minecraft client = Minecraft.getMinecraft();
        DrawContext context = new DrawContext(client, MatrixStack.INSTANCE);
        EmiScreenshotRecorder.saveScreenshot(
            "emi/recipes/" + path,
            width,
            height,
            () -> EmiRenderHelper.renderRecipe(recipe, EmiDrawContext.wrap(context), 0, 0, false, -1));

        return true;
    }
}
