package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;

/** The options of Angelica in the form of VideoSettingsScreen of 26.4. The pages of its own screen are the headers. */
final class AngelicaVideoScreen extends GuiScreen {

    private static final int DONE = 200;
    private static final int HEADER = 56;
    private static final int FOOTER = 33;

    private final Angelica angelica;
    private final GuiScreen original;
    private final List<Runnable> refresh = new ArrayList<>();
    private OptionRows rows;
    private SearchField search;
    /** Something that reloads all textures. As in 26.4, that happens when the screen is closed. */
    private boolean waiting;
    private boolean restart;

    AngelicaVideoScreen(Angelica angelica, GuiScreen original) {
        this.angelica = angelica;
        this.original = original;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        this.original.setWorldAndResolution(this.mc, this.width, this.height);
        String query = this.search == null ? "" : this.search.getText();
        this.search = new SearchField(
            this.width / 2 - 155,
            28,
            310,
            20,
            ScreenAddon.text("options.video.search"),
            query,
            this::rebuildRows);
        this.buttonList
            .add(new GuiButton(DONE, this.width / 2 - 100, this.height - 26, 200, 20, I18n.format("gui.done")));
        rebuildRows();
    }

    private void rebuildRows() {
        int scrolled = this.rows == null ? 0 : this.rows.getAmountScrolled();
        this.refresh.clear();
        this.rows = new OptionRows(this, HEADER, this.height - FOOTER);
        boolean filtering = this.search != null && !this.search.getText()
            .trim()
            .isEmpty();

        if ((Boolean) Angelica.get(this.angelica.shadersPossible, null)) {
            String label = I18n.format("options.iris.shaderPackSelection");
            if (!filtering || this.search.matches(label)) {
                this.rows
                    .addBig(link(label, () -> this.mc.displayGuiScreen(new ShaderPacksScreen(this.angelica, this))));
            }
        }
        if ((Boolean) Angelica.get(this.angelica.fontRenderer, null)) {
            String label = I18n.format("options.angelica.fontconfig");
            if (!filtering || this.search.matches(label)) {
                this.rows.addBig(link(label, () -> this.mc.displayGuiScreen(Angelica.fontScreen(this))));
            }
        }
        for (Object page : (Collection<?>) Angelica.get(this.angelica.pages, this.original)) {
            String pageTitle = (String) Angelica.call(this.angelica.pageName, page);
            List<OptionCell> cells = new ArrayList<>();
            for (Object option : (Collection<?>) Angelica.call(this.angelica.pageOptions, page)) {
                // It turns to another page, and here all of them are one below the other.
                String optName = (String) Angelica.call(this.angelica.name, option);
                if (I18n.format("options.angelica.renderer.link")
                    .equals(optName)) continue;
                if (filtering && !this.search.matches(pageTitle, optName)) continue;
                OptionCell cell = cell(option);
                if (cell != null) cells.add(cell);
            }
            if (cells.isEmpty()) continue;
            this.rows.addHeader(pageTitle);
            this.rows.addSmall(cells);
        }
        this.refresh.forEach(Runnable::run);
        if (!filtering) this.rows.scrollBy(scrolled);
    }

    private static OptionCell link(String text, Runnable action) {
        return new OptionCell(new GuiButton(0, 0, 0, text), action);
    }

    private OptionCell cell(Object option) {
        String name = (String) Angelica.call(this.angelica.name, option);
        Object control = Angelica.call(this.angelica.control, option);
        if (this.angelica.tickBox.isInstance(control)) {
            return button(option, () -> {
                setValue(option, !(Boolean) getValue(option));
                changed(option);
            }, () -> name + ": " + I18n.format((Boolean) getValue(option) ? "options.on" : "options.off"));
        }
        if (this.angelica.cycling.isInstance(control)) {
            Object[] values = (Object[]) Angelica.get(this.angelica.cyclingValues, control);
            String[] names = (String[]) Angelica.get(this.angelica.cyclingNames, control);
            return button(option, () -> {
                int index = 0;
                while (index < values.length - 1 && values[index] != getValue(option)) index++;
                int step = isShiftKeyDown() ? values.length - 1 : 1;
                setValue(option, values[(index + step) % values.length]);
                changed(option);
            }, () -> name + ": " + names[((Enum<?>) getValue(option)).ordinal()]);
        }
        if (this.angelica.slider.isInstance(control)) return slider(name, option, control);
        if (!this.angelica.link.isInstance(option)) return null;
        return button(option, () -> {
            if ((Boolean) Angelica.call(this.angelica.linkClickable, option)) {
                Angelica.call(this.angelica.linkOpen, option);
            }
        }, () -> {
            String label = (String) Angelica.call(this.angelica.linkLabel, option);
            // The arrow of its own screen
            return label.length() < 2 ? name + "..." : name + ": " + label;
        });
    }

