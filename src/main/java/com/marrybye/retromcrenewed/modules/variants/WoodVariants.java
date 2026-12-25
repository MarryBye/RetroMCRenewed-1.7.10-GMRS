package com.marrybye.retromcrenewed.modules.variants;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.common.shape.ShapePattern;
import com.marrybye.retromcrenewed.modules.workstations.recipe.CuttingRecipes;

/** The patterns of the planks of 26.4, and what the sawmill makes of trunks. */
final class WoodVariants {

    private static final ShapePattern[] PATTERNS = { ShapePattern.MOSAIC, ShapePattern.PANELS, ShapePattern.CARVED,
        ShapePattern.FRAMED };

    private WoodVariants() {}

    static void init() {
        ShapeMaterials.add("oak", Blocks.planks, 0);
        for (ShapeMaterial wood : ShapeMaterials.getAll()) {
            if (!wood.kind.isWooden()) continue;
            Cutting.add(wood);
            if (VariantsConfig.patterns && !wood.name.equals("bamboo_mosaic")) addPatterns(wood);
            boolean fromNether = wood.kind == ShapeKind.FIREPROOF_WOOD;
            boolean bamboo = wood.name.equals("bamboo");
            addTrunk(wood, wood.name + (fromNether ? "_stem" : bamboo ? "_block" : "_log"), bamboo ? 2 : 4);
            if (!bamboo) addTrunk(wood, wood.name + (fromNether ? "_hyphae" : "_wood"), 4);
        }
    }

    static void addPatterns(ShapeMaterial wood) {
        for (ShapePattern pattern : PATTERNS) {
            if (!wood.isForeign() && StoneVariants.hasOwn(pattern.nameOf(wood.name, false))) continue;
            wood.with(pattern)
                .add(Shape.CUBE, Shape.STAIRS, Shape.SLAB);
        }
    }

    private static void addTrunk(ShapeMaterial wood, String name, int planks) {
        ItemStack trunk = KnownParts.get(name, 1);
        ItemStack stripped = KnownParts.get("stripped_" + name, 1);
        CuttingRecipes.SAWMILL.add(trunk, stripped);
        CuttingRecipes.SAWMILL.add(trunk, wood.getFull(planks));
        CuttingRecipes.SAWMILL.add(stripped, wood.getFull(planks));
    }
}
