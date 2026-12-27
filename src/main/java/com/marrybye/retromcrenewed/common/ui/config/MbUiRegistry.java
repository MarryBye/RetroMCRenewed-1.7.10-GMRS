package com.marrybye.retromcrenewed.common.ui.config;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** The options of the modules that the config screen shows. */
public final class MbUiRegistry {

    private static final Map<OptionGroup, List<MbConfigScreenProvider>> PROVIDERS = new EnumMap<>(OptionGroup.class);

    private MbUiRegistry() {}

    public static void register(MbConfigScreenProvider provider) {
        register(OptionGroup.GENERAL, provider);
    }

    /** The screen lists the modules of a group in the order of these calls. */
    public static void register(OptionGroup group, MbConfigScreenProvider provider) {
        PROVIDERS.computeIfAbsent(group, key -> new ArrayList<>())
            .add(provider);
    }

    /** One screen with the options of all modules. */
    public static MbConfigScreenBuilder build() {
        MbConfigScreenBuilder screen = new MbConfigScreenBuilder("", "config.retromcrenewed.title");
        PROVIDERS.forEach(
            (group, providers) -> providers
                .forEach(provider -> screen.include(group, build(provider), provider.getIcon())));
        return screen.skipSingleModules();
    }

    public static MbConfigScreenBuilder build(MbConfigScreenProvider provider) {
        MbConfigScreenBuilder screen = new MbConfigScreenBuilder(provider.getModule(), provider.getTitleKey());
        provider.build(screen);
        return screen;
    }
}
