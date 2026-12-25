package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;

/** The choice of a shader pack for Angelica, arranged like the choice of a language in 26.4. */
final class ShaderPacksScreen extends GuiScreen {

    private static final int SHADERS = 0;
    private static final int FOLDER = 1;
    private static final int SETTINGS = 2;
    private static final int SAVE_COMPILED = 3;
    private static final int SCREENSHOTS = 4;
    private static final int DONE = 5;
    private static final int HEADER = 33;
    private static final int FOOTER = 60;

    private final Angelica angelica;
    private final GuiScreen parent;
    private final Object config;
    private List<String> packs = new ArrayList<>();
    private String selected;
    private boolean enabled;
    private PackList list;
    private int ticks;

    ShaderPacksScreen(Angelica angelica, GuiScreen parent) {
        this.angelica = angelica;
        this.parent = parent;
        this.config = Angelica.call(angelica.shaderConfig, null);
        this.selected = current();
        this.enabled = isOn(angelica.areEnabled);
    }

    private String current() {
        return (String) ((Optional<?>) Angelica.call(this.angelica.packName, this.config)).orElse(null);
    }

    private boolean isOn(Method question) {
        return (Boolean) Angelica.call(question, this.config);
    }

    @Override
    public void initGui() {
        int y = this.height - 52;
        int left = this.width / 2 - 154;
        add(SHADERS, left, y);
        add(FOLDER, left + 104, y).displayString = I18n.format("options.iris.openShaderPackFolder");
        add(SETTINGS, left + 208, y).displayString = I18n.format("options.iris.shaderPackSettings");
        add(SAVE_COMPILED, left, y + 24);
        add(SCREENSHOTS, left + 104, y + 24);
        add(DONE, left + 208, y + 24).displayString = I18n.format("gui.done");
        this.list = new PackList();
        refresh();
        this.list.scrollBy(this.packs.indexOf(this.selected) * 18 - (this.height - HEADER - FOOTER) / 2 + 9);
    }

    @SuppressWarnings("unchecked")
    private GuiButton add(int id, int x, int y) {
        GuiButton button = new GuiButton(id, x, y, 100, 20, "");
        this.buttonList.add(button);
        return button;
    }

    @SuppressWarnings("unchecked")
    private void refresh() {
        this.packs = new ArrayList<>(
            (Collection<String>) Angelica
                .call(this.angelica.shaderPacks, Angelica.call(this.angelica.shaderFolders, null)));
        button(SHADERS).enabled = !this.packs.isEmpty();
        button(SHADERS).displayString = I18n.format(
            "options.iris.shaders." + (this.packs.isEmpty() ? "nonePresent" : this.enabled ? "enabled" : "disabled"));
        button(SETTINGS).enabled = this.enabled && this.packs.contains(this.selected);
        button(SAVE_COMPILED).displayString = I18n
            .format("options.iris.saveCompiledShaders." + (isOn(this.angelica.savesCompiled) ? "on" : "off"));
        button(SCREENSHOTS).displayString = I18n
            .format("options.iris.shaderSettingsInScreenshots." + (isOn(this.angelica.inScreenshots) ? "on" : "off"));
    }

    private GuiButton button(int id) {
        return (GuiButton) this.buttonList.get(id);
    }

    @Override
    public void updateScreen() {
        if (++this.ticks % 20 == 0) refresh();
    }

    private void apply() {
        boolean changed = this.enabled != isOn(this.angelica.areEnabled);
        if (this.selected != null && !this.selected.equals(current())) {
            Angelica.call(this.angelica.setPackName, this.config, this.selected);
            changed = true;
        }
        if (!changed) return;
        Angelica.call(this.angelica.setEnabled, this.config, this.enabled);
        Angelica.call(this.angelica.saveConfig, this.config);
        Angelica.call(this.angelica.reloadShaders, null);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case SHADERS -> this.enabled = !this.enabled;
            case FOLDER -> Folders.open(((Path) Angelica.call(this.angelica.shaderFolder, null)).toFile());
            case SETTINGS -> {
                apply();
                this.mc.displayGuiScreen(this.angelica.shaderSettings(this));
                return;
            }
            case SAVE_COMPILED -> Angelica
                .call(this.angelica.setSaveCompiled, null, !isOn(this.angelica.savesCompiled));
            case SCREENSHOTS -> Angelica
                .call(this.angelica.setInScreenshots, this.config, !isOn(this.angelica.inScreenshots));
            default -> {
                apply();
                this.mc.displayGuiScreen(this.parent);
                return;
            }
        }
        refresh();
    }

    @Override
    protected void keyTyped(char character, int key) {
        if (key == 1) this.mc.displayGuiScreen(this.parent);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        this.list.drawScreen(mouseX, mouseY, partialTicks);
        drawCenteredString(
            this.fontRendererObj,
            I18n.format("options.iris.shaderPackSelection.title"),
            this.width / 2,
            12,
            0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (ScreenAddon.isOver(button(SAVE_COMPILED), mouseX, mouseY)) {
            Tooltips.draw(this, I18n.format("options.iris.saveCompiledShaders.tooltip"), mouseX, mouseY);
        } else if (ScreenAddon.isOver(button(SCREENSHOTS), mouseX, mouseY)) {
            Tooltips.draw(this, I18n.format("options.iris.shaderSettingsInScreenshots.tooltip"), mouseX, mouseY);
        }
    }

    private final class PackList extends GuiSlot {

        PackList() {
            super(
                Minecraft.getMinecraft(),
                ShaderPacksScreen.this.width,
                ShaderPacksScreen.this.height,
                HEADER,
                ShaderPacksScreen.this.height - FOOTER,
                18);
            this.field_148163_i = false;
        }

        @Override
        protected int getSize() {
            return ShaderPacksScreen.this.packs.size();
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
            ShaderPacksScreen.this.selected = ShaderPacksScreen.this.packs.get(index);
            ShaderPacksScreen.this.enabled = true;
            refresh();
            if (twice) actionPerformed(button(DONE));
        }

        @Override
        protected boolean isSelected(int index) {
            return ShaderPacksScreen.this.packs.get(index)
                .equals(ShaderPacksScreen.this.selected);
        }

        @Override
        protected void drawBackground() {}

        @Override
        protected void drawSlot(int index, int x, int y, int height, Tessellator tessellator, int mouseX, int mouseY) {
            drawCenteredString(
                ShaderPacksScreen.this.fontRendererObj,
                ShaderPacksScreen.this.fontRendererObj.trimStringToWidth(ShaderPacksScreen.this.packs.get(index), 262),
                this.width / 2,
                y + 3,
                ShaderPacksScreen.this.enabled ? 0xFFFFFF : 0xA0A0A0);
        }
    }
}
