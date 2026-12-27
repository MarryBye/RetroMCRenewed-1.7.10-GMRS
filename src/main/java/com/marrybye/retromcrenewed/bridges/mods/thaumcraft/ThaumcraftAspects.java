package com.marrybye.retromcrenewed.bridges.mods.thaumcraft;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockCubes;
import com.marrybye.retromcrenewed.common.item.IVariantNames;
import com.marrybye.retromcrenewed.common.item.ItemVariants;
import com.marrybye.retromcrenewed.common.recipe.CuttingRecipes;
import com.marrybye.retromcrenewed.common.recipe.SmithingRecipe;
import com.marrybye.retromcrenewed.common.recipe.SmithingRecipes;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterials;
import com.marrybye.retromcrenewed.common.shape.item.ItemShape;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapeDoor;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapeHangingSign;
import com.marrybye.retromcrenewed.common.shape.item.ItemShapeSign;
import com.marrybye.retromcrenewed.modules.tweaks.TweaksModule;

/**
 * Gives Thaumcraft 4 the aspects of everything in this mod: those of materials from {@link MaterialAspects}, the rest
 * from the recipes.
 *
 * <p>
 * Thaumcraft keeps every answer, also an empty one. So nothing may be asked before it has registered its own aspects in
 * postInit, or vanilla items lose theirs.
 */
public final class ThaumcraftAspects {

    private static final String MOD_PREFIX = RetroMCRenewed.MODID + ":";
    private static final String ENTITY_PREFIX = RetroMCRenewed.MODID + ".";
    private static final int ANY = OreDictionary.WILDCARD_VALUE;
    /** Enough for all colours and tiers of shulker boxes. */
    private static final int UNNAMED_VARIANTS = 102;
    private static final Map<String, Integer> FIRE = Collections.singletonMap("ignis", 1);

    private static AspectApi api;

    private final AspectRules<List<Object>> rules = new AspectRules<>(ThaumcraftAspects::getKnown);
    /** All our items that have a name of their own. */
    private final Map<List<Object>, String> names = collectNames();

    private ThaumcraftAspects() {}

    /** Before Thaumcraft calculates anything, so that its own results count our materials. */
    public static void registerMaterials() {
        try {
            api = new AspectApi();
        } catch (ReflectiveOperationException e) {
            TweaksModule.LOG.warn("Thaumcraft aspect integration disabled: " + e.getMessage());
            return;
        }
        Map<String, List<Object>> keys = getKeys(collectNames());
        MaterialAspects.getAll()
            .forEach((name, aspects) -> {
                int at = name.indexOf('@');
                Item item = find(at < 0 ? name : name.substring(0, at));
                List<Object> variant = keys.get(name);
                if (at >= 0) register(item, Integer.parseInt(name.substring(at + 1)), aspects);
                else if (variant != null && hasNamedVariants((Item) variant.get(0)))
                    register((Item) variant.get(0), damage(variant), aspects);
                else if (item != null) register(item, ANY, aspects);
                else TweaksModule.LOG.warn("Aspects for something that does not exist: " + name);
            });
    }

    /** Once all mods are loaded. */
    public static void registerAll() {
        if (api == null) return;
        int items = new ThaumcraftAspects().registerItems();
        TweaksModule.LOG.info("Thaumcraft: aspects of " + items + " items and " + registerEntities() + " entities.");
    }

    private int registerItems() {
        addCrafting();
        addSmelting();
        addCutting(CuttingRecipes.STONECUTTER);
        addCutting(CuttingRecipes.SAWMILL);
        addSmithing();
        addShapes();
        addTwins();
        Map<List<Object>, Map<String, Integer>> found = this.rules.solve();
        found.forEach((key, aspects) -> register((Item) key.get(0), isPlain(key) ? ANY : damage(key), aspects));
        // Variants that no recipe mentions, like those that only differ in colour.
        found.forEach((key, aspects) -> {
            Item item = (Item) key.get(0);
            if (damage(key) == 0 && item.getHasSubtypes() && !hasDifferentVariants(item) && !api.isKnown(item, ANY))
                register(item, ANY, aspects);
        });
        List<String> nothing = this.names.entrySet()
            .stream()
            .filter(entry -> getKnown(entry.getKey()) == null)
            .map(Map.Entry::getValue)
            .sorted()
            .collect(Collectors.toList());
        TweaksModule.LOG.debug("Without aspects: " + nothing);
        return found.size();
    }

