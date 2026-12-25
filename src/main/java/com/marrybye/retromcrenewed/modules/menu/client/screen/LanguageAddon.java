package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.Language;
import net.minecraft.client.resources.LanguageManager;

import com.marrybye.retromcrenewed.mixins.early.menu.client.GuiScreenInvoker;

/** LanguageSelectScreen of 26.4. A language is loaded when the screen is left, not after every click. */
final class LanguageAddon extends ScreenAddon {

    private static final int DONE = 6;
    private static final int UNICODE = 100;
    private static final int HEADER = 36;
    private static final int FOOTER = 53;

    private final LanguageManager languages = this.minecraft.getLanguageManager();
    private final SearchField search;
    private final Languages list;
    private List<Language> shown = new ArrayList<>();
    private Language selected;

    LanguageAddon(GuiLanguage screen, List<GuiButton> buttons, ScreenAddon old) {
        super(screen, buttons);
        LanguageAddon last = old instanceof LanguageAddon addon ? addon : null;
        this.selected = last == null ? this.languages.getCurrentLanguage() : last.selected;
        place(UNICODE, this.center - 154, this.height - 28, 150, null);
        place(DONE, this.center + 4, this.height - 28, 150, null);
        this.search = new SearchField(
            this.center - 100,
            17,
            200,
            15,
            text("gui.language.search"),
            last == null ? "" : last.search.getText(),
            this::filter);
        this.search.setFocused(true);
        this.list = new Languages();
        filter();
        this.list.scrollBy(this.shown.indexOf(this.selected) * 18 - (this.height - HEADER - FOOTER) / 2 + 9);
    }

    @SuppressWarnings("unchecked")
    private void filter() {
        this.shown = new ArrayList<>();
        for (Language language : (Iterable<Language>) this.languages.getLanguages()) {
            if (this.search.matches(language.toString(), language.getLanguageCode())) this.shown.add(language);
        }
    }

    private void apply() {
        if (this.selected.equals(this.languages.getCurrentLanguage())) return;
        this.languages.setCurrentLanguage(this.selected);
        this.minecraft.gameSettings.language = this.selected.getLanguageCode();
        this.minecraft.refreshResources();
        this.font
            .setUnicodeFlag(this.languages.isCurrentLocaleUnicode() || this.minecraft.gameSettings.forceUnicodeFont);
        this.font.setBidiFlag(this.languages.isCurrentLanguageBidirectional());
        this.minecraft.gameSettings.saveOptions();
    }

    @Override
    public boolean draw(int mouseX, int mouseY) {
        this.screen.drawDefaultBackground();
        this.list.drawScreen(mouseX, mouseY, 0.0F);
        drawTitle(text("options.language.title"), 4);
        this.search.draw();
        this.screen.drawCenteredString(
            this.font,
            text("options.languageAccuracyWarning"),
            this.center,
            this.height - 45,
            0x808080);
        drawButtons(mouseX, mouseY);
        return true;
    }

    private void finish() {
        apply();
        ((GuiScreenInvoker) this.screen).menu$press(button(DONE));
    }

    @Override
    public boolean press(GuiButton button) {
        if (button.id == DONE) apply();
        return false;
    }

    @Override
    public boolean click(int mouseX, int mouseY, int button) {
        this.search.mouseClicked(mouseX, mouseY, button);
        return false;
    }

    @Override
    public boolean type(char character, int key) {
        return this.search.type(character, key);
    }

    @Override
    public void tick() {
        this.search.updateCursorCounter();
    }

    @Override
    public int backButton() {
        return DONE;
    }

    private final class Languages extends GuiSlot {

        Languages() {
            super(
                Minecraft.getMinecraft(),
                LanguageAddon.this.width,
                LanguageAddon.this.height,
                HEADER,
                LanguageAddon.this.height - FOOTER,
                18);
            this.field_148163_i = false;
        }

        @Override
        protected int getSize() {
            return LanguageAddon.this.shown.size();
        }

        @Override
        public int getListWidth() {
            return 270;
        }

        @Override
        protected int getScrollBarX() {
            return this.width / 2 + 135 + 8;
        }

        @Override
        protected void elementClicked(int index, boolean twice, int mouseX, int mouseY) {
            LanguageAddon.this.selected = LanguageAddon.this.shown.get(index);
            if (twice) finish();
        }

        @Override
        protected boolean isSelected(int index) {
            return LanguageAddon.this.shown.get(index)
                .equals(LanguageAddon.this.selected);
        }

        @Override
        protected void drawBackground() {}

        /** Names of languages that are written from the right are turned around, whatever language is used. */
        @Override
        protected void drawSlot(int index, int x, int y, int height, Tessellator tessellator, int mouseX, int mouseY) {
            LanguageAddon.this.font.setBidiFlag(true);
            LanguageAddon.this.screen.drawCenteredString(
                LanguageAddon.this.font,
                LanguageAddon.this.shown.get(index)
                    .toString(),
                this.width / 2,
                y + 3,
                0xFFFFFF);
            LanguageAddon.this.font.setBidiFlag(LanguageAddon.this.languages.isCurrentLanguageBidirectional());
        }
    }
}
