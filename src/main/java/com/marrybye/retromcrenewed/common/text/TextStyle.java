package com.marrybye.retromcrenewed.common.text;

/**
 * The style of one letter in a single number: the lower 24 bits are the colour, then follow the flags. 0 is a letter
 * with the colour that the whole text has.
 */
public final class TextStyle {

    public static final int NONE = 0;
    /** Whether the lower bits are a colour. */
    public static final int COLORED = 1 << 24;
    public static final int OBFUSCATED = 1 << 25;
    public static final int BOLD = 1 << 26;
    public static final int STRIKETHROUGH = 1 << 27;
    public static final int UNDERLINED = 1 << 28;
    public static final int ITALIC = 1 << 29;

    public static final int RGB = 0xFFFFFF;
    /** Color and its bits. */
    private static final int COLOR_MASK = COLORED | RGB;
    /** In the order of the codes from k to o. */
    private static final int[] FLAGS = { OBFUSCATED, BOLD, STRIKETHROUGH, UNDERLINED, ITALIC };

    /** The colours of the codes from 0 to f. */
    private static final int[] PALETTE = new int[16];

    static {
        for (int i = 0; i < PALETTE.length; i++) {
            int light = (i >> 3 & 1) * 85;
            int red = (i >> 2 & 1) * 170 + light + (i == 6 ? 85 : 0);
            PALETTE[i] = red << 16 | (i >> 1 & 1) * 170 + light << 8 | (i & 1) * 170 + light;
        }
    }

    private TextStyle() {}

    public static int withColor(int style, int rgb) {
        return style & ~COLOR_MASK | COLORED | rgb & RGB;
    }

    public static int withoutColor(int style) {
        return style & ~COLOR_MASK;
    }

    public static boolean has(int style, int flag) {
        return (style & flag) != 0;
    }

    /** The colour of the code with this number, from 0 to 15. */
    public static int getPaletteColor(int index) {
        return PALETTE[index & 15];
    }

    /** What a code of 1.7.10 does with the style before it, or -1 if it is none. */
    static int apply(int style, char code) {
        char lower = Character.toLowerCase(code);
        if (lower == 'r') return NONE;
        if (lower >= 'k' && lower <= 'o') return style | FLAGS[lower - 'k'];
        int digit = Character.digit(lower, 16);
        // A colour ends all other styles.
        return digit < 0 ? -1 : withColor(NONE, PALETTE[digit]);
    }

    /** Appends the codes that lead from one style to the next. */
    static void appendCodes(StringBuilder text, int from, int to) {
        if (from == to) return;
        boolean lost = (from & ~to & ~RGB) != 0;
        if (lost || (from & COLOR_MASK) != (to & COLOR_MASK)) {
            if (has(to, COLORED)) appendColor(text, to & RGB);
            else text.append("\u00a7r");
            from = NONE;
        }
        for (int i = 0; i < FLAGS.length; i++) {
            if (has(to & ~from, FLAGS[i])) text.append('\u00a7')
                .append((char) ('k' + i));
        }
    }

    private static void appendColor(StringBuilder text, int rgb) {
        for (int i = 0; i < PALETTE.length; i++) {
            if (PALETTE[i] != rgb) continue;
            text.append('\u00a7')
                .append(Character.forDigit(i, 16));
            return;
        }
        text.append("\u00a7x");
        for (int shift = 20; shift >= 0; shift -= 4) text.append('\u00a7')
            .append(Character.forDigit(rgb >> shift & 15, 16));
    }

    /**
     * Colours outside of the palette are written like servers have done it since 1.16, a code x and one code for each
     * digit. A game that does not know them shows the last digit.
     *
     * @param end right after the code of the last digit
     * @return the colour, or -1 if there is no such colour before this place
     */
    public static int getHexBefore(CharSequence text, int end) {
        int start = end - HEX_LENGTH;
        if (start < 0 || text.charAt(start) != '\u00a7' || (text.charAt(start + 1) | 32) != 'x') return -1;
        int rgb = 0;
        for (int i = start + 2; i < end; i += 2) {
            int digit = Character.digit(text.charAt(i + 1), 16);
            if (text.charAt(i) != '\u00a7' || digit < 0) return -1;
            rgb = rgb << 4 | digit;
        }
        return rgb;
    }

    static final int HEX_LENGTH = 14;

    /** The codes that still hold at the end of a text, for the next line. */
    public static String getCodesAfter(String text) {
        if (text.indexOf('\u00a7') < 0) return "";
        int style = NONE;
        for (int i = text.indexOf('\u00a7'); i >= 0 && i + 1 < text.length(); i = text.indexOf('\u00a7', i + 2)) {
            int next = apply(style, text.charAt(i + 1));
            if (next >= 0) style = next;
            int hex = getHexBefore(text, i + 2);
            if (hex >= 0) style = withColor(NONE, hex);
        }
        StringBuilder codes = new StringBuilder();
        appendCodes(codes, NONE, style);
        return codes.toString();
    }
}
