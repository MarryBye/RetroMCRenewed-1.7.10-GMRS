package com.marrybye.retromcrenewed.modules.emi.client.data;

import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.profiler.Profiler;
import net.minecraft.util.ResourceLocation;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.marrybye.retromcrenewed.api.emi.shim.resource.SinglePreparationResourceReloader;
import com.marrybye.retromcrenewed.api.emi.shim.util.JsonHelper;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;
import com.marrybye.retromcrenewed.modules.emi.client.bom.BoM;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiLog;

public class RecipeDefaultLoader extends SinglePreparationResourceReloader<RecipeDefaults>
    implements EmiResourceReloadListener {

    private static final Gson GSON = new Gson();
    public static final ResourceLocation ID = EmiPort.id("emi:recipe_defaults");

    @Override
    protected RecipeDefaults prepare(IResourceManager manager, Profiler profiler) {
        RecipeDefaults defaults = new RecipeDefaults();
        for (ResourceLocation id : EmiPort.findResources(manager, "emi/recipe/defaults", i -> i.endsWith(".json"))) {
            try {
                for (IResource resource : (List<IResource>) manager.getAllResources(id)) {
                    InputStreamReader reader = new InputStreamReader(EmiPort.getInputStream(resource));
                    JsonObject json = JsonHelper.deserialize(GSON, reader, JsonObject.class);
                    loadDefaults(defaults, json);
                }
            } catch (Exception e) {
                EmiLog.error("Error loading recipe default file " + id, e);
            }
        }
        return defaults;
    }

    @Override
    protected void apply(RecipeDefaults prepared, IResourceManager manager, Profiler profiler) {
        BoM.setDefaults(prepared);
    }

    @Override
    public ResourceLocation getEmiId() {
        return ID;
    }

    public static void loadDefaults(RecipeDefaults defaults, JsonObject json) {
        if (JsonHelper.getBoolean(json, "replace", false)) {
            defaults.clear();
        }
        JsonArray disabled = JsonHelper.getArray(json, "disabled", new JsonArray());
        for (JsonElement el : disabled) {
            ResourceLocation id = EmiPort.id(el.getAsString());
            defaults.remove(id);
        }
        JsonArray added = JsonHelper.getArray(json, "added", new JsonArray());
        if (JsonHelper.hasArray(json, "recipes")) {
            added.addAll(JsonHelper.getArray(json, "recipes"));
        }
        for (JsonElement el : added) {
            ResourceLocation id = EmiPort.id(el.getAsString());
            defaults.add(id);
        }
        JsonObject resolutions = JsonHelper.getObject(json, "resolutions", new JsonObject());
        for (String key : resolutions.entrySet()
            .stream()
            .map(Map.Entry::getKey)
            .collect(Collectors.toSet())) {
            ResourceLocation id = EmiPort.id(key);
            if (JsonHelper.hasArray(resolutions, key)) {
                defaults.add(id, JsonHelper.getArray(resolutions, key));
            }
        }
        JsonObject addedTags = JsonHelper.getObject(json, "tags", new JsonObject());
        for (String key : addedTags.entrySet()
            .stream()
            .map(Map.Entry::getKey)
            .collect(Collectors.toSet())) {
            defaults.addTag(new JsonPrimitive(key), addedTags.get(key));
        }
    }
}
