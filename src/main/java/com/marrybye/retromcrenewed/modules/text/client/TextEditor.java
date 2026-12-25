package com.marrybye.retromcrenewed.modules.text.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.MathHelper;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;

/** MultilineTextField and MultiLineEditBox of 26.4 without scrolling: text with a cursor and a selection. */
final class TextEditor {

    private static final long DOUBLE_CLICK_TIME = 250L;
    private static final long BLINK_TIME = 300L;
    private static final int LINE_SEEK_PIXEL_BIAS = 2;
    private static final int COLOR = 0xFF000000;

    private final FontRenderer font;
    private final int width;
    private final int lineHeight;
    private final int lineLimit;
    private final int characterLimit;
    private final boolean centered;
    private final Consumer<String> listener;
    private final List<Line> lines = new ArrayList<>();

    private String value = "";
    private int cursor;
    private int selectCursor;
    private boolean selecting;
    /** The mouse was pressed here, not on a button. */
    private boolean pressed;
    private int x;
    private int y;
    private long focusedTime = Minecraft.getSystemTime();
    private long clickTime;

    TextEditor(FontRenderer font, int width, int lineHeight, int lineLimit, int characterLimit, boolean centered,
        Consumer<String> listener) {
        this.font = font;
        this.width = width;
        this.lineHeight = lineHeight;
        this.lineLimit = lineLimit;
        this.characterLimit = characterLimit;
        this.centered = centered;
        this.listener = listener;
        this.reflow();
    }

    TextEditor at(int x, int y) {
        this.x = x;
        this.y = y;
        return this;
    }

    /** Also takes texts that are longer than what can be written here. */
    TextEditor setValue(String value) {
        this.value = value;
        this.cursor = value.length();
        this.selectCursor = this.cursor;
        this.reflow();
        return this;
    }

    void focus() {
        this.focusedTime = Minecraft.getSystemTime();
        this.cursor = this.value.length();
        this.selectCursor = this.cursor;
    }

    // Text

    private void insert(String input) {
        int begin = Math.min(this.cursor, this.selectCursor);
        int end = Math.max(this.cursor, this.selectCursor);
        StringBuilder text = new StringBuilder();
        for (char c : input.toCharArray()) {
            if (ChatAllowedCharacters.isAllowedCharacter(c) || c == '\n' && this.lineLimit > 1) text.append(c);
        }
        int room = Math.max(0, this.characterLimit - (this.value.length() - (end - begin)));
        if (text.length() > room) text.setLength(room);
        String changed = this.value.substring(0, begin) + text + this.value.substring(end);
        if (changed.equals(this.value) || lineCount(changed) > this.lineLimit && changed.length() > this.value.length())
            return;
        this.value = changed;
        this.cursor = begin + text.length();
        this.selectCursor = this.cursor;
        this.reflow();
        this.listener.accept(this.value);
    }

    /** @param target the text between the cursor and this place is deleted, unless there is a selection */
    private void deleteTo(int target) {
        if (this.cursor == this.selectCursor) {
            this.selectCursor = MathHelper.clamp_int(target, 0, this.value.length());
        }
        this.insert("");
    }

    private void seek(int position) {
        this.cursor = MathHelper.clamp_int(position, 0, this.value.length());
        if (!this.selecting) this.selectCursor = this.cursor;
        this.focusedTime = Minecraft.getSystemTime();
    }

    private void seekLine(int offset) {
        int index = this.lineAtCursor();
        int left = this.width(this.lines.get(index), this.cursor) + LINE_SEEK_PIXEL_BIAS;
        Line line = this.lines.get(MathHelper.clamp_int(index + offset, 0, this.lines.size() - 1));
        this.seek(this.positionAt(line, left));
    }

    private int previousWord(int from) {
        int start = from;
        while (start > 0 && Character.isWhitespace(this.value.charAt(start - 1))) start--;
        while (start > 0 && !Character.isWhitespace(this.value.charAt(start - 1))) start--;
        return start;
    }

    private int nextWord(int from) {
        int start = this.endOfWord(from);
        while (start < this.value.length() && Character.isWhitespace(this.value.charAt(start))) start++;
        return start;
    }

    private int endOfWord(int from) {
        int end = from;
        while (end < this.value.length() && !Character.isWhitespace(this.value.charAt(end))) end++;
        return end;
    }

