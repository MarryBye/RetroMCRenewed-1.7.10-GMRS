package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.Bounds;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.api.info.Multiblock;

/** How a structure of several blocks looks, layer by layer, and what is needed for it. */
public final class MultiblockEmiRecipe extends InfoEmiRecipe {

    private static final int TOP = 11;
    private static final int HEIGHT = 86;
    private static final int COLUMNS = WIDTH / SLOT;
    private static final int BUCKET = 1000;

    private final Multiblock structure;
    private final List<EmiIngredient> materials = new ArrayList<>();

    public MultiblockEmiRecipe(EmiRecipeCategory category, ResourceLocation id, Multiblock structure) {
        super(category, id, TOP + HEIGHT + 2 + SLOT);
        this.structure = structure;
        for (Map.Entry<List<Multiblock.State>, Integer> entry : structure.getMaterials()
            .entrySet()) this.addMaterial(entry.getKey(), entry.getValue());
        for (ItemStack tool : structure.getTools()) this.materials.add(EmiStack.of(tool));
        this.inputs.addAll(this.materials);
        this.outputs.add(EmiStack.of(structure.getResult()));
        for (ItemStack made : structure.getMakes()) this.outputs.add(EmiStack.of(made));
        this.height = TOP + HEIGHT + 2 + (this.materials.size() + COLUMNS - 1) / COLUMNS * SLOT;
    }

    private void addMaterial(List<Multiblock.State> states, int count) {
        List<EmiStack> choice = new ArrayList<>();
        for (Multiblock.State state : states) {
            ItemStack item = state.getItem();
            Fluid fluid = FluidRegistry.lookupFluidForBlock(state.block);
            if (fluid != null) choice.add(EmiStack.of(fluid, (long) count * BUCKET));
            else if (item != null) choice.add(EmiStack.of(item, count));
        }
        if (choice.isEmpty()) return;
        EmiIngredient material = EmiIngredient.of(
            choice,
            choice.get(0)
                .getAmount());
        // The same block in two directions.
        for (int i = 0; i < this.materials.size(); i++) {
            EmiIngredient other = this.materials.get(i);
            if (!other.equals(material)) continue;
            this.materials.set(
                i,
                other.copy()
                    .setAmount(other.getAmount() + material.getAmount()));
            return;
        }
        this.materials.add(material);
    }

    private static String tr(String key, Object... values) {
        return StatCollector.translateToLocalFormatted(key, values);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        String note = this.structure.getNote();
        addLine(
            widgets,
            this.structure.getName() + (note == null ? "" : " (?)"),
            0,
            0,
            COLOR,
            note == null ? Collections.emptyList()
                : Arrays.stream(note.split("\n"))
                    .map(Text::literal)
                    .collect(Collectors.toList()));
        StructurePicture picture = new StructurePicture(
            new Bounds(0, TOP, WIDTH - LayerButton.WIDTH - 2, HEIGHT),
            this.structure.getCells());
        widgets.add(picture);
        if (picture.getLayers() > 1) {
            int x = WIDTH - LayerButton.WIDTH;
            widgets.add(new LayerButton(x, TOP, picture, 1));
            widgets.add(new LayerButton(x, TOP + LayerButton.HEIGHT + 1, picture, -1));
        }
        for (int i = 0; i < this.materials.size(); i++)
            widgets.addSlot(this.materials.get(i), i % COLUMNS * SLOT, TOP + HEIGHT + 2 + i / COLUMNS * SLOT);
    }

    static String describeLayer(StructurePicture picture) {
        return picture.getLayer() == picture.getLayers() ? tr("emi.retromcrenewed.layers.all")
            : tr("emi.retromcrenewed.layers", picture.getLayer(), picture.getLayers());
    }
}
