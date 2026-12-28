package com.marrybye.retromcrenewed.modules.emi.client.data;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import net.minecraft.util.ResourceLocation;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiInfoRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipe;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeSorting;
import com.marrybye.retromcrenewed.api.emi.recipe.EmiWorldInteractionRecipe;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.Immutable;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.shim.util.JsonHelper;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.serializer.EmiIngredientSerializer;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;

public class EmiData {

    public static Map<String, EmiRecipeCategoryProperties> categoryPriorities = Immutable.mapOf();
    public static List<Predicate<EmiRecipe>> recipeFilters = Immutable.listOf();
    public static List<Supplier<IndexStackData>> stackData = Immutable.listOf();
    public static List<Supplier<EmiAlias>> aliases = Immutable.listOf();
    public static List<Supplier<EmiRecipe>> recipes = Immutable.listOf();

    public static void init(Consumer<EmiResourceReloadListener> register) {
        register.accept(new RecipeDefaultLoader());
        register.accept(new EmiTagExclusionsLoader());
        register.accept(
            new EmiDataLoader<Map<String, EmiRecipeCategoryProperties>>(
                EmiPort.id("emi:category_properties"),
                "category/properties",
                Maps::newHashMap,
                (map, json, id) -> {
                    for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                        String k = entry.getKey();
                        if (JsonHelper.hasJsonObject(json, k)) {
                            EmiRecipeCategoryProperties props = map
                                .computeIfAbsent(k, s -> new EmiRecipeCategoryProperties());
                            JsonObject val = json.getAsJsonObject(k);
                            if (JsonHelper.hasNumber(val, "order")) {
                                props.order = val.get("order")
                                    .getAsInt();
                            }
                            if (JsonHelper.hasJsonObject(val, "icon")) {
                                JsonObject icon = val.getAsJsonObject("icon");
                                if (JsonHelper.hasString(icon, "texture")) {
                                    props.icon = () -> new EmiTexture(
                                        EmiPort.id(JsonHelper.getString(icon, "texture")),
                                        0,
                                        0,
                                        16,
                                        16,
                                        16,
                                        16,
                                        16,
                                        16);
                                } else if (JsonHelper.hasString(icon, "stack")) {
                                    props.icon = () -> EmiIngredientSerializer.getDeserialized(icon.get("stack"));
                                }
                            }
                            if (JsonHelper.hasJsonObject(val, "simplified_icon")) {
                                JsonObject icon = val.getAsJsonObject("simplified_icon");
                                if (JsonHelper.hasString(icon, "texture")) {
                                    props.simplified = () -> new EmiTexture(
                                        EmiPort.id(JsonHelper.getString(icon, "texture")),
                                        0,
                                        0,
                                        16,
                                        16,
                                        16,
                                        16,
                                        16,
                                        16);
                                } else if (JsonHelper.hasString(icon, "stack")) {
                                    props.simplified = () -> EmiIngredientSerializer.getDeserialized(icon.get("stack"));
                                }
                            }
                            if (JsonHelper.hasString(val, "sort")) {
                                switch (JsonHelper.getString(val, "sort")) {
                                    case "none":
                                        props.sort = EmiRecipeSorting.none();
                                        break;
                                    case "input_then_output":
                                        props.sort = EmiRecipeSorting.compareInputThenOutput();
                                        break;
                                    case "output_then_input":
                                        props.sort = EmiRecipeSorting.compareOutputThenInput();
                                        break;
                                    case "ResourceLocation":
                                        props.sort = EmiRecipeSorting.identifier();
                                        break;
                                }
                            }
                        }
                    }
                },
                map -> categoryPriorities = map));
        register.accept(
            new EmiDataLoader<List<Predicate<EmiRecipe>>>(
                EmiPort.id("emi:recipe_filters"),
                "recipe/filters",
                Lists::newArrayList,
                (list, json, oid) -> {
                    JsonArray arr = JsonHelper.getArray(json, "filters", new JsonArray());
                    for (JsonElement el : arr) {
                        if (el.isJsonObject()) {
                            JsonObject obj = el.getAsJsonObject();
                            List<Predicate<EmiRecipe>> predicates = Lists.newArrayList();
                            if (JsonHelper.hasString(obj, "id")) {
                                String id = JsonHelper.getString(obj, "id");
                                if (id.startsWith("/") && id.endsWith("/")) {
                                    Pattern pat = Pattern.compile(id.substring(1, id.length() - 1));
                                    predicates.add(r -> {
                                        String rid = r.getId() == null ? "null"
                                            : r.getId()
                                                .toString();
                                        return pat.matcher(rid)
                                            .find();
                                    });
                                } else {
                                    predicates.add(r -> {
                                        String rid = r.getId() == null ? "null"
                                            : r.getId()
                                                .toString();
                                        return rid.equals(id);
                                    });
                                }
                            }
                            if (JsonHelper.hasString(obj, "category")) {
                                String id = JsonHelper.getString(obj, "category");
                                if (id.startsWith("/") && id.endsWith("/")) {
                                    Pattern pat = Pattern.compile(id.substring(1, id.length() - 1));
                                    predicates.add(
                                        r -> {
                                            return pat.matcher(
                                                r.getCategory()
                                                    .getId()
                                                    .toString())
                                                .find();
                                        });
                                } else {
                                    predicates.add(
                                        r -> {
                                            return r.getCategory()
                                                .getId()
                                                .toString()
                                                .equals(id);
                                        });
                                }
                            }
                            if (predicates.size() <= 1) {
                                list.addAll(predicates);
                            } else {
                                list.add(r -> {
                                    for (Predicate<EmiRecipe> p : predicates) {
                                        if (!p.test(r)) {
                                            return false;
                                        }
                                    }
                                    return true;
                                });
                            }
                        }
                    }
                },
                list -> recipeFilters = list));
        register.accept(
            new EmiDataLoader<List<Supplier<IndexStackData>>>(
                EmiPort.id("emi:index_stacks"),
                "index/stacks",
                Lists::newArrayList,
                (list, json, oid) -> list.add(() -> {
                    List<IndexStackData.Added> added = Lists.newArrayList();
                    List<EmiIngredient> removed = Lists.newArrayList();
                    List<IndexStackData.Filter> filters = Lists.newArrayList();
                    if (JsonHelper.hasArray(json, "added")) {
                        for (JsonElement el : json.getAsJsonArray("added")) {
                            if (el.isJsonObject()) {
                                JsonObject obj = el.getAsJsonObject();
                                EmiIngredient stack = EmiIngredientSerializer.getDeserialized(obj.get("stack"));
                                EmiIngredient after = EmiStack.EMPTY;
                                if (obj.has("after")) {
                                    after = EmiIngredientSerializer.getDeserialized(obj.get("after"));
                                }
                                added.add(new IndexStackData.Added(stack, after));
                            }
                        }
                    }
                    if (JsonHelper.hasArray(json, "removed")) {
                        for (JsonElement el : json.getAsJsonArray("removed")) {
                            removed.add(EmiIngredientSerializer.getDeserialized(el));
                        }
                    }
                    if (JsonHelper.hasArray(json, "filters")) {
                        for (JsonElement el : json.getAsJsonArray("filters")) {
                            if (JsonHelper.isString(el)) {
                                String id = el.getAsString();
                                if (id.startsWith("/") && id.endsWith("/")) {
                                    Pattern pat = Pattern.compile(id.substring(1, id.length() - 1));
                                    filters.add(
                                        new IndexStackData.Filter(
                                            s -> pat.matcher(s)
                                                .find()));
                                } else {
                                    filters.add(new IndexStackData.Filter(s -> s.equals(id)));
                                }
                            }
                        }
                    }
                    boolean disable = JsonHelper.getBoolean(json, "disable", false);
                    return new IndexStackData(disable, added, removed, filters);
                }),
                list -> stackData = list));
        register.accept(
            new EmiDataLoader<List<Supplier<EmiAlias>>>(
                EmiPort.id("emi:aliases"),
                "aliases",
                Lists::newArrayList,
                (list, json, id) -> {
                    if (JsonHelper.hasArray(json, "aliases")) {
                        for (JsonElement el : json.getAsJsonArray("aliases")) {
                            if (el.isJsonObject()) {
                                JsonObject obj = el.getAsJsonObject();
                                list.add(
                                    () -> new EmiAlias(
                                        getArrayOrSingleton(obj, "stacks")
                                            .map(e -> EmiIngredientSerializer.getDeserialized(e))
                                            .collect(Collectors.toList()),
                                        getArrayOrSingleton(obj, "text").map(e -> e.getAsString())
                                            .collect(Collectors.toList())));
                            }
                        }
                    }
                },
                list -> aliases = list));
        register.accept(
            new EmiDataLoader<List<Supplier<EmiRecipe>>>(
                EmiPort.id("emi:recipe_additions"),
                "recipe/additions",
                Lists::newArrayList,
                (list, json, oid) -> {
                    String s = JsonHelper.getString(json, "type", "");
                    ResourceLocation id = EmiPort.id("emi:/generated/" + oid.getResourcePath());
                    if (s.equals("emi:info")) {
                        list.add(
                            () -> new EmiInfoRecipe(
                                getArrayOrSingleton(json, "stacks").map(EmiIngredientSerializer::getDeserialized)
                                    .collect(Collectors.toList()),
                                getArrayOrSingleton(json, "text").map(t -> (Text) EmiPort.translatable(t.getAsString()))
                                    .collect(Collectors.toList()),
                                id));
                    } else if (s.equals("emi:world_interaction")) {
                        list.add(() -> {
                            EmiWorldInteractionRecipe.Builder builder = EmiWorldInteractionRecipe.builder();
                            getArrayOrSingleton(json, "left").map(EmiIngredientSerializer::getDeserialized)
                                .forEach(i -> builder.leftInput(i));
                            getArrayOrSingleton(json, "right").map(EmiIngredientSerializer::getDeserialized)
                                .forEach(i -> builder.rightInput(i, false));
                            getArrayOrSingleton(json, "output").map(EmiIngredientSerializer::getDeserialized)
                                .forEach(
                                    i -> builder.output(
                                        i.getEmiStacks()
                                            .get(0)));
                            builder.id(id);
                            return builder.build();
                        });
                    }
                },
                list -> recipes = list));
    }

    private static Stream<JsonElement> getArrayOrSingleton(JsonObject json, String key) {
        if (JsonHelper.hasArray(json, key)) {
            return StreamSupport.stream(
                json.getAsJsonArray(key)
                    .spliterator(),
                false);
        }
        return Stream.of(json.get(key));
    }
}
