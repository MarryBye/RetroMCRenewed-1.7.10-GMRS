package com.marrybye.retromcrenewed.bridges.mods.options;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.launchwrapper.Launch;

import org.apache.logging.log4j.LogManager;

/**
 * Options of other mods that change the same things as this mod. Two versions of one thing break each other, so theirs
 * are turned off while the game runs, whatever the config says. The config itself stays.
 * <p>
 * This runs before the game, so nothing here may touch a class of the game or of a module.
 */
public final class ModOptions {

    private ModOptions() {}

    /** Before the first class of the game is loaded. */
    public static void prepare() {
        Launch.classLoader.registerTransformer(BugTorchOptions.class.getName());
        turnOff();
    }

    /**
     * Every mod reads its config at another time, so this is called again before the mixins are chosen and before the
     * mods start.
     */
    public static void turnOff() {
        HodgepodgeOptions.turnOff();
        ArchaicFixOptions.turnOff();
        FoamFixOptions.turnOff();
    }

    /** Null if the mod is not there, or another version of it. */
    static Class<?> find(String name) {
        if (Launch.classLoader.findResource(name.replace('.', '/') + ".class") == null) return null;
        try {
            return Class.forName(name, true, Launch.classLoader);
        } catch (ClassNotFoundException | LinkageError e) {
            return null;
        }
    }

    /** @param settings the object that has the options, or null if they are static */
    static void turnOff(String mod, Class<?> type, Object settings, String... options) {
        if (type == null) return;
        List<String> changed = new ArrayList<>();
        for (String option : options) {
            try {
                Field field = type.getField(option);
                if (!field.getBoolean(settings)) continue;
                field.setBoolean(settings, false);
                changed.add(option);
            } catch (ReflectiveOperationException | RuntimeException e) {
                // Not every version has every option.
            }
        }
        if (!changed.isEmpty()) report(mod, changed);
    }

    static void report(String mod, List<String> changed) {
        LogManager.getLogger("RetroMC Renewed")
            .info("Turned off in {}, because this mod does it: {}", mod, String.join(", ", changed));
    }
}
