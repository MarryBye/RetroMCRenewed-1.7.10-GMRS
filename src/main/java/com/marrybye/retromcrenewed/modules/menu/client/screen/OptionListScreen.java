package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.Arrays;
import java.util.stream.Collectors;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;

/** OptionsSubScreen of 26.4: a list of options between a title and the button that leads back. */
class OptionListScreen extends GuiScreen {

    protected static final int HEADER = 33;
    private static final int DONE = 200;

    private final GuiScreen parent;
    private final String title;
    private final GameSettings.Options[] options;
    private OptionRows list;

    OptionListScreen(GuiScreen parent, String title, GameSettings.Options... options) {
        this.parent = parent;
        this.title = title;
        this.options = options;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        this.list = new OptionRows(this, HEADER, this.height - HEADER);
        this.list.addSmall(
            Arrays.stream(this.options)
                .map(OptionCell::of)
                .collect(Collectors.toList()));
        this.buttonList
            .add(new GuiButton(DONE, this.width / 2 - 100, this.height - 26, 200, 20, I18n.format("gui.done")));
    }

    private void close() {
        this.mc.gameSettings.saveOptions();
        this.mc.displayGuiScreen(this.parent);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == DONE) close();
    }

    @Override
    protected void keyTyped(char character, int key) {
        if (key == 1) close();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        this.list.func_148179_a(mouseX, mouseY, button);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        super.mouseMovedOrUp(mouseX, mouseY, button);
        this.list.func_148181_b(mouseX, mouseY, button);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        this.list.drawScreen(mouseX, mouseY, partialTicks);
        drawCenteredString(this.fontRendererObj, ScreenAddon.text(this.title), this.width / 2, 12, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
