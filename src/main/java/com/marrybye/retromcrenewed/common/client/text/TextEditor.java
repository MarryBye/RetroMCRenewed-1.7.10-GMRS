package com.marrybye.retromcrenewed.common.client.text;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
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
import com.marrybye.retromcrenewed.common.text.StyledText;
import com.marrybye.retromcrenewed.common.text.TextStyle;

/**
 * MultilineTextField and MultiLineEditBox of 26.4 without scrolling: text with a cursor and a selection. Other than
 * there, the letters may have styles, and changes can be taken back.
 */
public final class TextEditor {

    private static final long DOUBLE_CLICK_TIME = 250L;
    private static final long BLINK_TIME = 300L;
    private static final int LINE_SEEK_PIXEL_BIAS = 2;
    private static final int OPAQUE = 0xFF000000;
    private static final int MAX_UNDO = 100;

    /** The last copied text with its styles, for which the clipboard has no place. */
    private static StyledText copied = StyledText.EMPTY;

    private final FontRenderer font;
    private final int width;
    private final int lineHeight;
    private final int lineLimit;
    private final int characterLimit;
    private final boolean centered;
    private final Consumer<String> listener;
    private final List<Line> lines = new ArrayList<>();
    private final Deque<State> undo = new ArrayDeque<>();
    private final Deque<State> redo = new ArrayDeque<>();

    private StyledText value = StyledText.EMPTY;
    /** Of the next letter that is written. */
    private int style;
    private int color = OPAQUE;
    private boolean styled;
    private int cursor;
    private int selectCursor;
    private boolean selecting;
    /** Letters that are typed one after another are taken back together. */
    private boolean typing;
    /** The mouse was pressed here, not on a button. */
    private boolean pressed;
    private int x;
    private int y;
    private long focusedTime = Minecraft.getSystemTime();
    private long clickTime;
    private int clicks;

