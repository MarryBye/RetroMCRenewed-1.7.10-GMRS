package com.marrybye.retromcrenewed.common.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class CacheFilesTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void filesAreBesideTheConfig() {
        File file = CacheFiles.get(this.folder.getRoot(), "ores/a.dat");
        assertEquals(new File(this.folder.getRoot(), "cache/retromcrenewed/ores/a.dat"), file);
        assertTrue(
            file.getParentFile()
                .isDirectory());
    }
}
