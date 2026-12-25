package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.EnumChatFormatting;

/** OptionsList of 26.4: options in two columns, wide ones and headers. */
final class OptionRows extends GuiListExtended {

    private static final int ROW_WIDTH = 310;
    private static final int SMALL = 150;

    private final GuiScreen screen;
    private final List<IGuiListEntry> rows = new ArrayList<>();
    private OptionCell hovered;

    OptionRows(GuiScreen screen, int top, int bottom) {
        super(Minecraft.getMinecraft(), screen.width, screen.height, top, bottom, 25);
        this.field_148163_i = false;
        this.screen = screen;
    }

    void addHeader(String title) {
        this.rows.add(new Row(title));
    }

    void addBig(OptionCell cell) {
        cell.button.width = ROW_WIDTH;
        this.rows.add(new Row(null, cell));
    }

    void addSmall(List<OptionCell> cells) {
        for (int index = 0; index < cells.size(); index += 2) {
            for (OptionCell cell : cells.subList(index, Math.min(cells.size(), index + 2))) cell.button.width = SMALL;
            this.rows.add(
                index + 1 < cells.size() ? new Row(null, cells.get(index), cells.get(index + 1))
                    : new Row(null, cells.get(index)));
        }
    }

    /** Draws the list and what the option under the mouse has to say. */
    void drawWithTooltip(int mouseX, int mouseY, Runnable foreground) {
        this.hovered = null;
        drawScreen(mouseX, mouseY, 0.0F);
        foreground.run();
        if (this.hovered != null && !this.hovered.tooltip()
            .isEmpty()) Tooltips.draw(this.screen, this.hovered.tooltip(), mouseX, mouseY);
    }

    @Override
    protected int getSize() {
        return this.rows.size();
    }

    @Override
    public IGuiListEntry getListEntry(int index) {
        return this.rows.get(index);
    }

    @Override
    public int getListWidth() {
        return ROW_WIDTH;
    }

    @Override
    protected int getScrollBarX() {
        return this.width / 2 + ROW_WIDTH / 2 + 8;
    }

    private final class Row implements IGuiListEntry {

        private final String title;
        private final OptionCell[] cells;

        Row(String title, OptionCell... cells) {
            this.title = title == null ? null
                : EnumChatFormatting.BOLD.toString() + EnumChatFormatting.UNDERLINE + title;
            this.cells = cells;
        }

        @Override
        public void drawEntry(int index, int x, int y, int width, int height, Tessellator tessellator, int mouseX,
            int mouseY, boolean hovered) {
            GuiScreen screen = OptionRows.this.screen;
            Minecraft minecraft = Minecraft.getMinecraft();
            if (this.title != null) {
                screen.drawCenteredString(minecraft.fontRenderer, this.title, screen.width / 2, y + 8, 0xFFFFFF);
            }
            int left = screen.width / 2 - ROW_WIDTH / 2;
            for (OptionCell cell : this.cells) {
                cell.button.xPosition = left;
                cell.button.yPosition = y;
                cell.button.drawButton(minecraft, mouseX, mouseY);
                left += ROW_WIDTH - SMALL;
                if (mouseY >= OptionRows.this.top && mouseY < OptionRows.this.bottom
                    && ScreenAddon.isOver(cell.button, mouseX, mouseY)) OptionRows.this.hovered = cell;
            }
        }

        @Override
        public boolean mousePressed(int index, int x, int y, int button, int relativeX, int relativeY) {
            for (OptionCell cell : this.cells) {
                if (cell.press(x, y)) return true;
            }
            return false;
        }

        @Override
        public void mouseReleased(int index, int x, int y, int button, int relativeX, int relativeY) {
            for (OptionCell cell : this.cells) cell.release(x, y);
        }
    }
}
