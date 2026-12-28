package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.util.Locale;

/** Numbers as people read them. */
public final class Numbers {

    private Numbers() {}

    public static String range(int min, int max) {
        return min == max ? String.valueOf(min) : min + "-" + max;
    }

    /** Small chances need more digits than large ones. */
    public static String percent(double chance) {
        double percent = chance * 100;
        if (percent >= 9.95D) return Math.round(percent) + "%";
        return trim(String.format(Locale.ROOT, percent >= 0.095D ? "%.1f" : "%.2f", percent)) + "%";
    }

    public static String count(double count) {
        return trim(String.format(Locale.ROOT, count >= 10 ? "%.0f" : count >= 0.095D ? "%.1f" : "%.3f", count));
    }

    private static String trim(String number) {
        return number.contains(".") ? number.replaceFirst("0+$", "")
            .replaceFirst("\\.$", "") : number;
    }
}
