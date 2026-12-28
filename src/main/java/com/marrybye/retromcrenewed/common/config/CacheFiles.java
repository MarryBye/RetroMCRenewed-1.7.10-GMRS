package com.marrybye.retromcrenewed.common.config;

import java.io.File;

import com.marrybye.retromcrenewed.RetroMCRenewed;

import cpw.mods.fml.common.Loader;

/**
 * Files that the mod can make again, or that change while playing. They are not below {@code config}, where packs that
 * update themselves would see a change each time.
 */
public final class CacheFiles {

    private CacheFiles() {}

    /** {@code cache/retromcrenewed/<name>} in the folder of the game. The folder is there afterwards. */
    public static File get(String name) {
        return get(
            Loader.instance()
                .getConfigDir()
                .getAbsoluteFile()
                .getParentFile(),
            name);
    }

    static File get(File gameDirectory, String name) {
        File file = new File(gameDirectory, "cache/" + RetroMCRenewed.MODID + "/" + name);
        file.getParentFile()
            .mkdirs();
        return file;
    }

    /** The same for a file that was somewhere else before. It is moved. */
    public static File get(String name, File old) {
        File file = get(name);
        if (!file.exists() && old.isFile()) old.renameTo(file);
        return file;
    }
}