    /** @param listener gets the text with formatting codes after every change */
    public TextEditor(FontRenderer font, int width, int lineHeight, int lineLimit, int characterLimit, boolean centered,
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

    public TextEditor at(int x, int y) {
        this.x = x;
        this.y = y;
        return this;
    }

    /** Lets the player change the style of the letters. */
    public TextEditor styled() {
        this.styled = true;
        return this;
    }

    /** Also takes texts that are longer than what can be written here. */
    public TextEditor setValue(String codes) {
        this.value = StyledText.parse(codes);
        this.undo.clear();
        this.redo.clear();
        this.reflow();
        this.focus();
        return this;
    }

    /** The colour of letters without one of their own, 0xRRGGBB. */
    public TextEditor setColor(int color) {
        this.color = OPAQUE | color;
        return this;
    }

    public void focus() {
        this.selecting = false;
        this.seek(this.value.length());
    }

    // Text

    private static final class State {

        final StyledText value;
        final int cursor;
        final int selectCursor;

        State(TextEditor editor) {
            this.value = editor.value;
            this.cursor = editor.cursor;
            this.selectCursor = editor.selectCursor;
        }
    }

    private int selectionStart() {
        return Math.min(this.cursor, this.selectCursor);
    }

    private int selectionEnd() {
        return Math.max(this.cursor, this.selectCursor);
    }

    /** Every change of the text or its styles goes through here. */
    private void change(StyledText changed) {
        if (changed.equals(this.value)) return;
        this.undo.push(new State(this));
        if (this.undo.size() > MAX_UNDO) this.undo.removeLast();
        this.redo.clear();
        this.show(changed);
    }

    private void show(StyledText changed) {
        this.value = changed;
        this.reflow();
        this.listener.accept(changed.toCodes());
    }

    private void restore(Deque<State> from, Deque<State> to) {
        if (from.isEmpty()) return;
        to.push(new State(this));
        State state = from.pop();
        this.show(state.value);
        this.cursor = state.cursor;
        this.selectCursor = state.selectCursor;
        this.takeStyle();
        this.typing = false;
    }

    private void insert(StyledText input, boolean byTyping) {
        int begin = this.selectionStart();
        int end = this.selectionEnd();
        StyledText text = this.filter(input);
        int room = Math.max(0, this.characterLimit - (this.value.length() - (end - begin)));
        if (text.length() > room) text = text.substring(0, room);
        StyledText changed = this.value.replace(begin, end, text);
        if (changed.plain.equals(this.value.plain) && changed.equals(this.value)
            || changed.length() > this.value.length() && this.split(changed)
                .size() > this.lineLimit)
            return;
        // A new word begins a new step.
        boolean continues = byTyping && this.typing && !input.plain.equals(" ") && begin == end;
        if (continues) this.show(changed);
        else this.change(changed);
        this.typing = byTyping;
        this.cursor = begin + text.length();
        this.selectCursor = this.cursor;
        this.focusedTime = Minecraft.getSystemTime();
    }

    private StyledText filter(StyledText input) {
        StyledText result = input;
        for (int i = input.length() - 1; i >= 0; i--) {
            char c = input.plain.charAt(i);
            if (!ChatAllowedCharacters.isAllowedCharacter(c) && (c != '\n' || this.lineLimit == 1))
                result = result.replace(i, i + 1, StyledText.EMPTY);
        }
        return this.styled ? result : result.withoutStyles(0, result.length());
    }

    /** @param target the text between the cursor and this place is deleted, unless there is a selection */
    private void deleteTo(int target) {
        if (this.cursor == this.selectCursor) {
            this.selectCursor = MathHelper.clamp_int(target, 0, this.value.length());
        }
        this.insert(StyledText.EMPTY, false);
    }

    private void seek(int position) {
        this.cursor = MathHelper.clamp_int(position, 0, this.value.length());
        if (!this.selecting) this.selectCursor = this.cursor;
        this.focusedTime = Minecraft.getSystemTime();
        this.typing = false;
        this.takeStyle();
    }

    /** New letters look like the one before the cursor. */
    private void takeStyle() {
        if (this.value.length() > 0) this.style = this.value.getStyle(Math.max(0, this.selectionStart() - 1));
    }

    private void seekLine(int offset) {
        int index = this.lineAtCursor();
        int left = this.width(this.lines.get(index), this.cursor) + LINE_SEEK_PIXEL_BIAS;
        Line line = this.lines.get(MathHelper.clamp_int(index + offset, 0, this.lines.size() - 1));
        this.seek(this.positionAt(line, left));
    }

    private void select(int begin, int end) {
        this.selecting = false;
        this.seek(begin);
        this.selecting = true;
        this.seek(end);
    }

    private int previousWord(int from) {
        int start = from;
        while (start > 0 && Character.isWhitespace(this.value.plain.charAt(start - 1))) start--;
        while (start > 0 && !Character.isWhitespace(this.value.plain.charAt(start - 1))) start--;
        return start;
    }

    private int nextWord(int from) {
        int start = this.endOfWord(from);
        while (start < this.value.length() && Character.isWhitespace(this.value.plain.charAt(start))) start++;
        return start;
    }

    private int endOfWord(int from) {
        int end = from;
        while (end < this.value.length() && !Character.isWhitespace(this.value.plain.charAt(end))) end++;
        return end;
    }

    // Styles

    /** Whether the selection, or without one the next letter, has the style. */
    boolean has(int flag) {
        return this.cursor == this.selectCursor ? TextStyle.has(this.style, flag)
            : this.value.has(this.selectionStart(), this.selectionEnd(), flag);
    }

    void toggle(int flag) {
        if (!this.styled) return;
        boolean on = !this.has(flag);
        this.style = on ? this.style | flag : this.style & ~flag;
        this.change(this.value.withFlag(this.selectionStart(), this.selectionEnd(), flag, on));
    }

    /** @param rgb -1 for no colour of its own */
    void setLetterColor(int rgb) {
        if (!this.styled) return;
        this.style = rgb < 0 ? TextStyle.withoutColor(this.style) : TextStyle.withColor(this.style, rgb);
        this.change(this.value.withColor(this.selectionStart(), this.selectionEnd(), rgb));
    }

    /** From the colour of the first letter to this one, over the selection or everything. */
    void setGradient(int rgb) {
        if (!this.styled || this.value.length() == 0) return;
        boolean all = this.cursor == this.selectCursor;
        int begin = all ? 0 : this.selectionStart();
        int first = this.value.getStyle(begin);
        int from = TextStyle.has(first, TextStyle.COLORED) ? first & TextStyle.RGB : this.color & TextStyle.RGB;
        this.change(this.value.withGradient(begin, all ? this.value.length() : this.selectionEnd(), from, rgb));
    }

    /** The colour of the next letter, or -1. */
    int getLetterColor() {
        return TextStyle.has(this.style, TextStyle.COLORED) ? this.style & TextStyle.RGB : -1;
    }

    void clearStyles() {
        this.style = TextStyle.NONE;
        this.change(this.value.withoutStyles(this.selectionStart(), this.selectionEnd()));
    }

    // Input

    /** @return whether the key means something here */
    public boolean keyTyped(char typed, int key) {
        this.selecting = GuiScreen.isShiftKeyDown();
        // Alt Gr is Ctrl and Alt on Windows, and writes letters.
        boolean alt = Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU);
        boolean control = GuiScreen.isCtrlKeyDown() && !alt;
        if (control && this.useShortcut(key)) return true;
        switch (key) {
            case Keyboard.KEY_BACK:
                this.deleteTo(control ? this.previousWord(this.cursor) : this.cursor - 1);
                return true;
            case Keyboard.KEY_DELETE:
                this.deleteTo(control ? this.nextWord(this.cursor) : this.cursor + 1);
                return true;
            case Keyboard.KEY_RETURN:
            case Keyboard.KEY_NUMPADENTER:
                this.insert(StyledText.of("\n", this.style), false);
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
                this.insert(StyledText.of(Character.toString(typed), this.style), true);
                return true;
        }
    }

