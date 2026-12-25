package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.io.File;
import java.io.IOException;

import net.minecraft.util.Util;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

final class Folders {

    private static final Logger LOG = LogManager.getLogger("Folders");

    private Folders() {}

    /** Shows it in the file manager. AWT is avoided, because it does not work together with LWJGL on every system. */
    static void open(File folder) {
        String program = switch (Util.getOSType()) {
            case WINDOWS -> "explorer.exe";
            case OSX -> "/usr/bin/open";
            default -> "xdg-open";
        };
        try {
            new ProcessBuilder(program, folder.getAbsolutePath()).start();
        } catch (IOException e) {
            LOG.warn("Could not open the folder {}", folder, e);
        }
    }
}
