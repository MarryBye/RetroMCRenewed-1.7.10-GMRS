package com.marrybye.retromcrenewed.common.text;

/** The formatting codes of 1.7.10 inside of a text. */
public final class FormatCodes {

    private static final char CODE = '§';
    private static final String RESET = "§r";

    private FormatCodes() {}

    /** The codes that are in effect after the text. */
    public static String last(String text) {
        String color = "";
        StringBuilder styles = new StringBuilder();
        for (int i = text.indexOf(CODE); i >= 0 && i + 1 < text.length(); i = text.indexOf(CODE, i + 2)) {
            char code = Character.toLowerCase(text.charAt(i + 1));
            boolean isColor = code >= '0' && code <= '9' || code >= 'a' && code <= 'f';
            if (isColor || code == 'r') {
                color = isColor ? "" + CODE + code : "";
                styles.setLength(0);
            } else if (code >= 'k' && code <= 'o') styles.append(CODE)
                .append(code);
        }
        return color + styles;
    }

    /**
     * Angelica and Hodgepodge make a colour of "&c", also in the names of commands and mobs. This puts the codes that
     * are in effect anyway between the two letters, so that the text looks the same with and without these mods.
     */
    public static String protect(String text) {
        return protect(text, "");
    }

    /** @param format the codes that are in effect before the text */
    public static String protect(String text, String format) {
        int next = text.indexOf('&');
        if (next < 0) return text;
        StringBuilder result = new StringBuilder(text.length() + 8);
        int done = 0;
        for (; next >= 0; next = text.indexOf('&', next + 1)) {
            result.append(text, done, next + 1);
            String current = last(format + result);
            result.append(current.isEmpty() ? RESET : current);
            done = next + 1;
        }
        return result.append(text, done, text.length())
            .toString();
    }
}
