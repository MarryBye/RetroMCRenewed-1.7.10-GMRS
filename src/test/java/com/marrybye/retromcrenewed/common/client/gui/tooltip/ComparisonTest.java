package com.marrybye.retromcrenewed.common.client.gui.tooltip;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.Test;

public class ComparisonTest {

    private static Map<String, Double> values(Object... pairs) {
        Map<String, Double> values = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) values.put((String) pairs[i], ((Number) pairs[i + 1]).doubleValue());
        return values;
    }

    @Test
    public void onlyDifferencesAreTold() {
        Map<String, Double> differences = Comparison
            .subtract(values("Armor", 8, "Durability", 500), values("Armor", 6, "Durability", 500, "Speed%", 10));
        assertEquals(values("Armor", 2, "Speed%", -10), differences);
    }

    @Test
    public void linesHaveASignAndAColour() {
        assertEquals("§a+2 Armor", Comparison.format("Armor", 2));
        assertEquals("§c-0.5 Damage", Comparison.format("Damage", -0.5));
        assertTrue(
            Comparison.format("Speed%", 10)
                .endsWith("+10% Speed"));
    }
}
