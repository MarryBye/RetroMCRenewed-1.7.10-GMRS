package com.marrybye.retromcrenewed.modules.variants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.shape.IShapeBlock;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;

/** What the stonecutter and the sawmill make of a full block: its shapes, its patterns and the shapes of these. */
final class Cutting {

    /** Full blocks by their metadata. */
    private static final Map<Item, Map<Integer, ShapeMaterial>> MATERIALS = new HashMap<>();
    private static final Shape[] SHAPES = { Shape.STAIRS, Shape.SLAB, Shape.WALL, Shape.FENCE, Shape.FENCE_GATE,
        Shape.DOOR, Shape.TRAPDOOR, Shape.BUTTON, Shape.PRESSURE_PLATE, Shape.SIGN };

    private Cutting() {}

    static void add(ShapeMaterial material) {
        ItemStack full = material.getFull(1);
        MATERIALS.computeIfAbsent(full.getItem(), key -> new HashMap<>())
            .put(full.getItemDamage(), material);
    }

    static List<ItemStack> get(ItemStack input, boolean wooden) {
        ShapeMaterial material = find(input);
        if (material == null || material.kind == ShapeKind.WOOL || material.kind.isWooden() != wooden)
            return Collections.emptyList();
        List<ItemStack> result = new ArrayList<>();
        addShapes(result, material);
        if (material.pattern == null) {
            if (wooden) result.add(new ItemStack(Items.stick, 2));
            for (ShapeMaterial patterned : material.getPatterns()) {
                ItemStack original = patterned.getOriginal(Shape.CUBE, 1);
                if (original == null && !patterned.has(Shape.CUBE)) continue;
                result.add(original != null ? original : patterned.getFull(1));
                ShapeMaterial own = original == null ? patterned : find(original);
                if (own != null) addShapes(result, own);
            }
        }
        return result;
    }

    static ShapeMaterial find(ItemStack stack) {
        if (Block.getBlockFromItem(stack.getItem()) instanceof IShapeBlock block) {
            return block.getShape() == Shape.CUBE ? ShapeMaterials.byNumber(stack.getItemDamage()) : null;
        }
        Map<Integer, ShapeMaterial> variants = MATERIALS.get(stack.getItem());
        return variants == null ? null : variants.get(stack.getItemDamage());
    }

    private static void addShapes(List<ItemStack> result, ShapeMaterial material) {
        for (Shape shape : SHAPES) {
            ItemStack part = KnownParts.get(material, shape, shape == Shape.SLAB ? 2 : 1);
            // Some mods have one kind of stairs for a stone and its bricks.
            if (part != null && result.stream()
                .noneMatch(part::isItemEqual)) result.add(part);
        }
    }
}
