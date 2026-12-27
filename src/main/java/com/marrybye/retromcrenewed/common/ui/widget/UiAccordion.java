package com.marrybye.retromcrenewed.common.ui.widget;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import com.marrybye.retromcrenewed.common.client.gui.Clip;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.input.gamepad.FocusTarget;

/**
 * Expandable category tree: clicking a parent text button expands or collapses
 * its children indented underneath it. This is the shared replacement for
 * dropdown and select controls in this library menus.
 */
public final class UiAccordion extends UiComponent {

    public static final class Item {

        private final String id;
        private String label;
        private UiIcon icon;
        private boolean expanded;
        private boolean selected;
        private Runnable onPress;
        private final List<Item> children = new ArrayList<Item>();

        private Item(String id, String label, UiIcon icon) {
            this.id = id == null ? "" : id;
            this.label = label == null ? "" : label;
            this.icon = icon;
        }

        public String id() {
            return id;
        }

        public String label() {
            return label;
        }

        public Item setLabel(String label) {
            this.label = label == null ? "" : label;
            return this;
        }

        public Item setIcon(UiIcon icon) {
            this.icon = icon;
            return this;
        }

        public boolean isExpanded() {
            return expanded;
        }

        public Item setExpanded(boolean expanded) {
            this.expanded = expanded;
            return this;
        }

        public boolean isSelected() {
            return selected;
        }

        public Item setSelected(boolean selected) {
            this.selected = selected;
            return this;
        }

        public boolean hasChildren() {
            return !children.isEmpty();
        }

        public List<Item> children() {
            return Collections.unmodifiableList(children);
        }

        public Item setOnPress(Runnable onPress) {
            this.onPress = onPress;
            return this;
        }

        public Item addChild(Item child) {
            if (child != null) {
                children.add(child);
            }
            return this;
        }
    }

    private static final class Row {

        private final Item item;
        private final int x;
        private final int y;
        private final int width;

        private Row(Item item, int x, int y, int width) {
            this.item = item;
            this.x = x;
            this.y = y;
            this.width = width;
        }
    }

    private final List<Item> roots = new ArrayList<Item>();
    private final List<Row> rows = new ArrayList<Row>();
    private int indent = 10;
    private int rowHeight = UiTheme.CATEGORY_HEIGHT;
    private int gap = UiTheme.CATEGORY_GAP;
    private int padding = 0;
    private int scroll;
    private String selectedId = "";

    public UiAccordion setIndent(int indent) {
        this.indent = Math.max(0, indent);
        return this;
    }

    public UiAccordion setRowHeight(int rowHeight) {
        this.rowHeight = Math.max(10, rowHeight);
        return this;
    }

    public UiAccordion setGap(int gap) {
        this.gap = Math.max(0, gap);
        return this;
    }

    public UiAccordion setPadding(int padding) {
        this.padding = Math.max(0, padding);
        return this;
    }

    public UiAccordion clearItems() {
        roots.clear();
        rows.clear();
        selectedId = "";
        scroll = 0;
        return this;
    }

    public Item addItem(String id, String label, UiIcon icon) {
        Item item = new Item(id, label, icon);
        roots.add(item);
        return item;
    }

    public Item addChild(Item parent, String id, String label, UiIcon icon) {
        Item item = new Item(id, label, icon);
        if (parent != null) {
            parent.addChild(item);
        } else {
            roots.add(item);
        }
        return item;
    }

    public List<Item> roots() {
        return Collections.unmodifiableList(roots);
    }