    private Object getValue(Object option) {
        return Angelica.call(this.angelica.getValue, option);
    }

    private void setValue(Object option, Object value) {
        Angelica.call(this.angelica.setValue, option, value);
    }

    private OptionCell button(Object option, Runnable action, Supplier<String> text) {
        GuiButton button = new GuiButton(0, 0, 0, "");
        this.refresh.add(() -> {
            button.enabled = isAvailable(option);
            button.displayString = text.get();
        });
        return new Cell(button, action, tooltip(option));
    }

    private boolean isAvailable(Object option) {
        return (Boolean) Angelica.call(this.angelica.isAvailable, option);
    }

    private OptionCell slider(String name, Object option, Object control) {
        Object format = Angelica.get(this.angelica.sliderFormat, control);
        ValueSlider slider = new ValueSlider(
            (Integer) Angelica.get(this.angelica.sliderMin, control),
            (Integer) Angelica.get(this.angelica.sliderMax, control),
            (Integer) Angelica.get(this.angelica.sliderStep, control),
            (Integer) getValue(option),
            value -> name + ": " + Angelica.call(this.angelica.format, format, value));
        this.refresh.add(() -> slider.enabled = isAvailable(option));
        return new Cell(slider, () -> {}, tooltip(option)) {

            @Override
            void release(int mouseX, int mouseY) {
                if (!slider.stop() || getValue(option).equals(slider.getValue())) return;
                setValue(option, slider.getValue());
                changed(option);
            }
        };
    }

    private String tooltip(Object option) {
        String text = (String) Angelica.call(this.angelica.tooltip, option);
        Object impact = Angelica.call(this.angelica.impact, option);
        if (impact == null) return text == null ? "" : text;
        return text + "\n"
            + I18n.format("sodium.options.performance_impact_string", Angelica.call(this.angelica.impactText, impact));
    }

    private void changed(Object option) {
        for (Object flag : (Collection<?>) Angelica.call(this.angelica.flags, option)) {
            String name = ((Enum<?>) flag).name();
            if (name.equals("REQUIRES_ASSET_RELOAD")) this.waiting = true;
            else if (name.equals("REQUIRES_GAME_RESTART")) this.restart = true;
        }
        this.refresh.forEach(Runnable::run);
        if (!this.waiting) apply();
    }

    private void apply() {
        Angelica.call(this.angelica.applyChanges, this.original);
        ScaledResolution size = new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
        if (size.getScaledWidth() != this.width || size.getScaledHeight() != this.height) {
            setWorldAndResolution(this.mc, size.getScaledWidth(), size.getScaledHeight());
        }
    }

    @Override
    public void onGuiClosed() {
        if (!this.waiting) return;
        this.waiting = false;
        Angelica.call(this.angelica.applyChanges, this.original);
    }

    private void close() {
        this.mc.displayGuiScreen((GuiScreen) Angelica.get(this.angelica.videoParent, this.original));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == DONE) close();
    }

    @Override
    protected void keyTyped(char character, int key) {
        if (this.search != null && this.search.isFocused()) {
            if (key == 1 && !this.search.getText()
                .isEmpty()) {
                this.search.setText("");
                rebuildRows();
                return;
            }
            if (this.search.type(character, key)) return;
        }
        if (key == 1) close();
    }

    @Override
    public void updateScreen() {
        if (this.search != null) this.search.updateCursorCounter();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (this.search != null) this.search.mouseClicked(mouseX, mouseY, button);
        if (button != 0 || !this.rows.func_148179_a(mouseX, mouseY, button)) super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        if (button != 0 || !this.rows.func_148181_b(mouseX, mouseY, button)) {
            super.mouseMovedOrUp(mouseX, mouseY, button);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        this.rows.drawWithTooltip(mouseX, mouseY, () -> {
            String title = I18n.format("options.videoTitle");
            drawCenteredString(this.fontRendererObj, title, this.width / 2, this.restart ? 6 : 12, 0xFFFFFF);
            if (this.restart) {
                String text = ScreenAddon.text("options.restartRequired");
                drawCenteredString(this.fontRendererObj, text, this.width / 2, 17, 0xDF5050);
            }
            if (this.search != null) this.search.draw();
            super.drawScreen(mouseX, mouseY, partialTicks);
        });
    }

    private static class Cell extends OptionCell {

        private final String tooltip;

        Cell(GuiButton button, Runnable action, String tooltip) {
            super(button, action);
            this.tooltip = tooltip;
        }

        @Override
        String tooltip() {
            return this.tooltip;
        }
    }
}
