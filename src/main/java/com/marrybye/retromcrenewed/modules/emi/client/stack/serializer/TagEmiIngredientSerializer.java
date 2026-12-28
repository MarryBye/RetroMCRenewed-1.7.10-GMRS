package com.marrybye.retromcrenewed.modules.emi.client.stack.serializer;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.util.ResourceLocation;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.TagKey;
import com.marrybye.retromcrenewed.api.emi.shim.util.JsonHelper;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.TagEmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.serializer.EmiIngredientSerializer;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;

public class TagEmiIngredientSerializer implements EmiIngredientSerializer<TagEmiIngredient> {

    static final Pattern STACK_REGEX = Pattern.compile("^#([\\w_\\-.:]+):([\\w_\\-.]+):([\\w_\\-./]+)(\\{.*\\})?$");

    static String write(TagKey<?> key) {
        return "#" + getName(key.getType()) + ":" + key.id();
    }

    /** Null if it is no tag. */
    static TagKey<?> parse(String text) {
        Matcher m = STACK_REGEX.matcher(text);
        return m.matches() ? new TagKey<>(EmiPort.id(m.group(2), m.group(3)), getType(m.group(1))) : null;
    }

    private static String getName(TagKey.Type type) {
        return type.name()
            .toLowerCase(Locale.ROOT);
    }

    private static TagKey.Type getType(String name) {
        return TagKey.Type.valueOf(name.toUpperCase(Locale.ROOT));
    }

    @Override
    public String getType() {
        return "tag";
    }

    @Override
    public EmiIngredient deserialize(JsonElement element) {
        if (JsonHelper.isString(element)) {
            TagKey<?> key = parse(element.getAsString());
            if (key != null) return EmiIngredient.of(key, 1);
        } else if (element.isJsonObject()) {
            JsonObject json = element.getAsJsonObject();
            TagKey.Type registry = getType(
                json.get("registry")
                    .getAsString());
            ResourceLocation id = EmiPort.id(
                json.get("id")
                    .getAsString());
            long amount = JsonHelper.getLong(json, "amount", 1);
            float chance = JsonHelper.getFloat(json, "chance", 1);
            EmiIngredient stack = EmiIngredient.of(new TagKey<>(id, registry), amount);
            if (chance != 1) {
                stack.setChance(chance);
            }
            return stack;
        }
        return EmiStack.EMPTY;
    }

    @Override
    public JsonElement serialize(TagEmiIngredient stack) {
        if (stack.getAmount() == 1 && stack.getChance() == 1) {
            return new JsonPrimitive(write(stack.key));
        } else {
            JsonObject json = new JsonObject();
            json.addProperty("type", "tag");
            json.addProperty("registry", getName(stack.key.getType()));
            json.addProperty(
                "id",
                stack.key.id()
                    .toString());
            if (stack.getAmount() != 1) {
                json.addProperty("amount", stack.getAmount());
            }
            if (stack.getChance() != 1) {
                json.addProperty("chance", stack.getChance());
            }
            return json;
        }
    }
}