    /** By the key and not by the letter, which is another one on many keyboards. */
    private boolean useShortcut(int key) {
        switch (key) {
            case Keyboard.KEY_A -> this.select(0, this.value.length());
            case Keyboard.KEY_C -> this.copy();
            case Keyboard.KEY_X -> {
                this.copy();
                this.insert(StyledText.EMPTY, false);
            }
            case Keyboard.KEY_V -> this.paste();
            case Keyboard.KEY_Z -> {
                if (this.selecting) this.restore(this.redo, this.undo);
                else this.restore(this.undo, this.redo);
            }
            case Keyboard.KEY_Y -> this.restore(this.redo, this.undo);
            case Keyboard.KEY_B -> this.toggle(TextStyle.BOLD);
            case Keyboard.KEY_I -> this.toggle(TextStyle.ITALIC);
            case Keyboard.KEY_U -> this.toggle(TextStyle.UNDERLINED);
            default -> {
                return false;
            }
        }
        return true;
    }

    /** An empty selection leaves the clipboard as it is. */
    private void copy() {
        if (this.cursor == this.selectCursor) return;
        copied = this.value.substring(this.selectionStart(), this.selectionEnd());
        GuiScreen.setClipboardString(copied.plain);
    }

    private void paste() {
        String text = GuiScreen.getClipboardString()
            .replace("\r", "");
        if (text.equals(copied.plain)) this.insert(copied, false);
        else if (text.indexOf('\u00a7') >= 0) this.insert(StyledText.parse(text), false);
        else this.insert(StyledText.of(text, this.style), false);
    }

    private boolean isMouseOver(int mouseX, int mouseY) {
        int height = this.lineLimit * this.lineHeight;
        return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y && mouseY < this.y + height;
    }

    /** @return whether the mouse is over the text */
    public boolean click(int mouseX, int mouseY) {
        this.pressed = this.isMouseOver(mouseX, mouseY);
        if (!this.pressed) return false;
        long now = Minecraft.getSystemTime();
        int position = this.positionAt(mouseX, mouseY);
        boolean again = now - this.clickTime < DOUBLE_CLICK_TIME;
        this.clicks = again ? this.clicks + 1 : 1;
        this.clickTime = now;
        if (this.clicks == 2) {
            int start = this.previousWord(position);
            this.select(start, this.endOfWord(start));
        } else if (this.clicks > 2) {
            Line line = this.lines.get(this.lineAt(position));
            this.select(line.begin, line.end);
        } else {
            this.selecting = GuiScreen.isShiftKeyDown();
            this.seek(position);
        }
        return true;
    }

