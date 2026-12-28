package com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.config;

import java.util.HashMap;
import java.util.Map;

public class ConfigTagParent {

    private final Map<String, ConfigTag> tags = new HashMap<>();

    public ConfigTag getTag(String name) {
        return this.tags.computeIfAbsent(name, key -> new ConfigTag());
    }

    public boolean containsTag(String name) {
        return this.tags.containsKey(name);
    }
}
