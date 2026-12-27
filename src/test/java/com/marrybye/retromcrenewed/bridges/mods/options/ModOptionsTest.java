package com.marrybye.retromcrenewed.bridges.mods.options;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import com.google.common.io.ByteStreams;

public class ModOptionsTest {

    @Rule
    public final TemporaryFolder temp = new TemporaryFolder();

    public static final class Config {

        public static boolean ours = true;
        public static boolean theirs = true;
        public boolean object = true;
    }

    @Test
    public void onlyNamedOptionsAreTurnedOff() {
        Config.ours = Config.theirs = true;
        Config settings = new Config();
        ModOptions.turnOff("Test", Config.class, null, "ours", "missing");
        ModOptions.turnOff("Test", Config.class, settings, "object");
        assertFalse(Config.ours);
        assertTrue(Config.theirs);
        assertFalse(settings.object);
    }

    @Test
    public void configOfBugTorchOnlyStoresFalse() throws Exception {
        String name = FakeBugTorch.class.getName();
        byte[] bytes;
        try (InputStream in = FakeBugTorch.class.getResourceAsStream("FakeBugTorch.class")) {
            bytes = ByteStreams.toByteArray(in);
        }
        byte[] changed = BugTorchOptions.turnOff(bytes);
        Class<?> type = new ClassLoader(null) {

            Class<?> define() {
                return this.defineClass(name, changed, 0, changed.length);
            }
        }.define();
        type.getMethod("load", boolean.class)
            .invoke(null, true);
        assertFalse(
            type.getField("enableFloatingTrapDoors")
                .getBoolean(null));
        assertTrue(
            type.getField("fixBlockSounds")
                .getBoolean(null));
    }

    @Test
    public void angelicaOverrideDisablesAngelicaWhenModernFontIsOff() throws IOException {
        File dir = this.temp.newFolder("config");
        write(dir, "angelica.cfg", "B:enableModernFont=false\nB:enableCustomFont=false\n");
        write(dir, "retromcrenewed/text.cfg", "B:modernFont=true\n");
        assertTrue(AngelicaOptions.shouldDisableAngelicaFont(dir));
    }

    @Test
    public void angelicaOverrideKeepsAngelicaWhenItsModernFontIsOn() throws IOException {
        File dir = this.temp.newFolder("config");
        write(dir, "angelica.cfg", "B:enableModernFont=true\nB:enableCustomFont=false\n");
        write(dir, "retromcrenewed/text.cfg", "B:modernFont=true\n");
        assertFalse(AngelicaOptions.shouldDisableAngelicaFont(dir));
    }

    @Test
    public void angelicaOverrideKeepsAngelicaCustomSystemFont() throws IOException {
        File dir = this.temp.newFolder("config");
        write(dir, "angelica.cfg", "B:enableModernFont=false\nB:enableCustomFont=true\n");
        write(dir, "retromcrenewed/text.cfg", "B:modernFont=true\n");
        assertFalse(AngelicaOptions.shouldDisableAngelicaFont(dir));
    }

    @Test
    public void angelicaOverrideRespectsOurModernFontDisabled() throws IOException {
        File dir = this.temp.newFolder("config");
        write(dir, "angelica.cfg", "B:enableModernFont=false\nB:enableCustomFont=false\n");
        write(dir, "retromcrenewed/text.cfg", "B:modernFont=false\n");
        assertFalse(AngelicaOptions.shouldDisableAngelicaFont(dir));
    }

    @Test
    public void angelicaOverrideDetectsDisabledFontRendererInModulesConfig() throws IOException {
        File dir = this.temp.newFolder("config");
        write(dir, "angelica-modules.cfg", "    B:enableFontRenderer=false\n");
        assertTrue(AngelicaOptions.has(dir, "angelica-modules.cfg", "enableFontRenderer", false));
        assertFalse(AngelicaOptions.has(dir, "angelica-modules.cfg", "enableFontRenderer", true));
    }

    private static void write(File dir, String relative, String content) throws IOException {
        File file = new File(dir, relative);
        file.getParentFile()
            .mkdirs();
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
    }
}