    public void drag(int mouseX, int mouseY) {
        // The mouse also trembles during a double click.
        if (!this.pressed || this.clicks > 1) return;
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
        int right = 0;
        while (position < line.end && (right += this.advance(this.value, position)) <= left) position++;
        return position;
    }

    // Drawing

    public void draw(boolean focused, int mouseX, int mouseY) {
        int shown = Math.min(this.lines.size(), this.lineLimit);
        int cursorLine = this.lineAtCursor();
        boolean showCursor = focused && (Minecraft.getSystemTime() - this.focusedTime) / BLINK_TIME % 2L == 0L;
        for (int i = 0; i < shown; i++) {
            Line line = this.lines.get(i);
            int left = this.left(line);
            int top = this.y + i * this.lineHeight;
            this.font.drawString(line.codes, left, top, this.color);
            if (showCursor && i == cursorLine) {
                int cursorX = left + this.width(line, this.cursor);
                if (this.cursor < this.value.length()) {
                    Gui.drawRect(cursorX, top - 1, cursorX + 1, top + 10, this.color);
                } else {
                    this.font.drawString("_", cursorX, top, this.color);
                }
            }
            if (focused) this.drawSelection(line, left, top);
        }
        if (focused && this.isMouseOver(mouseX, mouseY)) Cursors.request(CursorType.IBEAM);
    }

    private void drawSelection(Line line, int left, int top) {
        int begin = Math.max(line.begin, this.selectionStart());
        int end = this.selectionEnd();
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
        int width = 0;
        for (int i = line.begin; i < MathHelper.clamp_int(end, line.begin, line.end); i++)
            width += this.advance(this.value, i);
        return width;
    }

    private int advance(StyledText text, int index) {
        int advance = this.font.getCharWidth(text.plain.charAt(index));
        return advance > 0 && TextStyle.has(text.getStyle(index), TextStyle.BOLD) ? advance + 1 : advance;
    }

    // Lines

    private static final class Line {

        final int begin;
        final int end;
        final String codes;

        Line(StyledText text, int begin, int end) {
            this.begin = begin;
            this.end = end;
            this.codes = text.toCodes(begin, end);
        }
    }

    private int lineAtCursor() {
        return this.lineAt(this.cursor);
    }

    /** A space at which the last line was broken is in none of them. */
    private int lineAt(int position) {
        for (int i = 0; i < this.lines.size(); i++) {
            if (position >= this.lines.get(i).begin && position <= this.lines.get(i).end) return i;
        }
        return this.lines.size() - 1;
    }

    private void reflow() {
        this.lines.clear();
        this.lines.addAll(this.split(this.value));
    }

    /** StringSplitter.splitLines, with an empty line for the end of the text. */
    private List<Line> split(StyledText text) {
        List<Line> result = new ArrayList<>();
        int size = text.length();
        int start = 0;
        int lastSpace = -1;
        int width = 0;
        for (int i = 0; i < size; i++) {
            char c = text.plain.charAt(i);
            if (c == '\n') {
                result.add(new Line(text, start, i));
                start = i + 1;
                lastSpace = -1;
                width = 0;
                continue;
            }
            if (c == ' ') lastSpace = i;
            width += this.advance(text, i);
            if (width <= this.width || i == start) continue;
            int end = lastSpace < 0 ? i : lastSpace;
            result.add(new Line(text, start, end));
            start = lastSpace < 0 ? i : lastSpace + 1;
            // The word that did not fit goes on in the next line.
            i = start - 1;
            lastSpace = -1;
            width = 0;
        }
        if (start < size || size == 0 || text.plain.charAt(size - 1) == '\n') result.add(new Line(text, start, size));
        return result;
    }
}
