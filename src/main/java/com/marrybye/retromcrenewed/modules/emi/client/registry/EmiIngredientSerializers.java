package com.marrybye.retromcrenewed.modules.emi.client.registry;

import java.util.Map;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.marrybye.retromcrenewed.api.emi.shim.util.JsonHelper;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.serializer.EmiIngredientSerializer;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiLog;

@SuppressWarnings({ "rawtypes", "unchecked" })
public class EmiIngredientSerializers {

    public static final Map<Class<?>, EmiIngredientSerializer<?>> BY_CLASS = Maps.newHashMap();
    public static final Map<String, EmiIngredientSerializer<?>> BY_TYPE = Maps.newHashMap();

    public static void clear() {
        BY_CLASS.clear();
        BY_TYPE.clear();
    }

    public static JsonElement serialize(EmiIngredient ingredient) {
        if (ingredient == null || !BY_CLASS.containsKey(ingredient.getClass())) {
            return null;
        }
        try {
            return ((EmiIngredientSerializer) BY_CLASS.get(ingredient.getClass())).serialize(ingredient);
        } catch (Exception e) {
            EmiLog.error("Exception serializing stack " + ingredient, e);
            return null;
        }
    }

    public static EmiIngredient deserialize(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return EmiStack.EMPTY;
        }
        try {
            String type;
            if (element.isJsonObject()) {
                JsonObject json = element.getAsJsonObject();
                type = json.get("type")
                    .getAsString();
                switch (type) {
                    case "emi:item" -> {
                        json.addProperty("type", "item");
                        if (!json.has("id")) {
                            json.addProperty("id", JsonHelper.getString(json, "item", ""));
                        }
                    }
                    case "emi:fluid" -> {
                        json.addProperty("type", "fluid");
                        if (!json.has("id")) {
                            json.addProperty("id", JsonHelper.getString(json, "fluid", ""));
                        }
                    }
                    case "emi:item_tag" -> {
                        json.addProperty("type", "tag");
                        json.addProperty("registry", "minecraft:item");
                        if (!json.has("id")) {
                            json.addProperty("id", JsonHelper.getString(json, "tag", ""));
                        }
                    }
                }
                type = json.get("type")
                    .getAsString();
            } else if (element.isJsonArray()) {
                type = "list";
            } else {
                String[] split = element.getAsString()
                    .split(":");
                type = split[0];
                if (!BY_TYPE.containsKey(type) && type.startsWith("#")) {
                    type = "tag";
                }
            }
            return ((EmiIngredientSerializer) BY_TYPE.get(type)).deserialize(element);
        } catch (Exception e) {
            EmiLog.error("Exception deserializing stack " + element, e);
            return EmiStack.EMPTY;
        }
    }
}
