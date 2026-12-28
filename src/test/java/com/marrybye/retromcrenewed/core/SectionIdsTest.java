package com.marrybye.retromcrenewed.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.Test;

public class SectionIdsTest {

    @Test
    public void everyIdComesBack() {
        NBTTagCompound section = new NBTTagCompound();
        section.setByteArray("Blocks", new byte[4096]);
        SectionIds ids = new SectionIds(section);
        ids.set(17, 200);
        assertFalse("small ids need no more arrays", section.hasKey("Add"));
        ids.set(300, 4095);
        assertFalse("vanilla worlds stay as they are", section.hasKey("BlocksB2Hi"));
        ids.set(4095, 5000);
        assertTrue(section.hasKey("BlocksB2Hi"));
        SectionIds read = new SectionIds(section);
        assertEquals(200, read.get(17));
        assertEquals(4095, read.get(300));
        assertEquals(5000, read.get(4095));
        read.set(4095, 3);
        assertEquals("nothing of the old id is left", 3, new SectionIds(section).get(4095));
    }
}
