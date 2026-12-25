package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiResourcePackList;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.ResourcePackListEntry;

import com.marrybye.retromcrenewed.mixins.early.menu.client.GuiScreenResourcePacksAccessor;
import com.marrybye.retromcrenewed.mixins.early.menu.client.ResourcePackListEntryInvoker;

/** PackSelectionScreen of 26.4. Files cannot be dropped into the window of 1.7.10. */
public final class ResourcePacksAddon extends ScreenAddon {

    private static final int DONE = 1;
    private static final int OPEN_FOLDER = 2;

    private final SearchField search;
    private final GuiResourcePackList available;
    private final GuiResourcePackList selected;

    ResourcePacksAddon(GuiScreenResourcePacks screen, List<GuiButton> buttons, ScreenAddon old) {
        super(screen, buttons);
        GuiScreenResourcePacksAccessor accessor = (GuiScreenResourcePacksAccessor) screen;
        this.available = accessor.menu$getAvailable();
        this.selected = accessor.menu$getSelected();
        place(this.available, this.center - 215);
        place(this.selected, this.center + 15);
        place(OPEN_FOLDER, this.center - 154, this.height - 26, 150, text("pack.openFolder"));
        place(DONE, this.center + 4, this.height - 26, 150, null);
        String text = old instanceof ResourcePacksAddon addon ? addon.search.getText() : "";
        this.search = new SearchField(this.center - 100, 30, 200, 15, text("gui.packSelection.search"), text, () -> {});
        this.search.setFocused(true);
    }

    private void place(GuiResourcePackList list, int x) {
        list.func_148122_a(200, this.height, 49, this.height - 33);
        list.setSlotXBoundsFromLeft(x);
    }

    /** What of a list is shown. The packs keep their places in the whole list. */
    public static List<ResourcePackListEntry> filter(GuiScreen screen, List<ResourcePackListEntry> packs) {
        if (!(ModernScreens.of(screen) instanceof ResourcePacksAddon addon) || addon.search.getText()
            .isEmpty()) return packs;
        List<ResourcePackListEntry> found = new ArrayList<>();
        for (ResourcePackListEntry pack : packs) {
            ResourcePackListEntryInvoker texts = (ResourcePackListEntryInvoker) pack;
            if (addon.search.matches(texts.menu$getName(), texts.menu$getDescription())) found.add(pack);
        }
        return found;
    }

    @Override
    public boolean draw(int mouseX, int mouseY) {
        this.screen.drawBackground(0);
        this.available.drawScreen(mouseX, mouseY, 0.0F);
        this.selected.drawScreen(mouseX, mouseY, 0.0F);
        drawTitle(I18n.format("resourcePack.title"), 11);
        this.search.draw();
        drawButtons(mouseX, mouseY);
        if (isOver(button(OPEN_FOLDER), mouseX, mouseY)) {
            Tooltips.draw(this.screen, text("pack.folderInfo"), mouseX, mouseY);
        }
        return true;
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
}
