package com.marrybye.retromcrenewed.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ModOverridesTest {

    @Rule
    public final TemporaryFolder temp = new TemporaryFolder();

    public static final class FakeHodgepodgeConfig {

        public static boolean preventEntityChunkLoading = true;
        public static boolean throttleChunkGeneration = true;
        public static boolean showInventoryEffectIcons = true;
        public static boolean configurableMusicDelay = true;
        public static boolean untouchedOption = true;
    }

    public static final class FakeCompatConfig {

        public static boolean modernizeMenus = true;
        public static boolean fixFenceConnections = true;
        public static boolean transformFontRenderer = true;
        public static boolean mc18SkinSupport = true;
        public static boolean unrelatedFix = true;
    }

    @Test
    public void compatOverridesDisableConflictingOptionsAcrossCompatMods() {
        FakeCompatConfig.modernizeMenus = true;
        FakeCompatConfig.fixFenceConnections = true;
        FakeCompatConfig.transformFontRenderer = true;
        FakeCompatConfig.mc18SkinSupport = true;
        FakeCompatConfig.unrelatedFix = true;

        List<String> changed = new ArrayList<>();
        CompatOverrides.disable(
            "TestCompat",
            FakeCompatConfig.class,
            new String[] { "modernizeMenus", "fixFenceConnections", "transformFontRenderer", "mc18SkinSupport",
                "nonExistentOption" },
            changed);

        assertFalse(FakeCompatConfig.modernizeMenus);
        assertFalse(FakeCompatConfig.fixFenceConnections);
        assertFalse(FakeCompatConfig.transformFontRenderer);
        assertFalse(FakeCompatConfig.mc18SkinSupport);
        assertTrue(FakeCompatConfig.unrelatedFix);
        assertTrue(changed.contains("TestCompat.modernizeMenus"));
        assertTrue(changed.contains("TestCompat.mc18SkinSupport"));
        assertFalse(changed.contains("TestCompat.nonExistentOption"));
    }

    @Test
    public void hodgepodgeOverrideDisablesConflictingOptions() {
        FakeHodgepodgeConfig.preventEntityChunkLoading = true;
        FakeHodgepodgeConfig.throttleChunkGeneration = true;
        FakeHodgepodgeConfig.showInventoryEffectIcons = true;
        FakeHodgepodgeConfig.configurableMusicDelay = true;
        FakeHodgepodgeConfig.untouchedOption = true;

        List<String> changed = new ArrayList<>();
        HodgepodgeOverride.turnOff(
            FakeHodgepodgeConfig.class,
            new String[] { "preventEntityChunkLoading", "throttleChunkGeneration", "showInventoryEffectIcons",
                "configurableMusicDelay", "missingOptionInOlderVersion" },
            changed);

        assertFalse(FakeHodgepodgeConfig.preventEntityChunkLoading);
        assertFalse(FakeHodgepodgeConfig.throttleChunkGeneration);
        assertFalse(FakeHodgepodgeConfig.showInventoryEffectIcons);
        assertFalse(FakeHodgepodgeConfig.configurableMusicDelay);
        assertTrue(FakeHodgepodgeConfig.untouchedOption);
        assertTrue(changed.contains("preventEntityChunkLoading"));
        assertTrue(changed.contains("throttleChunkGeneration"));
        assertFalse(changed.contains("missingOptionInOlderVersion"));
    }

    @Test
    public void angelicaOverrideDisablesAngelicaWhenModernFontIsOff() throws IOException {
        File dir = this.temp.newFolder("config");
        write(dir, "angelica.cfg", "B:enableModernFont=false\nB:enableCustomFont=false\n");
        write(dir, "retromcrenewed/text.cfg", "B:modernFont=true\n");
        assertTrue(AngelicaOverride.shouldDisableAngelicaFont(dir));
    }

    @Test
    public void angelicaOverrideKeepsAngelicaWhenItsModernFontIsOn() throws IOException {
        File dir = this.temp.newFolder("config");
        write(dir, "angelica.cfg", "B:enableModernFont=true\nB:enableCustomFont=false\n");
        write(dir, "retromcrenewed/text.cfg", "B:modernFont=true\n");
        assertFalse(AngelicaOverride.shouldDisableAngelicaFont(dir));
    }

    @Test
    public void angelicaOverrideKeepsAngelicaCustomSystemFont() throws IOException {
        File dir = this.temp.newFolder("config");
        write(dir, "angelica.cfg", "B:enableModernFont=false\nB:enableCustomFont=true\n");
        write(dir, "retromcrenewed/text.cfg", "B:modernFont=true\n");
        assertFalse(AngelicaOverride.shouldDisableAngelicaFont(dir));
    }

    @Test
    public void angelicaOverrideRespectsOurModernFontDisabled() throws IOException {
        File dir = this.temp.newFolder("config");
        write(dir, "angelica.cfg", "B:enableModernFont=false\nB:enableCustomFont=false\n");
        write(dir, "retromcrenewed/text.cfg", "B:modernFont=false\n");
        assertFalse(AngelicaOverride.shouldDisableAngelicaFont(dir));
    }

    @Test
    public void angelicaOverrideDetectsDisabledFontRendererInModulesConfig() throws IOException {
        File dir = this.temp.newFolder("config");
        write(dir, "angelica-modules.cfg", "    B:enableFontRenderer=false\n");
        assertTrue(AngelicaOverride.has(dir, "angelica-modules.cfg", "enableFontRenderer", false));
        assertFalse(AngelicaOverride.has(dir, "angelica-modules.cfg", "enableFontRenderer", true));
    }

    private static void write(File dir, String relative, String content) throws IOException {
        File file = new File(dir, relative);
        file.getParentFile()
            .mkdirs();
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
    }
}
