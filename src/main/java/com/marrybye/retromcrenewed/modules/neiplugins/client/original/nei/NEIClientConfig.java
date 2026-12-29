package com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei;

/** Mods ask whether there is a list beside the slots, and for keys that only belong to Not Enough Items. */
import com.marrybye.retromcrenewed.modules.neiplugins.client.NeiSearch;
import com.marrybye.retromcrenewed.modules.neiplugins.client.original.nei.config.ConfigSet;

public class NEIClientConfig {

    public static ConfigSet global = new ConfigSet(null);

    public static boolean isEnabled() {
        return true;
    }

    public static boolean isHidden() {
        return false;
    }

    public static boolean isLoaded() {
        return true;
    }

    public static int getKeyBinding(String name) {
        return 0;
    }

    public static boolean isKeyHashDown(String name) {
        return false;
    }

    public static String getSearchExpression() {
        return NeiSearch.getText();
    }

    public static boolean ignorePotionOverlap() {
        return false;
    }

    public static boolean isBookmarkPanelHidden() {
        return false;
    }

    public static String getKeyName(String name) {
        return "";
    }
}
