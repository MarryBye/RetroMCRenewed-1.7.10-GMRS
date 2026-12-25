package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.resources.I18n;
import net.minecraft.world.storage.SaveFormatComparator;

import org.lwjgl.input.Keyboard;

import com.marrybye.retromcrenewed.mixins.early.menu.client.GuiSelectWorldAccessor;

/** SelectWorldScreen of 26.4. */
final class SelectWorldAddon extends ScreenAddon {

    private static final int BACK = 0;
    private static final int PLAY = 1;
    private static final int DELETE = 2;
    private static final int CREATE = 3;
    private static final int EDIT = 6;
    private static final int RECREATE = 7;

    private final GuiSelectWorldAccessor worlds;
    private final List<SaveFormatComparator> all;
    private final SearchField search;
    private final WorldList list;

    SelectWorldAddon(GuiSelectWorld screen, List<GuiButton> buttons, ScreenAddon old) {
        super(screen, buttons);
        this.worlds = (GuiSelectWorldAccessor) screen;
        List<SaveFormatComparator> found = this.worlds.menu$getWorlds();
        this.all = found == null ? new ArrayList<>() : new ArrayList<>(found);
        int y = this.height - 52;
        place(PLAY, this.center - 154, y, 150, text("selectWorld.select"));
        place(CREATE, this.center + 4, y, 150, text("selectWorld.create"));
        y += 24;
        place(EDIT, this.center - 154, y, 71, text("selectWorld.edit"));
        place(DELETE, this.center - 75, y, 71, null);
        place(RECREATE, this.center + 4, y, 71, null);
        place(BACK, this.center + 83, y, 71, I18n.format("gui.back"));

        String text = old instanceof SelectWorldAddon addon ? addon.search.getText() : "";
        this.search = new SearchField(
            this.center - 100,
            21,
            200,
            20,
            text("gui.selectWorld.search"),
            text,
            this::filter);
        this.search.setFocused(true);
        this.list = new WorldList(this, this.worlds, screen, 49, this.height - 60);
        filter();
    }

    /** The screen works with the numbers of its list, so what is not wanted is taken out of it. */
    private void filter() {
        List<SaveFormatComparator> shown = new ArrayList<>();
        for (SaveFormatComparator world : this.all) {
            if (this.search.matches(world.getDisplayName(), world.getFileName())) shown.add(world);
        }
        this.worlds.menu$setWorlds(shown);
        select(-1);
    }

    void select(int index) {
        this.worlds.menu$setSelected(index);
        for (int id : new int[] { PLAY, DELETE, EDIT, RECREATE }) {
            GuiButton button = button(id);
            if (button != null) button.enabled = index >= 0;
        }
    }

    void play(int index) {
        ((GuiSelectWorld) this.screen).func_146615_e(index);
    }

    /** Without any world 26.4 goes straight to the creation of the first one. */
    @Override
    public void tick() {
        this.search.updateCursorCounter();
        if (this.all.isEmpty() && this.worlds.menu$getWorlds() != null) {
            this.minecraft.displayGuiScreen(new GuiCreateWorld(this.worlds.menu$getParent()));
        }
    }

    @Override
    public boolean draw(int mouseX, int mouseY) {
        this.screen.drawDefaultBackground();
        this.list.drawScreen(mouseX, mouseY, 0.0F);
        drawTitle(text("selectWorld.title"), 8);
        this.search.draw();
        drawButtons(mouseX, mouseY);
        return true;
    }

    @Override
    public boolean click(int mouseX, int mouseY, int button) {
        this.search.mouseClicked(mouseX, mouseY, button);
        return false;
    }

    @Override
    public boolean type(char character, int key) {
        int selected = this.worlds.menu$getSelected();
        int size = this.worlds.menu$getWorlds()
            .size();
        switch (key) {
            case Keyboard.KEY_RETURN:
            case Keyboard.KEY_NUMPADENTER:
                if (selected >= 0) play(selected);
                return true;
            case Keyboard.KEY_UP:
            case Keyboard.KEY_DOWN:
                if (size == 0) return true;
                int next = Math.max(0, Math.min(size - 1, selected + (key == Keyboard.KEY_UP ? -1 : 1)));
                select(next);
                this.list.show(next);
                return true;
            default:
                return this.search.type(character, key);
        }
    }

    @Override
    public int backButton() {
        return BACK;
    }
}
