package com.marrybye.retromcrenewed.modules.neiplugins.client.original.lib.util;

import net.minecraft.util.StatCollector;

public class LangProxy {

    public final String namespace;

    public LangProxy(String namespace) {
        this.namespace = namespace + ".";
    }

    public String translate(String key) {
        return StatCollector.translateToLocal(this.namespace + key);
    }

    public String translate(String key, Object... values) {
        return StatCollector.translateToLocalFormatted(this.namespace + key, values);
    }
}
