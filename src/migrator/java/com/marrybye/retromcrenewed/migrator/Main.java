package com.marrybye.retromcrenewed.migrator;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.marrybye.retromcrenewed.migrator.WorldMigrator.Log;

/**
 * Converts worlds of the separate mods, and of older versions of this one, without the game:
 * {@code java -jar RetroMCRenewed-...-migrator.jar <world folder or zip>}. Without an argument it opens a window.
 */
public final class Main {

    private Main() {}

    public static void main(String[] arguments) throws IOException {
        if (arguments.length == 0 && !GraphicsEnvironment.isHeadless()) {
            Window.open(Table.load());
            return;
        }
        if (arguments.length == 0) {
            System.out.println(Messages.get("usage"));
            return;
        }
        Archive archive = new Archive(Table.load(), new Log() {

            @Override
            public void print(String key, Object... values) {
                System.out.println(Messages.get(key, values));
            }

            @Override
            public void setProgress(int done, int all) {}
        });
        boolean failed = false;
        for (String argument : arguments) {
            System.out.println(argument);
            try {
                Path result = archive.convert(Paths.get(argument));
                System.out.println(result == null ? Messages.get("nothing") : Messages.get("result", result));
            } catch (IOException | RuntimeException e) {
                System.out.println(Messages.get("failed", e.getMessage()));
                failed = true;
            }
        }
        if (failed) System.exit(1);
    }
}
