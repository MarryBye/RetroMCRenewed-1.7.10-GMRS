package com.marrybye.retromcrenewed.common.registry;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/** The mods that were merged into this one. Their worlds and configs are carried over. */
public final class LegacyNames {

    /** The first mod wins where two of them had a block of the same name. */
    public static final List<String> MOD_IDS = Collections.unmodifiableList(
        Arrays.asList(
            "oceansandcaves",
            "villagertradesbackport",
            "combatbackport",
            "fortuneores",
            "snowfall",
            "passableleaves",
            "easytweaks",
            "skinrestorerretro"));

    private static final Pattern PREFIX = Pattern.compile("\\b(?:" + String.join("|", MOD_IDS) + "):");

    private LegacyNames() {}

    /** Replaces the mod id in the registry names of a text. */
    public static String rewrite(String text) {
        return PREFIX.matcher(text)
            .replaceAll(RetroMCRenewed.MODID + ":");
    }
}
