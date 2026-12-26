package com.marrybye.retromcrenewed.common.ui.config;

import java.util.ArrayList;
import java.util.List;

/** The options of the modules that the config screen shows. */
public final class MbUiRegistry {

    private static final List<MbConfigScreenProvider> PROVIDERS = new ArrayList<>();

    private MbUiRegistry() {}

    /** The screen lists the modules in the order of these calls. */
    public static void register(MbConfigScreenProvider provider) {
        PROVIDERS.add(provider);
    }

    /** One screen with a category for every module. */
    public static MbConfigScreenBuilder build() {
        MbConfigScreenBuilder screen = new MbConfigScreenBuilder("", "config.retromcrenewed.title");
        for (MbConfigScreenProvider provider : PROVIDERS) {
            MbConfigScreenBuilder module = build(provider);
            screen.include(module, provider.getIcon());
        }
        return screen;
    }

    public static MbConfigScreenBuilder build(MbConfigScreenProvider provider) {
        MbConfigScreenBuilder screen = new MbConfigScreenBuilder(provider.getModule(), provider.getTitleKey());
        provider.build(screen);
        return screen;
    }
}
