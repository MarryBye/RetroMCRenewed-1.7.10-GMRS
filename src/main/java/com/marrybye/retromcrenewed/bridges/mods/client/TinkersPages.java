package com.marrybye.retromcrenewed.bridges.mods.client;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.emi.EmiPlugin;
import com.marrybye.retromcrenewed.api.emi.EmiRegistry;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeSorting;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.common.compat.Reading;
import com.marrybye.retromcrenewed.modules.emi.client.platform.EmiAgnos;
import com.marrybye.retromcrenewed.modules.emisupport.client.EmiSupportConfig;
import com.marrybye.retromcrenewed.modules.emisupport.client.recipe.StationEmiRecipe;

/**
 * The tables of Tinkers' Construct that its own plugin for recipes leaves out: patterns and the parts made with them.
 */
final class TinkersPages implements IBridge, EmiPlugin {

    private static final String MOD = "tconstruct";
    private static final String PARTS = "tconstruct.library.crafting.PatternBuilder";
    private static final String STENCILS = "tconstruct.library.crafting.StencilBuilder";
    private static final String TABLES = "TConstruct:ToolStationBlock";
    private static final int PART_BUILDER = 1;
    private static final int STENCIL_TABLE = 10;

    @Override
    public void connect() {
        if (EmiSupportConfig.modPages) EmiAgnos.addPlugin(this, MOD);
    }

    @Override
    public void register(EmiRegistry registry) {
        this.addPatterns(registry, this.add(registry, "stencil_table", STENCIL_TABLE));
        this.addParts(registry, this.add(registry, "part_builder", PART_BUILDER));
    }

    private EmiRecipeCategory add(EmiRegistry registry, String name, int table) {
        EmiStack station = EmiStack.of(new ItemStack((Item) Item.itemRegistry.getObject(TABLES), 1, table));
        EmiRecipeCategory category = new EmiRecipeCategory(
            new ResourceLocation(MOD, name),
            station,
            station,
            EmiRecipeSorting.compareOutputThenInput());
        registry.addCategory(category);
        registry.addWorkstation(category, station);
        return category;
    }

    private void addPatterns(EmiRegistry registry, EmiRecipeCategory category) {
        List<EmiStack> blanks = new ArrayList<>();
        for (ItemStack blank : Reading.<List<ItemStack>>get(Reading.getStatic(STENCILS, "instance"), "blanks"))
            blanks.add(EmiStack.of(blank));
        int number = 0;
        for (ItemStack pattern : Reading.<Collection<ItemStack>>callStatic(STENCILS, "getStencils")) registry.addRecipe(
            new StationEmiRecipe(
                category,
                new ResourceLocation(MOD, "/pattern/" + number++),
                EmiStack.of(pattern),
                EmiIngredient.of(blanks)));
    }

    /** Every pattern with every material that has such a part. */
    private void addParts(EmiRegistry registry, EmiRecipeCategory category) {
        Object builder = Reading.getStatic(PARTS, "instance");
        Map<String, List<Object>> materials = new HashMap<>();
        for (Object material : Reading.<List<Object>>get(builder, "materials"))
            materials.computeIfAbsent(Reading.get(material, "key"), key -> new ArrayList<>())
                .add(material);
        Map<String, Object> sets = Reading.get(builder, "materialSets");
        this.addShards(registry, category, materials, sets);
        for (Object patterns : Reading.<List<Object>>get(builder, "toolPatterns")) {
            Item item = (Item) patterns;
            List<ItemStack> kinds = new ArrayList<>();
            item.getSubItems(item, item.getCreativeTab(), kinds);
            for (ItemStack pattern : kinds) for (Map.Entry<String, Object> set : sets.entrySet()) {
                int cost = Reading.<Integer>call(item, "getPatternCost", pattern);
                ItemStack part = cost <= 0 ? null
                    : Reading.call(item, "getPatternOutput", pattern, null, set.getValue());
                if (part == null || part.getItem() == null) continue;
                EmiIngredient material = getMaterial(
                    materials.getOrDefault(set.getKey(), Collections.emptyList()),
                    cost);
                if (material.isEmpty()) continue;
                EmiStack kept = EmiStack.of(pattern);
                registry.addRecipe(
                    new StationEmiRecipe(
                        category,
                        new ResourceLocation(
                            MOD,
                            "/part/" + Item.getIdFromItem(item)
                                + "_"
                                + pattern.getItemDamage()
                                + "_"
                                + Reading.<Integer>get(set.getValue(), "materialID")),
                        Arrays.asList(kept.setRemainder(EmiStack.of(pattern)), material),
                        Collections.singletonList(EmiStack.of(part))));
            }
        }
    }

    /** What is left when a part takes only half of the last piece: PatternBuilder.getToolPart. */
    private void addShards(EmiRegistry registry, EmiRecipeCategory category, Map<String, List<Object>> materials,
        Map<String, Object> sets) {
        for (Map.Entry<String, Object> set : sets.entrySet()) {
            ItemStack shard = Reading.get(set.getValue(), "shard");
            EmiIngredient material = getMaterial(materials.getOrDefault(set.getKey(), Collections.emptyList()), 1);
            if (shard == null || shard.getItem() == null || material.isEmpty()) continue;
            registry.addRecipe(
                new StationEmiRecipe(
                    category,
                    new ResourceLocation(MOD, "/shard/" + Reading.<Integer>get(set.getValue(), "materialID")),
                    EmiStack.of(shard),
                    material).withNote(Text.translatable("emi.retromcrenewed.shard")));
        }
    }

    private static EmiIngredient getMaterial(List<Object> kinds, int cost) {
        List<EmiStack> choice = new ArrayList<>();
        for (Object kind : kinds) {
            Item item = Reading.get(kind, "item");
            if (item == null) continue;
            int damage = Reading.<Integer>get(kind, "damage");
            choice.add(
                EmiStack.of(new ItemStack(item, 1, damage))
                    .setAmount(count(cost, Reading.<Integer>get(kind, "value"))));
        }
        return choice.isEmpty() ? EmiStack.EMPTY : EmiIngredient.of(choice);
    }

    /** How many are needed if one is worth so much. */
    static int count(int cost, int value) {
        return value <= 0 ? 1 : (cost + value - 1) / value;
    }
}
