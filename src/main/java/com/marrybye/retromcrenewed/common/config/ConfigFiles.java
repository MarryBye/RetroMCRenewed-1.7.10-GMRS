package com.marrybye.retromcrenewed.common.config;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.registry.LegacyNames;

/** Places of the config files. */
public final class ConfigFiles {

    private ConfigFiles() {}

    static File file(File configDirectory, String module) {
        return new File(new File(configDirectory, RetroMCRenewed.MODID), module + ".cfg");
    }

    static File legacyFile(File configDirectory, String modId) {
        return new File(configDirectory, modId + ".cfg");
    }

    /** The config of a module. While it is missing, the file of the mod it was before the merge is copied. */
    public static File get(File configDirectory, String module, String legacyModId) {
        File file = file(configDirectory, module);
        File legacy = legacyFile(configDirectory, legacyModId);
        if (!file.exists() && legacy.isFile()) {
            try {
                Files.createDirectories(
                    file.getParentFile()
                        .toPath());
                String text = new String(Files.readAllBytes(legacy.toPath()), StandardCharsets.UTF_8);
                Files.write(
                    file.toPath(),
                    LegacyNames.rewrite(text)
                        .getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new IllegalStateException("Cannot copy " + legacy + " to " + file, e);
            }
        }
        return file;
    }
}
