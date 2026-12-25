package com.marrybye.retromcrenewed.modules.workstations.client.gui;

import java.util.Collections;
import java.util.List;
import java.util.function.IntConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.ui.widget.UiComponent;

/** Four columns of buttons with a scroller, as the loom and the stonecutter of 26.4 have them. */
abstract class UiSelectionGrid<T> extends UiComponent {

    private static final int COLUMNS = 4;
    private static final int SCROLLER_WIDTH = 12;
    private static final int SCROLLER_HEIGHT = 15;

    private final int cellWidth;
    private final int cellHeight;
    private final int visibleRows;
    private final int scrollerX;
    private final ResourceLocation button;
    private final ResourceLocation buttonHighlighted;
    private final ResourceLocation buttonSelected;
    private final ResourceLocation scroller;
    private final ResourceLocation scrollerDisabled;
    private final IntConsumer onSelect;

    private List<T> entries = Collections.emptyList();
    private int selected;
    private int firstRow;
    private boolean dragging;

    /** @param screen the folder of the sprites, whose buttons have the given name */
    UiSelectionGrid(String screen, String buttonName, int cellWidth, int cellHeight, int visibleRows, int scrollerGap,
        IntConsumer onSelect) {
        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;
        this.visibleRows = visibleRows;
        this.scrollerX = COLUMNS * cellWidth + scrollerGap;
        this.onSelect = onSelect;
        this.width = this.scrollerX + SCROLLER_WIDTH;
        this.height = visibleRows * cellHeight;
        this.button = sprite(screen, buttonName);
        this.buttonHighlighted = sprite(screen, buttonName + "_highlighted");
        this.buttonSelected = sprite(screen, buttonName + "_selected");
        this.scroller = sprite(screen, "scroller");
        this.scrollerDisabled = sprite(screen, "scroller_disabled");
    }

    static ResourceLocation sprite(String screen, String name) {
        return new ResourceLocation("retromcrenewed", "textures/gui/sprites/container/" + screen + "/" + name + ".png");
    }

    abstract void drawEntry(Minecraft mc, T entry, int x, int y);

    void setEntries(List<T> entries, int selected) {
        this.entries = entries;
        this.selected = selected;
        this.firstRow = Math.min(this.firstRow, this.getHiddenRows());
    }

    void scrollToTop() {
        this.firstRow = 0;
    }

    private int getHiddenRows() {
        return Math.max(0, (this.entries.size() + COLUMNS - 1) / COLUMNS - this.visibleRows);
    }

    /** What is under the mouse, or null. */
    T getHovered(int mouseX, int mouseY) {
        int index = this.getIndexAt(mouseX, mouseY);
        return index >= 0 ? this.entries.get(index) : null;
    }

    private int getIndexAt(int mouseX, int mouseY) {
        if (!inside(mouseX, mouseY, this.x, this.y, COLUMNS * this.cellWidth, this.height)) {
            return -1;
        }
        int index = (this.firstRow + (mouseY - this.y) / this.cellHeight) * COLUMNS
            + (mouseX - this.x) / this.cellWidth;
        return index < this.entries.size() ? index : -1;
    }

    @Override
    public void render(int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getMinecraft();
        int hovered = this.getIndexAt(mouseX, mouseY);
        for (int cell = 0; cell < COLUMNS * this.visibleRows; ++cell) {
            int index = this.firstRow * COLUMNS + cell;
            if (index >= this.entries.size()) {
                break;
            }
            int cellX = this.x + cell % COLUMNS * this.cellWidth;
            int cellY = this.y + cell / COLUMNS * this.cellHeight;
            drawSprite(
                mc,
                index == this.selected ? this.buttonSelected : index == hovered ? this.buttonHighlighted : this.button,
                cellX,
                cellY,
                this.cellWidth,
                this.cellHeight);
            this.drawEntry(mc, this.entries.get(index), cellX, cellY);
        }
        int hidden = this.getHiddenRows();
        int travel = this.height - SCROLLER_HEIGHT;
        drawSprite(
            mc,
            hidden > 0 ? this.scroller : this.scrollerDisabled,
            this.x + this.scrollerX,
            this.y + (hidden > 0 ? travel * this.firstRow / hidden : 0),
            SCROLLER_WIDTH,
            SCROLLER_HEIGHT);
    }

    static void drawSprite(Minecraft mc, ResourceLocation texture, int x, int y, int width, int height) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_BLEND);
        mc.getTextureManager()
            .bindTexture(texture);
        Gui.func_146110_a(x, y, 0.0F, 0.0F, width, height, width, height);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0 || !this.contains(mouseX, mouseY)) {
            return false;
        }
        int index = this.getIndexAt(mouseX, mouseY);
        if (index >= 0) {
            this.onSelect.accept(index);
        } else if (mouseX >= this.x + this.scrollerX && this.getHiddenRows() > 0) {
            this.dragging = true;
            this.scrollTo(mouseY);
        }
        return true;
    }

    private void scrollTo(int mouseY) {
        float position = (mouseY - this.y - SCROLLER_HEIGHT / 2.0F) / (this.height - SCROLLER_HEIGHT);
        this.firstRow = Math.round(Math.max(0.0F, Math.min(1.0F, position)) * this.getHiddenRows());
    }

    @Override
    public void mouseDragged(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (this.dragging) {
            this.scrollTo(mouseY);
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int button) {
        if (button >= 0) {
            this.dragging = false;
        }
    }

    @Override
    public void mouseScrolled(int delta) {
        this.firstRow = Math.max(0, Math.min(this.getHiddenRows(), this.firstRow - Integer.signum(delta)));
    }
}
