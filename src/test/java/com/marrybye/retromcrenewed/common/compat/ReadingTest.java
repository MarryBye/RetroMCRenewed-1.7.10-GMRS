package com.marrybye.retromcrenewed.common.compat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ReadingTest {

    public static class Parent {

        private final String hidden = "from the parent";
        static final int SHARED = 7;

        public String join(String text, int number) {
            return text + number;
        }

        public String join(String text, String other) {
            return text + other;
        }
    }

    public static class Child extends Parent {
    }

    @Test
    public void readsPrivateFieldsOfParents() {
        assertEquals("from the parent", Reading.get(new Child(), "hidden"));
        assertEquals((Integer) 7, Reading.getStatic(Parent.class.getName(), "SHARED"));
    }

    @Test
    public void choosesTheMethodByItsArguments() {
        assertEquals("a1", Reading.call(new Child(), "join", "a", 1));
        assertEquals("ab", Reading.call(new Child(), "join", "a", "b"));
    }

    @Test(expected = IllegalStateException.class)
    public void saysWhatIsMissing() {
        Reading.get(new Child(), "nothing");
    }

    @Test
    public void numbersFitOnlyNumbers() {
        assertTrue(Reading.fits(new Class<?>[] { int.class, Object.class }, 1, null));
        assertTrue(Reading.fits(new Class<?>[] { boolean.class, double.class }, false, 1.0D));
        assertFalse(Reading.fits(new Class<?>[] { int.class }, "1"));
        assertFalse(Reading.fits(new Class<?>[] { int.class }));
    }
}
