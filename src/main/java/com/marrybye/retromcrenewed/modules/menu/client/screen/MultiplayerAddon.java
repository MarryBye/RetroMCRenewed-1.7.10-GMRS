package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.resources.I18n;

import com.marrybye.retromcrenewed.mixins.early.menu.client.GuiMultiplayerAccessor;

/** JoinMultiplayerScreen of 26.4. The arrows and the button on the icon are in ServerListEntryNormalMixin. */
final class MultiplayerAddon extends ScreenAddon {

    private static final int BACK = 0;
    private static final int JOIN = 1;
    private static final int DELETE = 2;
    private static final int ADD = 3;
    private static final int DIRECT = 4;
    private static final int EDIT = 7;
    private static final int REFRESH = 8;

    MultiplayerAddon(GuiMultiplayer screen, List<GuiButton> buttons) {
        super(screen, buttons);
        int y = this.height - 52;
        place(JOIN, this.center - 154, y, 100, null);
        place(DIRECT, this.center - 50, y, 100, text("selectServer.direct"));
        place(ADD, this.center + 54, y, 100, null);
        y += 24;
        place(EDIT, this.center - 154, y, 74, null);
        place(DELETE, this.center - 76, y, 74, null);
        place(REFRESH, this.center + 2, y, 74, null);
        place(BACK, this.center + 80, y, 74, I18n.format("gui.back"));
        ((GuiMultiplayerAccessor) screen).menu$getList()
            .func_148122_a(this.width, this.height, 33, this.height - 60);
    }

    @Override
    public int backButton() {
        return BACK;
    }
}
