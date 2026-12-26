package com.marrybye.retromcrenewed.core;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.regex.Pattern;

import net.minecraft.launchwrapper.Launch;

import org.apache.logging.log4j.LogManager;

/**
 * Angelica draws all texts itself and has the font of 26.4 as an option. Without that option its renderer is turned off
 * while our font is on, so that the one of the text module takes its place. A font of the system that the player has
 * chosen there stays.
 */
final class AngelicaOverride {

    private static final String CONFIG = "com.gtnewhorizons.angelica.config.AngelicaConfig";

    private AngelicaOverride() {}

    /**
     * Whether texts are drawn by Angelica. Has to come after it has read its config and before it chooses its mixins.
     */
    static boolean drawsTexts() {
        if (Launch.classLoader.findResource(CONFIG.replace('.', '/') + ".class") == null) return false;
        try {
            Class<?> type = Class.forName(CONFIG, true, Launch.classLoader);
            if (!type.getField("enableFontRenderer")
                .getBoolean(null)) return false;
            if (!has("angelica.cfg", "enableModernFont", false) || has("angelica.cfg", "enableCustomFont", true)
                || has("retromcrenewed/text.cfg", "modernFont", false)) return true;
            type.getField("enableFontRenderer")
                .setBoolean(null, false);
            LogManager.getLogger("RetroMC Renewed")
                .info("Turned off the font renderer of Angelica, because its option for the modern font is off");
            return false;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            // Another version of Angelica.
            return true;
        }
    }

    /** The configs are not loaded yet when the mixins are chosen. */
    private static boolean has(String file, String option, boolean value) {
        File config = new File(Launch.minecraftHome == null ? new File(".") : Launch.minecraftHome, "config/" + file);
        if (!config.isFile()) return false;
        try {
            String text = new String(Files.readAllBytes(config.toPath()), StandardCharsets.UTF_8);
            return Pattern.compile("B:\"?" + option + "\"?=" + value)
                .matcher(text)
                .find();
        } catch (IOException e) {
            return false;
        }
    }
}
