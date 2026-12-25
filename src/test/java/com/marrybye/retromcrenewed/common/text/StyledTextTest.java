package com.marrybye.retromcrenewed.common.text;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StyledTextTest {

    @Test
    public void codesStayTheSame() {
        for (String codes : new String[] { "", "plain", "\u00a7cred\u00a7l bold", "\u00a7oa\u00a7rb",
            "\u00a7x\u00a71\u00a72\u00a73\u00a7a\u00a7b\u00a7chex" }) {
            assertEquals(
                codes,
                StyledText.parse(codes)
                    .toCodes());
        }
    }

    @Test
    public void colourEndsOtherStyles() {
        StyledText text = StyledText.parse("\u00a7la\u00a7cb");
        assertTrue(text.has(0, 1, TextStyle.BOLD));
        assertEquals(TextStyle.withColor(TextStyle.NONE, 0xFF5555), text.getStyle(1));
    }

    @Test
    public void paletteIsThatOfTheGame() {
        assertEquals(0xFFAA00, TextStyle.getPaletteColor(6));
        assertEquals(0xAAAAAA, TextStyle.getPaletteColor(7));
        assertEquals(0x55FF55, TextStyle.getPaletteColor(10));
    }

    @Test
    public void flagsCanBeTakenBack() {
        StyledText text = StyledText.of("abc", TextStyle.NONE);
        StyledText bold = text.withFlag(1, 2, TextStyle.BOLD, true);
        assertEquals("a\u00a7lb\u00a7rc", bold.toCodes());
        assertEquals(text, bold.withFlag(0, 3, TextStyle.BOLD, false));
    }

    @Test
    public void gradientReachesBothEnds() {
        StyledText text = StyledText.of("abc", TextStyle.NONE)
            .withGradient(0, 3, 0x000000, 0x0000FE);
        assertEquals(0x000000, text.getStyle(0) & TextStyle.RGB);
        assertEquals(0x00007F, text.getStyle(1) & TextStyle.RGB);
        assertEquals(0x0000FE, text.getStyle(2) & TextStyle.RGB);
    }

    @Test
    public void nextLineGoesOnWithTheStyle() {
        assertEquals("\u00a7c\u00a7l", TextStyle.getCodesAfter("\u00a7c\u00a7lword"));
        assertEquals("", TextStyle.getCodesAfter("\u00a7cword\u00a7r"));
        String hex = "\u00a7x\u00a71\u00a72\u00a73\u00a7a\u00a7b\u00a7c";
        assertEquals(hex, TextStyle.getCodesAfter(hex + "word"));
    }
}
