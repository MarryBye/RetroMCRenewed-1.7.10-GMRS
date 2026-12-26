package com.marrybye.retromcrenewed.modules.variants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWall;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemSign;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeKind;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.common.shape.ShapePattern;

/**
 * Finds the stairs, doors, bricks and so on that mods have for their stones and woods themselves, so that there are not
 * two of them. The recipes of a mod show it, and otherwise the names of its blocks.
 */
final class ForeignParts {

    /** Blocks with a picture of their own, in addition to {@link ForeignBlocks#REFINED}. */
    private static final Pattern ORNAMENT = Pattern.compile("mosaic|etched|encased|fancy|road|border|ceiling|head");

    /** Items by the mod, the shape or pattern, and the material in their name. */
    private final Map<String, ItemStack> names = new HashMap<>();
    private final ForeignBlocks blocks;
    private int count;

    ForeignParts(ForeignBlocks blocks) {
        this.blocks = blocks;
    }

    /** @return how many were found */
    int search() {
        if (getMaterials().isEmpty()) return 0;
        this.readNames();
        this.hideTwins();
        hideOwn();
        // Bricks become materials and get the shapes that they lack.
        this.readRecipes(true);
        for (ShapeMaterial material : getMaterials()) this.findPatterns(material);
        this.readRecipes(false);
        for (ShapeMaterial material : getMaterials()) this.findShapes(material);
        return this.count;
    }

    private static List<ShapeMaterial> getMaterials() {
        List<ShapeMaterial> materials = new ArrayList<>();
        for (ShapeMaterial material : ShapeMaterials.getAll()) if (material.isForeign()) materials.add(material);
        return materials;
    }

    /** Metadata with the same name is the same block, turned or connected to others. */
    private void hideTwins() {
        Set<String> known = new HashSet<>();
        for (ShapeMaterial material : getMaterials()) {
            ItemStack full = material.getFull(1);
            String name = ForeignBlocks.getEnglish(full);
            if (name == null || known.add(Item.itemRegistry.getNameForObject(full.getItem()) + " " + name)) continue;
            hide(material);
            for (ShapeMaterial patterned : material.getPatterns()) hide(patterned);
        }
    }

    /** Andesite, sandstone bricks and other stones that we have in all shapes and patterns already. */
    private static void hideOwn() {
        Set<String> own = new HashSet<>();
        for (ShapeMaterial material : ShapeMaterials.getAll()) {
            if (!material.isForeign() && material.kind == ShapeKind.STONE)
                own.add(new PartNames(material.name, "").getStone());
        }
        own.remove("");
        for (ShapeMaterial material : getMaterials()) {
            String name = ForeignBlocks.getEnglish(material.getFull(1));
            if (material.kind != ShapeKind.STONE || name == null || !own.contains(new PartNames(name, "").getStone()))
                continue;
            hide(material);
            for (ShapeMaterial patterned : material.getPatterns()) hide(patterned);
        }
    }

    private static void hide(ShapeMaterial material) {
        for (Shape shape : Shape.values()) if (material.has(shape)) material.replace(shape, null);
    }

    private void readRecipes(boolean patterns) {
        for (Object entry : CraftingManager.getInstance()
            .getRecipeList()) {
            ItemStack output = ((IRecipe) entry).getRecipeOutput();
            if (output == null || output.getItem() == null || !isOfMod(output.getItem())) continue;
            ShapeMaterial material = null;
            boolean fits = true;
            boolean hasSticks = false;
            for (Object ingredient : getIngredients((IRecipe) entry)) {
                if (ingredient == null) continue;
                ItemStack stack = getOnly(ingredient);
                if (stack != null && stack.getItem() == Items.stick) {
                    hasSticks = true;
                    continue;
                }
                ShapeMaterial used = stack == null ? null : Cutting.find(stack);
                fits = used != null && used.isForeign() && (material == null || material == used);
                if (!fits) break;
                material = used;
            }
            if (!fits || material == null) continue;
            Shape shape = getShape(output);
            if (shape != null && !patterns) this.replace(material, shape, output);
            else if (shape == null && patterns && !hasSticks && isFullBlock(output)) {
                PartNames name = getName(output);
                if (name != null) this.replace(material, name.getPattern(), output);
            }
        }
    }

    private static Collection<?> getIngredients(IRecipe recipe) {
        if (recipe instanceof ShapedRecipes shaped) return Arrays.asList(shaped.recipeItems);
        if (recipe instanceof ShapelessRecipes shapeless) return shapeless.recipeItems;
        if (recipe instanceof ShapedOreRecipe shaped) return Arrays.asList(shaped.getInput());
        if (recipe instanceof ShapelessOreRecipe shapeless) return shapeless.getInput();
        return Collections.emptyList();
    }

    /** The item of an ingredient, or null if there is a choice, as with planks of any wood. */
    private static ItemStack getOnly(Object ingredient) {
        if (ingredient instanceof ItemStack stack) return stack;
        if (!(ingredient instanceof List<?>list) || list.isEmpty()) return null;
        ItemStack first = (ItemStack) list.get(0);
        // The names of sticks are only used for sticks.
        return list.size() == 1 || first.getItem() == Items.stick ? first : null;
    }

