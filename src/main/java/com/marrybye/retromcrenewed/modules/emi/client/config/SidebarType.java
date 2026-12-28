package com.marrybye.retromcrenewed.modules.emi.client.config;

import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.shim.util.Formatting;
import com.marrybye.retromcrenewed.modules.emi.client.EmiPort;

public enum SidebarType implements ConfigEnum {

    NONE("none", 0, 0),
    INDEX("index", 0, 146),
    CRAFTABLES("craftables", 16, 146),
    FAVORITES("favorites", 32, 146),
    LOOKUP_HISTORY("lookup-history", 80, 146),
    CRAFT_HISTORY("craft-history", 64, 146),
    EMPTY("empty", 96, 146),;

    private final String name;
    public final int u, v;

    private SidebarType(String name, int u, int v) {
        this.name = name;
        this.u = u;
        this.v = v;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Text getText() {
        return EmiPort.translatable("emi.sidebar.type." + name.replace("-", "_"));
    }

    public Text getDescription() {
        return EmiPort.translatable("emi.sidebar.type." + name.replace("-", "_") + ".description")
            .formatted(Formatting.GRAY);
    }

    public static SidebarType fromName(String name) {
        for (SidebarType type : values()) {
            if (type.getName()
                .equals(name)) {
                return type;
            }
        }
        return NONE;
    }
}