    private String selectedText() {
        return this.value.substring(Math.min(this.cursor, this.selectCursor), Math.max(this.cursor, this.selectCursor));
    }

    // Input

    /** @return whether the key means something here */
    boolean keyTyped(char typed, int key) {
        this.selecting = GuiScreen.isShiftKeyDown();
        boolean control = GuiScreen.isCtrlKeyDown();
        switch (typed) {
            case 1: // Ctrl+A
                this.cursor = this.value.length();
                this.selectCursor = 0;
                return true;
            case 3: // Ctrl+C
                this.copy();
                return true;
            case 22: // Ctrl+V
                this.insert(GuiScreen.getClipboardString());
                return true;
            case 24: // Ctrl+X
                this.copy();
                this.insert("");
                return true;
            default:
        }
        switch (key) {
            case Keyboard.KEY_BACK:
                this.deleteTo(control ? this.previousWord(this.cursor) : this.cursor - 1);
                return true;
            case Keyboard.KEY_DELETE:
                this.deleteTo(control ? this.nextWord(this.cursor) : this.cursor + 1);
                return true;
            case Keyboard.KEY_RETURN:
            case Keyboard.KEY_NUMPADENTER:
                this.insert("\n");
                return true;
            case Keyboard.KEY_LEFT:
                this.seek(control ? this.previousWord(this.cursor) : this.cursor - 1);
                return true;
            case Keyboard.KEY_RIGHT:
                this.seek(control ? this.nextWord(this.cursor) : this.cursor + 1);
                return true;
            case Keyboard.KEY_UP:
                this.seekLine(-1);
                return true;
            case Keyboard.KEY_DOWN:
                this.seekLine(1);
                return true;
            case Keyboard.KEY_HOME:
                this.seek(control ? 0 : this.lines.get(this.lineAtCursor()).begin);
                return true;
            case Keyboard.KEY_END:
                this.seek(control ? this.value.length() : this.lines.get(this.lineAtCursor()).end);
                return true;
            default:
                if (!ChatAllowedCharacters.isAllowedCharacter(typed)) return false;
                this.insert(Character.toString(typed));
                return true;
        }
    }

    /** An empty selection leaves the clipboard as it is. */
    private void copy() {
        if (this.cursor != this.selectCursor) GuiScreen.setClipboardString(this.selectedText());
    }

    private boolean isMouseOver(int mouseX, int mouseY) {
        int height = this.lineLimit * this.lineHeight;
        return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y && mouseY < this.y + height;
    }

    /** @return whether the mouse is over the text */
    boolean click(int mouseX, int mouseY) {
        this.pressed = this.isMouseOver(mouseX, mouseY);
        if (!this.pressed) return false;
        long now = Minecraft.getSystemTime();
        int before = this.cursor;
        this.selecting = GuiScreen.isShiftKeyDown();
        this.seek(this.positionAt(mouseX, mouseY));
        if (this.cursor == before && now - this.clickTime < DOUBLE_CLICK_TIME) {
            int start = this.previousWord(this.cursor);
            this.selecting = false;
            this.seek(start);
            this.selecting = true;
            this.seek(this.endOfWord(start));
        }
        this.clickTime = now;
        return true;
    }

    void drag(int mouseX, int mouseY) {
        if (!this.pressed) return;
        this.selecting = true;
        this.seek(this.positionAt(mouseX, mouseY));
    }

    private int positionAt(int mouseX, int mouseY) {
        int row = MathHelper.floor_double((double) (mouseY - this.y) / this.lineHeight);
        Line line = this.lines.get(MathHelper.clamp_int(row, 0, this.lines.size() - 1));
        return this.positionAt(line, mouseX - this.left(line));
    }

    private int positionAt(Line line, int left) {
        int position = line.begin;
        while (position < line.end && this.width(line, position + 1) <= left) position++;
        return position;
    }

    // Drawing

