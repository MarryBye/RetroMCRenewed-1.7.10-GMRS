package com.marrybye.retromcrenewed.api.emi.recipe;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.shim.text.OrderedText;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiDrawContext;

public class EmiInfoRecipe implements EmiRecipe {

    private static final int STACK_WIDTH = 6, MAX_STACKS = STACK_WIDTH * 3;
    private static final int PADDING = 4;
    private static final Minecraft CLIENT = Minecraft.getMinecraft();
    private final List<EmiIngredient> stacks;
    private final List<Text> source;
    /** Null until it is shown: recipes are made in another thread, where the font cannot be asked. */
    private List<OrderedText> text;
    private final ResourceLocation id;

    public EmiInfoRecipe(List<EmiIngredient> stacks, List<Text> text, ResourceLocation id) {
        this.stacks = stacks;
        this.source = text;
        this.id = id;
    }

    private List<OrderedText> getLines() {
        if (this.text == null) this.text = this.source.stream()
            .flatMap(
                t -> Arrays.stream(
                    CLIENT.fontRenderer.wrapFormattedStringToWidth(
                        t.asString()
                            .replace("\\n", "\n"),
                        getDisplayWidth() - 4)
                        .split("\n"))
                    .map(Text::literal)
                    .map(Text::asOrderedText))
            .collect(Collectors.toList());
        return this.text;
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return VanillaEmiRecipeCategories.INFO;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return stacks;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return stacks.stream()
            .flatMap(
                ing -> ing.getEmiStacks()
                    .stream())
            .collect(Collectors.toList());
    }

    @Override
    public boolean supportsRecipeTree() {
        return false;
    }

    @Override
    public int getDisplayWidth() {
        return 144;
    }

    @Override
    public int getDisplayHeight() {
        int stackHeight = ((Math.min(stacks.size(), MAX_STACKS) - 1) / STACK_WIDTH + 1) * 18;
        return stackHeight + CLIENT.fontRenderer.FONT_HEIGHT * getLines().size() + PADDING;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int stackCount = Math.min(stacks.size(), MAX_STACKS);
        int stackHeight = ((stackCount - 1) / STACK_WIDTH + 1);
        int xOff = 54 - (stackCount % STACK_WIDTH * 9);
        for (int i = 0; i < stackCount; i++) {
            int y = i / STACK_WIDTH * 18;
            int x = (i % STACK_WIDTH) * 18;
            if (y / 18 + 1 == stackHeight && stackCount % STACK_WIDTH != 0) {
                x += xOff;
            }
            if (i + 1 == stackCount && stacks.size() > stackCount) {
                widgets.addSlot(EmiIngredient.of(stacks.subList(i, stacks.size())), x + 18, y);
            } else {
                widgets.addSlot(stacks.get(i), x + 18, y);
            }
        }
        int y = stackHeight * 18 + PADDING;
        int lineCount = (widgets.getHeight() - y) / CLIENT.fontRenderer.FONT_HEIGHT;
        PageManager manager = new PageManager(getLines(), lineCount);
        if (lineCount < getLines().size()) {
            widgets.addButton(2, 2, 12, 12, 0, 0, () -> true, (mouseX, mouseY, button) -> { manager.scroll(-1); });
            widgets.addButton(
                widgets.getWidth() - 14,
                2,
                12,
                12,
                12,
                0,
                () -> true,
                (mouseX, mouseY, button) -> { manager.scroll(1); });
        }
        widgets.addDrawable(0, y, 0, 0, (raw, mouseX, mouseY, delta) -> {
            EmiDrawContext context = EmiDrawContext.wrap(raw);
            int lo = manager.start();
            for (int i = 0; i < lineCount; i++) {
                int l = lo + i;
                if (l >= manager.lines.size()) {
                    return;
                }
                OrderedText text = manager.lines.get(l);
                context.drawTextWithShadow(text, 0, y - y + i * CLIENT.fontRenderer.FONT_HEIGHT, -1);
            }
        });
    }

    private static class PageManager {

        public final List<OrderedText> lines;
        public final int pageSize;
        public int currentPage;

        public PageManager(List<OrderedText> lines, int pageSize) {
            this.lines = lines;
            this.pageSize = pageSize;
        }

        public void scroll(int delta) {
            currentPage += delta;
            int totalPages = (lines.size() - 1) / pageSize + 1;
            if (currentPage < 0) {
                currentPage = totalPages - 1;
            }
            if (currentPage >= totalPages) {
                currentPage = 0;
            }
        }

        public int start() {
            return currentPage * pageSize;
        }
    }
}
