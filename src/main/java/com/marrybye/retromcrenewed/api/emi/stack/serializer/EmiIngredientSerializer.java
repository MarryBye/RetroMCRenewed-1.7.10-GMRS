package com.marrybye.retromcrenewed.api.emi.stack.serializer;

import java.io.IOException;

import com.google.gson.JsonElement;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.modules.emi.client.registry.EmiIngredientSerializers;

public interface EmiIngredientSerializer<T extends EmiIngredient> {

    String getType();

    EmiIngredient deserialize(JsonElement element);

    JsonElement serialize(T stack) throws IOException;

    public static JsonElement getSerialized(EmiIngredient ingredient) {
        return EmiIngredientSerializers.serialize(ingredient);
    }

    public static EmiIngredient getDeserialized(JsonElement element) {
        return EmiIngredientSerializers.deserialize(element);
    }
}