    private void addCrafting() {
        for (Object recipe : CraftingManager.getInstance()
            .getRecipeList()) {
            if (recipe instanceof ShapedRecipes shaped)
                addWay(shaped.getRecipeOutput(), Arrays.asList(shaped.recipeItems), Collections.emptyMap());
            else if (recipe instanceof ShapelessRecipes shapeless)
                addWay(shapeless.getRecipeOutput(), shapeless.recipeItems, Collections.emptyMap());
            else if (recipe instanceof ShapedOreRecipe shaped)
                addWay(shaped.getRecipeOutput(), Arrays.asList(shaped.getInput()), Collections.emptyMap());
            else if (recipe instanceof ShapelessOreRecipe shapeless)
                addWay(shapeless.getRecipeOutput(), shapeless.getInput(), Collections.emptyMap());
        }
    }

    private void addSmelting() {
        Map<?, ?> recipes = FurnaceRecipes.smelting()
            .getSmeltingList();
        recipes.forEach((input, output) -> addWay((ItemStack) output, Collections.singletonList(input), FIRE));
    }

    private void addCutting(CuttingRecipes recipes) {
        for (ItemStack input : recipes.getInputs()) {
            for (ItemStack output : recipes.get(input))
                addWay(output, Collections.singletonList(input), Collections.emptyMap());
        }
    }

    /** Smithing recipes only answer questions, so everything that could fit is tried. */
    private void addSmithing() {
        List<ItemStack> candidates = new ArrayList<>();
        for (List<Object> key : this.names.keySet()) {
            Item item = (Item) key.get(0);
            candidates.add(new ItemStack(item, 1, damage(key)));
            if (isPlain(key) || hasNamedVariants(item)) continue;
            for (int damage = 1; damage < UNNAMED_VARIANTS; damage++) candidates.add(new ItemStack(item, 1, damage));
        }
        for (Object item : Item.itemRegistry) {
            if (!isOurs((Item) item)) candidates.add(new ItemStack((Item) item));
        }
        for (SmithingRecipe recipe : SmithingRecipes.getAll()) {
            if (recipe.fitsManyItems()) continue;
            for (ItemStack template : filter(candidates, recipe::isTemplate)) {
                for (ItemStack addition : filter(candidates, recipe::isAddition)) {
                    for (ItemStack base : filter(candidates, recipe::isBase)) {
                        ItemStack result = recipe.craft(template.copy(), base.copy(), addition.copy());
                        addWay(result, Arrays.asList(template, base, addition), Collections.emptyMap());
                    }
                }
            }
        }
    }

    private static List<ItemStack> filter(List<ItemStack> stacks, Predicate<ItemStack> test) {
        return stacks.stream()
            .filter(test)
            .collect(Collectors.toList());
    }

    /** Every shape can be cut from its block, also where the recipe is made for the moment. */
    private void addShapes() {
        for (ShapeMaterial material : ShapeMaterials.getAll()) {
            addShapes(material);
            for (ShapeMaterial pattern : material.getPatterns()) addShapes(pattern);
        }
    }

    private void addShapes(ShapeMaterial material) {
        if (material.getBlock() == null || Item.getItemFromBlock(material.getBlock()) == null) return;
        ItemStack block = new ItemStack(material.getBlock(), 1, material.getMeta());
        for (Shape shape : Shape.values()) {
            if (shape == Shape.DOUBLE_SLAB || shape == Shape.WALL_SIGN || !material.isDrawn(shape)) continue;
            addWay(
                material.getStack(shape, shape == Shape.SLAB ? 2 : 1),
                Collections.singletonList(block),
                Collections.emptyMap());
        }
    }

    /** Copper that has aged, and variants without a recipe. */
    private void addTwins() {
        Map<String, List<Object>> keys = getKeys(this.names);
        this.names.forEach((key, name) -> {
            String fresh = name.replaceFirst("^(waxed_)?(exposed|weathered|oxidized)_", "$1");
            if (!fresh.equals(name)) {
                for (String original : new String[] { fresh, fresh + "_block" }) {
                    if (keys.containsKey(original)) this.rules.addTwin(key, keys.get(original));
                }
            }
            Item item = (Item) key.get(0);
            if (item.getHasSubtypes() && !hasDifferentVariants(item)) {
                for (int damage = 1; damage < 16; damage++) this.rules.addTwin(key(item, damage), key(item, 0));
            }
        });
    }

    private void addWay(ItemStack output, List<?> ingredients, Map<String, Integer> added) {
        if (output == null || output.getItem() == null || !isOurs(output.getItem())) return;
        List<List<List<Object>>> inputs = new ArrayList<>();
        List<List<Object>> returned = new ArrayList<>();
        for (Object ingredient : ingredients) {
            if (ingredient == null) continue;
            List<List<Object>> choice = new ArrayList<>();
            for (Object stack : ingredient instanceof List<?>list ? list : Collections.singletonList(ingredient)) {
                if (stack instanceof ItemStack input && input.getItem() != null) choice.add(key(input));
            }
            if (choice.isEmpty()) return;
            inputs.add(choice);
            Item left = ((Item) choice.get(0)
                .get(0)).getContainerItem();
            if (left != null) returned.add(key(left, 0));
        }
        this.rules.addWay(key(output), output.stackSize, inputs, returned, added);
    }