    void draw(boolean focused, int mouseX, int mouseY) {
        int shown = Math.min(this.lines.size(), this.lineLimit);
        int cursorLine = this.lineAtCursor();
        boolean showCursor = focused && (Minecraft.getSystemTime() - this.focusedTime) / BLINK_TIME % 2L == 0L;
        for (int i = 0; i < shown; i++) {
            Line line = this.lines.get(i);
            int left = this.left(line);
            int top = this.y + i * this.lineHeight;
            this.font.drawString(line.format + this.value.substring(line.begin, line.end), left, top, COLOR);
            if (showCursor && i == cursorLine) {
                int cursorX = left + this.width(line, this.cursor);
                if (this.cursor < this.value.length()) {
                    Gui.drawRect(cursorX, top - 1, cursorX + 1, top + 10, COLOR);
                } else {
                    this.font.drawString("_", cursorX, top, COLOR);
                }
            }
            if (focused) this.drawSelection(line, left, top);
        }
        if (focused && this.isMouseOver(mouseX, mouseY)) Cursors.request(CursorType.IBEAM);
    }

    private void drawSelection(Line line, int left, int top) {
        int begin = Math.max(line.begin, Math.min(this.cursor, this.selectCursor));
        int end = Math.max(this.cursor, this.selectCursor);
        if (this.cursor == this.selectCursor || begin > line.end || end < line.begin) return;
        // The line break is selected as well.
        int right = end > line.end && !this.centered ? this.x + this.width : left + this.width(line, end);
        invert(left + this.width(line, begin), top, right, top + 9);
    }

    /** Like the selection of GuiTextField. */
    private static void invert(int left, int top, int right, int bottom) {
        GL11.glColor4f(0.0F, 0.0F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_COLOR_LOGIC_OP);
        GL11.glLogicOp(GL11.GL_OR_REVERSE);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertex(left, bottom, 0.0D);
        tessellator.addVertex(right, bottom, 0.0D);
        tessellator.addVertex(right, top, 0.0D);
        tessellator.addVertex(left, top, 0.0D);
        tessellator.draw();
        GL11.glDisable(GL11.GL_COLOR_LOGIC_OP);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private int left(Line line) {
        return this.centered ? this.x + (this.width - this.width(line, line.end)) / 2 : this.x;
    }

    private int width(Line line, int end) {
        String text = this.value.substring(line.begin, MathHelper.clamp_int(end, line.begin, line.end));
        return this.font.getStringWidth(line.format + text);
    }

    // Lines

    /** A space at which the last line was broken is in none of them. */
    private int lineAtCursor() {
        for (int i = 0; i < this.lines.size(); i++) {
            if (this.cursor >= this.lines.get(i).begin && this.cursor <= this.lines.get(i).end) return i;
        }
        return this.lines.size() - 1;
    }

    private void reflow() {
        this.lines.clear();
        this.split(this.value, this.lines);
    }

    private int lineCount(String text) {
        List<Line> result = new ArrayList<>();
        this.split(text, result);
        return result.size();
    }

    /** StringSplitter.splitLines, with an empty line for the end of the text. */
    private void split(String text, List<Line> result) {
        String format = "";
        int start = 0;
        int size = text.length();
        while (start < size) {
            int lastSpace = -1;
            int end = -1;
            int next = -1;
            for (int i = start; i < size && end < 0; i++) {
                char c = text.charAt(i);
                if (c == '\n') {
                    end = i;
                    next = i + 1;
                    break;
                }
                if (c == ' ') lastSpace = i;
                if (i > start && this.font.getStringWidth(format + text.substring(start, i + 1)) > this.width) {
                    end = lastSpace < 0 ? i : lastSpace;
                    next = lastSpace < 0 ? i : lastSpace + 1;
                }
            }
            if (end < 0) {
                result.add(new Line(start, size, format));
                return;
            }
            result.add(new Line(start, end, format));
            format = formatAfter(format + text.substring(start, end));
            start = next;
        }
        if (size == 0 || text.charAt(size - 1) == '\n') result.add(new Line(size, size, format));
    }

    /** Books of commands and mods contain formatting codes, which also hold in the next line. */
    private static String formatAfter(String text) {
        String format = "";
        for (int i = text.indexOf('\u00a7'); i >= 0 && i + 1 < text.length(); i = text.indexOf('\u00a7', i + 2)) {
            char code = Character.toLowerCase(text.charAt(i + 1));
            boolean style = code >= 'k' && code <= 'o';
            if (code == 'r') format = "";
            else format = (style ? format : "") + '\u00a7' + code;
        }
        return format;
    }

    private static final class Line {

        final int begin;
        final int end;
        /** Codes of the lines above. */
        final String format;

        Line(int begin, int end, String format) {
            this.begin = begin;
            this.end = end;
            this.format = format;
        }
    }
}
