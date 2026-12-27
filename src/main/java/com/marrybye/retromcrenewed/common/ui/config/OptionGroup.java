package com.marrybye.retromcrenewed.common.ui.config;

import java.util.Locale;

import com.marrybye.retromcrenewed.common.ui.widget.UiIcon;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;

/** The first level of the config screen, in its order. Below it are the modules, and below them their categories. */
public enum OptionGroup {

    GENERAL(UiIcons.SETTINGS),
    INTERFACE(UiIcons.LAYERS),
    EQUIPMENT(UiIcons.DIAMOND_SWORD),
    MOBS(UiIcons.PORKCHOP),
    BLOCKS(UiIcons.CRAFTING_TABLE),
    WORLD(UiIcons.TERRAIN),
    /** On its own because of its thousands of options. */
    ORES(UiIcons.DIAMOND_ORE),
    /** The categories "ids" of all modules: only for packs in which numbers collide. */
    IDS(UiIcons.TUNE);

    final UiIcon icon;

    OptionGroup(UiIcon icon) {
        this.icon = icon;
    }

    String id() {
        return "group." + name().toLowerCase(Locale.ROOT);
    }

    String labelKey() {
        return "config.retromcrenewed." + id();
    }
}