    private static Map<String, Integer> getKnown(List<Object> key) {
        Item item = (Item) key.get(0);
        if (!isOurs(item)) return api.getAspects(new ItemStack(item, 1, damage(key)));
        if (!api.isKnown(item, isPlain(key) ? ANY : damage(key))) return null;
        Map<String, Integer> aspects = api.getAspects(new ItemStack(item, 1, damage(key)));
        return aspects.isEmpty() ? null : aspects;
    }

    private static void register(Item item, int damage, Map<String, Integer> aspects) {
        api.registerItem(new ItemStack(item, 1, damage), aspects);
    }

    private static int registerEntities() {
        int count = 0;
        for (Object name : EntityList.stringToClassMapping.keySet()) {
            String fullName = String.valueOf(name);
            if (fullName.startsWith(ENTITY_PREFIX)
                && api.registerEntity(fullName, MobAspects.of(fullName.substring(ENTITY_PREFIX.length())))) count++;
        }
        return count;
    }

    private static Map<List<Object>, String> collectNames() {
        Map<List<Object>, String> names = new LinkedHashMap<>();
        for (Object name : Item.itemRegistry.getKeys()) {
            Item item = (Item) Item.itemRegistry.getObject(name);
            if (!isOurs(item)) continue;
            String plain = String.valueOf(name)
                .substring(MOD_PREFIX.length());
            Set<String> found = new HashSet<>();
            for (int damage = 0; damage < getVariantCount(item); damage++) {
                String variant = getVariantName(item, damage);
                // Values that only turn a block repeat the name of another one.
                if (variant != null && !variant.isEmpty() && found.add(variant)) names.put(key(item, damage), variant);
            }
            if (found.isEmpty()) names.put(key(item, 0), plain);
        }
        return names;
    }

    private static Map<String, List<Object>> getKeys(Map<List<Object>, String> names) {
        Map<String, List<Object>> keys = new HashMap<>();
        names.forEach((key, name) -> keys.put(name, find(name) == null ? key : key(find(name), 0)));
        return keys;
    }

    private static boolean hasNamedVariants(Item item) {
        for (int damage = 0; damage < getVariantCount(item); damage++) {
            if (getVariantName(item, damage) != null) return true;
        }
        return false;
    }

    private static int getVariantCount(Item item) {
        return item instanceof ItemVariants variants ? variants.getVariantCount() : 16;
    }

    /** Null if the item has no such variant or its variants have no names. */
    private static String getVariantName(Item item, int damage) {
        if (item instanceof ItemVariants variants) return variants.hasVariant(damage) ? variants.getName(damage) : null;
        Block block = item instanceof ItemBlock ? Block.getBlockFromItem(item) : null;
        if (block instanceof BlockCubes cubes) return cubes.hasVariant(damage) ? cubes.getVariantName(damage) : null;
        if (!(block instanceof IVariantNames named) || !item.getHasSubtypes()) return null;
        try {
            return named.getVariantName(damage);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Whether another damage value is another thing altogether. */
    private static boolean hasDifferentVariants(Item item) {
        return item instanceof ItemVariants || Block.getBlockFromItem(item) instanceof BlockCubes
            || item instanceof ItemShape
            || item instanceof ItemShapeDoor
            || item instanceof ItemShapeSign
            || item instanceof ItemShapeHangingSign;
    }

    private static Item find(String name) {
        return (Item) Item.itemRegistry.getObject(MOD_PREFIX + name);
    }

    private static boolean isOurs(Item item) {
        String name = Item.itemRegistry.getNameForObject(item);
        return name != null && name.startsWith(MOD_PREFIX);
    }

    private static List<Object> key(ItemStack stack) {
        return key(stack.getItem(), stack.getItemDamage() == ANY ? 0 : stack.getItemDamage());
    }

    private static List<Object> key(Item item, int damage) {
        return Arrays.asList(item, item.getHasSubtypes() && !item.isDamageable() ? damage : 0);
    }

    private static int damage(List<Object> key) {
        return (Integer) key.get(1);
    }

    private static boolean isPlain(List<Object> key) {
        Item item = (Item) key.get(0);
        return item.isDamageable() || !item.getHasSubtypes();
    }
}
