package com.marrybye.retromcrenewed.modules.emi.client.registry;

import java.util.function.Predicate;

import com.marrybye.retromcrenewed.api.emi.EmiInitRegistry;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiRegistryAdapter;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.stack.serializer.EmiIngredientSerializer;
import com.marrybye.retromcrenewed.modules.emi.client.runtime.EmiHidden;

public class EmiInitRegistryImpl implements EmiInitRegistry {

    @Override
    public <T extends EmiIngredient> void addIngredientSerializer(Class<T> clazz,
        EmiIngredientSerializer<T> serializer) {
        EmiIngredientSerializers.BY_CLASS.put(clazz, serializer);
        EmiIngredientSerializers.BY_TYPE.put(serializer.getType(), serializer);
    }

    @Override
    public void disableStacks(Predicate<EmiStack> predicate) {
        EmiHidden.pluginDisabledFilters.add(predicate);
    }

    @Override
    public void disableStack(EmiStack stack) {
        EmiHidden.pluginDisabledStacks.add(stack);
    }

    @Override
    public void addRegistryAdapter(EmiRegistryAdapter<?> adapter) {
        EmiTags.ADAPTERS_BY_CLASS.map()
            .put(adapter.getBaseClass(), adapter);
        EmiTags.ADAPTERS_BY_REGISTRY.put(adapter.getRegistry(), adapter);
    }
}
