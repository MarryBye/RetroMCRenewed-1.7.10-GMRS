package com.marrybye.retromcrenewed.common.client.gui.tooltip;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class IconTextTest {

    /** Letters are 6 wide, pictures 12. */
    private static List<String> wrap(String text, int width) {
        return IconText.wrap(text, width, part -> part.startsWith("{mouse") ? 12 : 6 * part.length());
    }

    @Test
    public void findsPictures() {
        assertTrue(IconText.hasIcons("Drag with " + IconText.mouse(1)));
        assertTrue(IconText.hasIcons("{pad.NORTH}"));
        assertFalse(IconText.hasIcons("{mouse.none} {} %s"));
        assertFalse(IconText.hasIcons(null));
    }

    @Test
    public void breaksLinesAtSpacesAndNeverInAPicture() {
        assertEquals(Arrays.asList("aa bb", "{mouse.left} cc"), wrap("aa bb {mouse.left} cc", 32));
        assertEquals(Arrays.asList("aaaa", "{mouse.left}aa", "aa"), wrap("aaaa{mouse.left}aaaa", 24));
        assertEquals(Arrays.asList("a", "", "b"), wrap("a\n\nb", 60));
    }

    @Test
    public void keepsTheColourOnTheNextLine() {
        assertEquals(Arrays.asList("§6aa", "§6bb"), wrap("§6aa bb", 12));
    }

    /** However little room there is, it comes to an end. */
    @Test
    public void endsWithoutRoom() {
        assertEquals(Arrays.asList("{mouse.right}", "a", "b"), wrap("{mouse.right}ab", 1));
    }
}
