package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.settings.GameSettings.Options;

/** VideoSettingsScreen of 26.4 with the options of 1.7.10. */
final class VideoSettingsAddon extends ScreenAddon {

    private static final int DONE = 200;
    private static final Options[] DISPLAY = { Options.FRAMERATE_LIMIT, Options.ENABLE_VSYNC, Options.GUI_SCALE,
        Options.USE_FULLSCREEN, Options.GAMMA };
    private static final Options[] QUALITY = { Options.RENDER_DISTANCE, Options.AMBIENT_OCCLUSION,
        Options.RENDER_CLOUDS, Options.PARTICLES, Options.MIPMAP_LEVELS, Options.ANISOTROPIC_FILTERING,
        Options.ADVANCED_OPENGL };

    private VideoSettingsAddon(GuiVideoSettings screen, List<GuiButton> buttons) {
        super(screen, buttons);
        place(DONE, this.center - 100, this.height - 26, 200, null);
    }

    /** OptiFine has its own class for this screen, and Angelica does not let it start. Returns null for these. */
    static ScreenAddon create(GuiVideoSettings screen, List<GuiButton> buttons) {
        try {
            Field list = field(GuiListExtended.class, false);
            Field options = field(Options[].class, true);
            if (list == null || options == null || list.get(screen) == null) return null;
            List<Options> all = new ArrayList<>(Arrays.asList((Options[]) options.get(null)));
            if (!OpenGlHelper.field_153197_d) all.remove(Options.ADVANCED_OPENGL);
            list.set(screen, rows(screen, all));
            return new VideoSettingsAddon(screen, buttons);
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    private static Field field(Class<?> type, boolean isStatic) {
        for (Field field : GuiVideoSettings.class.getDeclaredFields()) {
            if (field.getType() != type || Modifier.isStatic(field.getModifiers()) != isStatic) continue;
            field.setAccessible(true);
            return field;
        }
        return null;
    }

    private static OptionRows rows(GuiVideoSettings screen, List<Options> all) {
        OptionRows rows = new OptionRows(screen, 33, screen.height - 33);
        rows.addHeader(text("options.video.display.header"));
        rows.addSmall(take(all, DISPLAY));
        rows.addHeader(text("options.video.quality.header"));
        if (all.remove(Options.GRAPHICS)) rows.addBig(OptionCell.of(Options.GRAPHICS));
        rows.addSmall(take(all, QUALITY));
        if (all.isEmpty()) return rows;
        rows.addHeader(text("options.video.preferences.header"));
        rows.addSmall(take(all, all.toArray(new Options[0])));
        return rows;
    }

    private static List<OptionCell> take(List<Options> all, Options[] wanted) {
        List<OptionCell> cells = new ArrayList<>();
        for (Options option : wanted) {
            if (all.remove(option)) cells.add(OptionCell.of(option));
        }
        return cells;
    }

    @Override
    public int backButton() {
        return DONE;
    }
}