    public Item find(String id) {
        for (Item root : roots) {
            Item found = find(root, id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private Item find(Item item, String id) {
        if (item.id.equals(id)) {
            return item;
        }
        for (Item child : item.children) {
            Item found = find(child, id);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    public UiAccordion setSelected(String id) {
        selectedId = id == null ? "" : id;
        Item item = find(selectedId);
        for (Item root : roots) {
            clearSelection(root);
        }
        if (item != null) {
            item.selected = true;
        }
        return this;
    }

    private void clearSelection(Item item) {
        item.selected = false;
        for (Item child : item.children) {
            clearSelection(child);
        }
    }

    public String getSelectedId() {
        return selectedId;
    }

    public void setExpanded(String id, boolean expanded) {
        Item item = find(id);
        if (item != null) {
            item.expanded = expanded;
        }
    }

    private void rebuildRows() {
        rows.clear();
        for (Item root : roots) {
            addRows(root, 0);
        }
    }

    private void addRows(Item item, int left) {
        int rowY = y + padding + rows.size() * (rowHeight + gap) - scroll;
        rows.add(new Row(item, x + padding + left, rowY, Math.max(0, width - padding * 2 - left)));
        if (item.expanded) {
            for (Item child : item.children) {
                addRows(child, left + indent);
            }
        }
    }

    private boolean isShown(Row row) {
        return row.y + rowHeight >= y && row.y <= y + height;
    }

    private int contentHeight() {
        if (rows.isEmpty()) {
            return padding * 2;
        }
        return padding * 2 + rows.size() * rowHeight + (rows.size() - 1) * gap;
    }

    private int maxScroll() {
        return Math.max(0, contentHeight() - Math.max(0, height));
    }

    @Override
    public int preferredHeight() {
        rebuildRows();
        return contentHeight();
    }

    @Override
    public void render(int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        rebuildRows();
        if (height <= 0) {
            height = contentHeight();
        }
        int limited = Math.max(0, Math.min(scroll, maxScroll()));
        if (limited != scroll) {
            scroll = limited;
            rebuildRows();
        }
        Clip.draw(x, y, Math.max(0, width), Math.max(0, height), () -> {
            for (Row row : rows) {
                if (isShown(row)) renderRow(row, mouseX, mouseY);
            }
        });
    }

    private void renderRow(Row row, int mouseX, int mouseY) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        Item item = row.item;
        boolean hovered = enabled && contains(mouseX, mouseY)
            && inside(mouseX, mouseY, row.x, row.y, row.width, rowHeight);
        if (hovered) {
            Cursors.requestClickable(true);
            Gui.drawRect(row.x, row.y + 1, row.x + row.width, row.y + rowHeight - 1, UiTheme.ROW_HOVER);
        }
        if (item.selected) {
            Gui.drawRect(row.x, row.y + 2, row.x + 2, row.y + rowHeight - 2, UiTheme.TEXT_SELECTED);
        }
        int cursor = row.x + 6;
        if (item.icon != null) {
            item.icon.render(cursor, row.y + (rowHeight - UiTheme.ICON_SIZE) / 2, UiTheme.ICON_SIZE, UiTheme.ICON_SIZE);
            cursor += UiTheme.ICON_SIZE + 4;
        }
        int textWidth = Math.max(0, row.x + row.width - cursor - (item.hasChildren() ? 14 : 4) - 4);
        String display = item.label;
        if (font.getStringWidth(display) > textWidth) {
            display = font.trimStringToWidth(display, Math.max(0, textWidth - 6)) + "...";
        }
        int color = !enabled ? UiTheme.TEXT_DISABLED : item.selected || hovered ? UiTheme.TEXT_SELECTED : UiTheme.TEXT;
        UiSprites.enableBlend();
        font.drawStringWithShadow(display, cursor, row.y + (rowHeight - 8) / 2, color);
        if (item.hasChildren()) {
            UiIcon arrow = item.expanded ? UiIcons.EXPAND_MORE : UiIcons.CHEVRON_RIGHT;
            arrow.render(row.x + row.width - 14, row.y + (rowHeight - 12) / 2, 10, 12);
        }
    }

    private Row rowAt(int mouseX, int mouseY) {
        rebuildRows();
        if (!inside(mouseX, mouseY, x, y, width, height)) {
            return null;
        }
        for (Row row : rows) {
            if (inside(mouseX, mouseY, row.x, row.y, row.width, rowHeight)) return row;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (!visible || !enabled || button != 0) {
            return false;
        }
        Row row = rowAt(mouseX, mouseY);
        if (row == null) {
            return false;
        }
        if (row.item.hasChildren()) {
            row.item.expanded = !row.item.expanded;
            rebuildRows();
        }
        if (row.item.onPress != null) {
            UiSounds.playClick();
            row.item.onPress.run();
        } else if (row.item.hasChildren()) {
            UiSounds.playClick();
        }
        return true;
    }

    @Override
    public void mouseScrolled(int delta) {
        if (!visible || delta == 0 || maxScroll() == 0) {
            return;
        }
        scroll -= Integer.signum(delta) * (rowHeight + gap);
        scroll = Math.max(0, Math.min(maxScroll(), scroll));
    }

    /** Collects focus targets for all currently visible rows (used by gamepad navigation). */
    public List<FocusTarget> focusTargets() {
        List<FocusTarget> out = new ArrayList<FocusTarget>();
        if (!visible || !enabled) return out;
        rebuildRows();
        for (Row row : rows) {
            if (row.y >= y && row.y + rowHeight <= y + height)
                out.add(new FocusTarget("cat:" + row.item.id, row.x, row.y, Math.max(1, row.width), rowHeight));
        }
        return out;
    }
}
