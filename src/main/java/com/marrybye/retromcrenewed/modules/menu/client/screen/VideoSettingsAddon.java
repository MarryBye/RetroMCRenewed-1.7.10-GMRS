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

/** VideoSettingsScreen of 26.4 with the options of 1.7.10 and live search filtering. */
final class VideoSettingsAddon extends ScreenAddon {

    private static final int DONE = 200;
    private static final int HEADER = 56;
    private static final Options[] DISPLAY = { Options.FRAMERATE_LIMIT, Options.ENABLE_VSYNC, Options.GUI_SCALE,
        Options.USE_FULLSCREEN, Options.GAMMA };
    private static final Options[] QUALITY = { Options.RENDER_DISTANCE, Options.AMBIENT_OCCLUSION,
        Options.RENDER_CLOUDS, Options.PARTICLES, Options.MIPMAP_LEVELS, Options.ANISOTROPIC_FILTERING,
        Options.ADVANCED_OPENGL };

    private final GuiVideoSettings video;
    private final Field listField;
    private final List<Options> allOptions;
    private final SearchField search;

    private VideoSettingsAddon(GuiVideoSettings screen, List<GuiButton> buttons, Field listField,
        List<Options> allOptions, ScreenAddon old) {
        super(screen, buttons);
        this.video = screen;
        this.listField = listField;
        this.allOptions = allOptions;
        String initial = old instanceof VideoSettingsAddon prev ? prev.search.getText() : "";
        place(DONE, this.center - 100, this.height - 26, 200, null);
        this.search = new SearchField(
            this.center - 155,
            28,
            310,
            20,
            text("options.video.search"),
            initial,
            this::rebuild);
        rebuild();
    }

    /** OptiFine has its own class for this screen, and Angelica does not let it start. Returns null for these. */
    static ScreenAddon create(GuiVideoSettings screen, List<GuiButton> buttons, ScreenAddon old) {
        try {
            Field list = field(GuiListExtended.class, false);
            Field options = field(Options[].class, true);
            if (list == null || options == null || list.get(screen) == null) return null;
            List<Options> all = new ArrayList<>(Arrays.asList((Options[]) options.get(null)));
            if (!OpenGlHelper.field_153197_d) all.remove(Options.ADVANCED_OPENGL);
            return new VideoSettingsAddon(screen, buttons, list, all, old);
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    private void rebuild() {
        try {
            this.listField.set(this.video, rows(this.video, new ArrayList<>(this.allOptions), this.search));
        } catch (IllegalAccessException ignored) {}
    }

    private static Field field(Class<?> type, boolean isStatic) {
        for (Field field : GuiVideoSettings.class.getDeclaredFields()) {
            if (field.getType() != type || Modifier.isStatic(field.getModifiers()) != isStatic) continue;
            field.setAccessible(true);
            return field;
        }
        return null;
    }

    private static OptionRows rows(GuiVideoSettings screen, List<Options> all, SearchField search) {
        OptionRows rows = new OptionRows(screen, HEADER, screen.height - 33);
        addSection(rows, text("options.video.display.header"), take(all, DISPLAY), search);

        String qualityHeader = text("options.video.quality.header");
        OptionCell graphics = all.remove(Options.GRAPHICS) ? OptionCell.of(Options.GRAPHICS) : null;
        boolean showGraphics = graphics != null && matches(search, qualityHeader, graphics);
        List<OptionCell> qualityCells = filter(take(all, QUALITY), qualityHeader, search);
        if (showGraphics || !qualityCells.isEmpty()) {
            rows.addHeader(qualityHeader);
            if (showGraphics) rows.addBig(graphics);
            if (!qualityCells.isEmpty()) rows.addSmall(qualityCells);
        }

        if (!all.isEmpty()) {
            addSection(rows, text("options.video.preferences.header"), take(all, all.toArray(new Options[0])), search);
        }
        return rows;
    }

    private static void addSection(OptionRows rows, String header, List<OptionCell> cells, SearchField search) {
        List<OptionCell> shown = filter(cells, header, search);
        if (shown.isEmpty()) return;
        rows.addHeader(header);
        rows.addSmall(shown);
    }

    private static List<OptionCell> filter(List<OptionCell> cells, String header, SearchField search) {
        List<OptionCell> shown = new ArrayList<>();
        for (OptionCell cell : cells) {
            if (matches(search, header, cell)) shown.add(cell);
        }
        return shown;
    }

    private static boolean matches(SearchField search, String header, OptionCell cell) {
        return search == null || search.getText()
            .trim()
            .isEmpty() || search.matches(header, cell.button.displayString);
    }

    private static List<OptionCell> take(List<Options> all, Options[] wanted) {
        List<OptionCell> cells = new ArrayList<>();
        for (Options option : wanted) {
            if (all.remove(option)) cells.add(OptionCell.of(option));
        }
        return cells;
    }

    @Override
    public void drawAfter(int mouseX, int mouseY) {
        this.search.draw();
    }

    @Override
    public boolean click(int mouseX, int mouseY, int button) {
        this.search.mouseClicked(mouseX, mouseY, button);
        return this.search.isFocused() && mouseY < HEADER;
    }

    @Override
    public boolean type(char character, int key) {
        return this.search.isFocused() && this.search.type(character, key);
    }

    @Override
    public void tick() {
        this.search.updateCursorCounter();
    }

    @Override
    public int backButton() {
        if (this.search.isFocused() && !this.search.getText()
            .isEmpty()) {
            this.search.setText("");
            rebuild();
            return -1;
        }
        return DONE;
    }
}
