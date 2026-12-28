package com.marrybye.retromcrenewed.modules.emi.client.registry;

import java.util.Collections;
import java.util.Map;

import com.marrybye.retromcrenewed.api.emi.shim.registry.tag.ItemKey;
import com.marrybye.retromcrenewed.api.emi.stack.Comparison;

public class EmiComparisonDefaults {

    public static Map<Object, Comparison> comparisons = Collections.emptyMap();

    public static Comparison get(Object obj) {
        Comparison found = comparisons.get(obj);
        if (found == null && obj instanceof ItemKey key) {
            found = comparisons.get(key.item());
        }
        if (found != null) {
            return found;
        }
        return Comparison.DEFAULT_COMPARISON;
    }
}
