package com.marrybye.retromcrenewed.bridges.mods.options;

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
public final class AngelicaOptions {

    private static final String CONFIG = "com.gtnewhorizons.angelica.config.AngelicaConfig";

    private AngelicaOptions() {}

    /**
     * Whether texts are drawn by Angelica. Has to come after it has read its config and before it chooses its mixins.
     */
    public static boolean drawsTexts() {
        if (Launch.classLoader.findResource(CONFIG.replace('.', '/') + ".class") == null) return false;
        File configDir = new File(Launch.minecraftHome == null ? new File(".") : Launch.minecraftHome, "config");
        try {
            Class<?> type = Class.forName(CONFIG, true, Launch.classLoader);
            boolean enabled = type.getField("enableFontRenderer")
                .getBoolean(null);
            if (!enabled || has(configDir, "angelica-modules.cfg", "enableFontRenderer", false)) return false;
            if (!shouldDisableAngelicaFont(configDir)) return true;
            type.getField("enableFontRenderer")
                .setBoolean(null, false);
            LogManager.getLogger("RetroMC Renewed")
                .info("Turned off the font renderer of Angelica, because its option for the modern font is off");
            return false;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            // Another version of Angelica.
            return !has(configDir, "angelica-modules.cfg", "enableFontRenderer", false);
        }
    }

    static boolean shouldDisableAngelicaFont(File configDir) {
        return has(configDir, "angelica.cfg", "enableModernFont", false)
            && !has(configDir, "angelica.cfg", "enableCustomFont", true)
            && !has(configDir, "retromcrenewed/text.cfg", "modernFont", false);
    }

    /** The configs are not loaded yet when the mixins are chosen. */
    static boolean has(File configDir, String file, String option, boolean value) {
        File config = new File(configDir, file);
        if (!config.isFile()) return false;
        try {
            String text = new String(Files.readAllBytes(config.toPath()), StandardCharsets.UTF_8);
            return Pattern.compile("B:\"?" + option + "\"?\\s*=\\s*" + value)
                .matcher(text)
                .find();
        } catch (IOException e) {
            return false;
        }
    }
}
