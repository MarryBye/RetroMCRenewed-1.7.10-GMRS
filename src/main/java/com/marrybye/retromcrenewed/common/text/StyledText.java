package com.marrybye.retromcrenewed.common.text;

import java.util.Arrays;

/**
 * A text in which every letter has a {@link TextStyle}. The formatting codes that 1.7.10 saves and draws are only made
 * at the end, so an editor never has to step over them. It does not change; every method returns a new one.
 */
public final class StyledText {

    public static final StyledText EMPTY = new StyledText("", new int[0]);

    public final String plain;
    private final int[] styles;

    private StyledText(String plain, int[] styles) {
        this.plain = plain;
        this.styles = styles;
    }

    public static StyledText of(String plain, int style) {
        int[] styles = new int[plain.length()];
        Arrays.fill(styles, style);
        return new StyledText(plain, styles);
    }

    /** Reads a text with formatting codes. */
    public static StyledText parse(String codes) {
        if (codes.indexOf('\u00a7') < 0) return of(codes, TextStyle.NONE);
        StringBuilder plain = new StringBuilder();
        int[] styles = new int[codes.length()];
        int style = TextStyle.NONE;
        for (int i = 0; i < codes.length(); i++) {
            char c = codes.charAt(i);
            if (c != '\u00a7') {
                styles[plain.length()] = style;
                plain.append(c);
            } else if (++i < codes.length()) {
                int next = TextStyle.apply(style, codes.charAt(i));
                if (next >= 0) style = next;
                int hex = TextStyle.getHexBefore(codes, i + 1);
                if (hex >= 0) style = TextStyle.withColor(TextStyle.NONE, hex);
            }
        }
        return new StyledText(plain.toString(), Arrays.copyOf(styles, plain.length()));
    }

    public int length() {
        return this.styles.length;
    }

    public int getStyle(int index) {
        return this.styles[index];
    }

    public StyledText substring(int begin, int end) {
        return new StyledText(this.plain.substring(begin, end), Arrays.copyOfRange(this.styles, begin, end));
    }

    public StyledText replace(int begin, int end, StyledText with) {
        int[] result = new int[this.length() - (end - begin) + with.length()];
        System.arraycopy(this.styles, 0, result, 0, begin);
        System.arraycopy(with.styles, 0, result, begin, with.length());
        System.arraycopy(this.styles, end, result, begin + with.length(), this.length() - end);
        return new StyledText(this.plain.substring(0, begin) + with.plain + this.plain.substring(end), result);
    }

    /** Turns flags on or off. */
    public StyledText withFlag(int begin, int end, int flag, boolean on) {
        int[] result = this.styles.clone();
        for (int i = begin; i < end; i++) result[i] = on ? result[i] | flag : result[i] & ~flag;
        return new StyledText(this.plain, result);
    }

    /** @param rgb -1 for the colour that the whole text has */
    public StyledText withColor(int begin, int end, int rgb) {
        return this.withGradient(begin, end, rgb, rgb);
    }

    /** From the colour of the first letter to that of the last one. */
    public StyledText withGradient(int begin, int end, int from, int to) {
        int[] result = this.styles.clone();
        for (int i = begin; i < end; i++) {
            float part = end - begin < 2 ? 0 : (float) (i - begin) / (end - begin - 1);
            result[i] = from < 0 ? TextStyle.withoutColor(result[i])
                : TextStyle.withColor(result[i], mix(from, to, part));
        }
        return new StyledText(this.plain, result);
    }

    private static int mix(int from, int to, float part) {
        int result = 0;
        for (int shift = 16; shift >= 0; shift -= 8) {
            int first = from >> shift & 255;
            result |= Math.round(first + ((to >> shift & 255) - first) * part) << shift;
        }
        return result;
    }

    public StyledText withoutStyles(int begin, int end) {
        int[] result = this.styles.clone();
        Arrays.fill(result, begin, end, TextStyle.NONE);
        return new StyledText(this.plain, result);
    }

    /** Whether all letters have the flag. */
    public boolean has(int begin, int end, int flag) {
        for (int i = begin; i < end; i++) if (!TextStyle.has(this.styles[i], flag)) return false;
        return begin < end;
    }

    public String toCodes() {
        return this.toCodes(0, this.length());
    }

    /** A part of the text that can be drawn on its own. */
    public String toCodes(int begin, int end) {
        StringBuilder text = new StringBuilder(end - begin);
        int style = TextStyle.NONE;
        for (int i = begin; i < end; i++) {
            TextStyle.appendCodes(text, style, this.styles[i]);
            style = this.styles[i];
            text.append(this.plain.charAt(i));
        }
        return text.toString();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof StyledText text && text.plain.equals(this.plain)
            && Arrays.equals(text.styles, this.styles);
    }

    @Override
    public int hashCode() {
        return 31 * this.plain.hashCode() + Arrays.hashCode(this.styles);
    }

    @Override
    public String toString() {
        return this.toCodes();
    }
}