    private void readNames() {
        for (Object entry : Item.itemRegistry) {
            Item item = (Item) entry;
            if (!isOfMod(item)) continue;
            for (int meta : ForeignBlocks.getVariants(item)) {
                ItemStack stack = new ItemStack(item, 1, meta);
                Shape shape = getShape(stack);
                if (shape == null && !isFullBlock(stack)) continue;
                PartNames name = getName(stack);
                if (name == null) continue;
                if (shape != null) this.put(stack, shape, name.getMaterial());
                else if (name.getPattern() != null) this.put(stack, name.getPattern(), name.getOrigin());
            }
        }
    }

    private void put(ItemStack stack, Enum<?> kind, String material) {
        if (!material.isEmpty()) this.names.putIfAbsent(getKey(stack.getItem(), kind, material), stack);
    }

    private static String getKey(Item item, Enum<?> kind, String material) {
        return getMod(item) + ":" + kind.name() + ":" + material;
    }

    private void findPatterns(ShapeMaterial material) {
        ItemStack full = material.getFull(1);
        PartNames name = getName(full);
        if (name == null) return;
        String english = ForeignBlocks.getEnglish(full);
        if (english != null && isRefined(english.toLowerCase(Locale.ROOT))) {
            // There are no bricks of bricks.
            for (ShapeMaterial patterned : material.getPatterns()) hide(patterned);
            return;
        }
        for (ShapePattern pattern : ShapePattern.values())
            this.replace(material, pattern, this.names.get(getKey(full.getItem(), pattern, name.getMaterial())));
    }

    private static boolean isRefined(String name) {
        return ForeignBlocks.REFINED.matcher(name)
            .find()
            || ORNAMENT.matcher(name)
                .find();
    }

    private void findShapes(ShapeMaterial material) {
        ItemStack full = material.getFull(1);
        PartNames name = getName(full);
        if (name == null) return;
        for (Shape shape : Shape.values())
            this.replace(material, shape, this.names.get(getKey(full.getItem(), shape, name.getMaterial())));
    }

    private void replace(ShapeMaterial material, Shape shape, ItemStack original) {
        boolean isStripped = shape == Shape.STRIPPED_LOG && material.getOriginal(shape, 1) == null;
        if (original == null || !material.has(shape) && !isStripped) return;
        material.replace(shape, original);
        this.count++;
    }

    private void replace(ShapeMaterial material, ShapePattern pattern, ItemStack original) {
        if (original == null || pattern == null) return;
        for (ShapeMaterial patterned : material.getPatterns()) {
            if (patterned.pattern != pattern || !patterned.has(Shape.CUBE)) continue;
            hide(patterned);
            patterned.replace(Shape.CUBE, original);
            this.blocks.addPattern(original);
            this.count++;
        }
    }

    /** That of the class of a block, or else that in its name. Null for others, such as full blocks. */
    private static Shape getShape(ItemStack stack) {
        Item item = stack.getItem();
        Block block = Block.getBlockFromItem(item);
        if (item instanceof ItemDoor || block instanceof BlockDoor) return Shape.DOOR;
        if (block instanceof BlockStairs) return Shape.STAIRS;
        if (block instanceof BlockSlab) return Shape.SLAB;
        if (block instanceof BlockWall) return Shape.WALL;
        if (block instanceof BlockFenceGate) return Shape.FENCE_GATE;
        if (block instanceof BlockFence) return Shape.FENCE;
        if (block instanceof BlockTrapDoor) return Shape.TRAPDOOR;
        if (block instanceof BlockButton) return Shape.BUTTON;
        if (block instanceof BlockBasePressurePlate) return Shape.PRESSURE_PLATE;
        PartNames name = getName(stack);
        if (name != null && name.getShape() != null) return name.getShape();
        return item instanceof ItemSign || block instanceof BlockSign ? Shape.SIGN : null;
    }

    private static boolean isFullBlock(ItemStack stack) {
        Block block = Block.getBlockFromItem(stack.getItem());
        return block != null && block.isOpaqueCube() && block.renderAsNormalBlock();
    }

    /** The English name, which servers know too, or else that of the code. Null if there is none. */
    private static PartNames getName(ItemStack stack) {
        try {
            String name = ForeignBlocks.getEnglish(stack);
            if (name == null) name = stack.getUnlocalizedName();
            return name == null ? null
                : new PartNames(name.replaceFirst("^(tile|item)\\.", ""), getMod(stack.getItem()));
        } catch (RuntimeException e) {
            // There is no such variant.
            return null;
        }
    }

    private static String getMod(Item item) {
        String id = Item.itemRegistry.getNameForObject(item);
        return id == null ? "" : id.substring(0, id.indexOf(':'));
    }

    private static boolean isOfMod(Item item) {
        String mod = getMod(item);
        return !mod.isEmpty() && !mod.equals("minecraft") && !mod.equals(RetroMCRenewed.MODID);
    }
}
