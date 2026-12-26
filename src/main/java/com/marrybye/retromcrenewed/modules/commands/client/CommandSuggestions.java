package com.marrybye.retromcrenewed.modules.commands.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.ImmutableStringReader;
import com.marrybye.retromcrenewed.common.brigadier.Message;
import com.marrybye.retromcrenewed.common.brigadier.ParseResults;
import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContextBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.ParsedArgument;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestion;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.common.brigadier.tree.ArgumentCommandNode;
import com.marrybye.retromcrenewed.common.brigadier.tree.CommandNode;
import com.marrybye.retromcrenewed.common.brigadier.tree.LiteralCommandNode;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.common.client.gui.CursorType;
import com.marrybye.retromcrenewed.common.client.gui.Cursors;
import com.marrybye.retromcrenewed.common.client.text.ModernTextField;
import com.marrybye.retromcrenewed.common.text.FormatCodes;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.Suggest;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.arguments.LegacyArgument;

/** Suggestions, arguments, errors and colours of a command while it is typed: CommandSuggestions in 26.4. */
public final class CommandSuggestions {

    private static final Pattern WHITESPACE = Pattern.compile("(\\s+)");
    private static final EnumChatFormatting[] ARGUMENT_COLORS = { EnumChatFormatting.AQUA, EnumChatFormatting.YELLOW,
        EnumChatFormatting.GREEN, EnumChatFormatting.LIGHT_PURPLE, EnumChatFormatting.GOLD };
    private static final int LINE_HEIGHT = 12;
    private static final int FILL = 0xD0000000;
    private static final int SELECTED = 0xFFFFFF00;
    private static final int UNSELECTED = 0xFFAAAAAA;

    private final GuiScreen screen;
    private final GuiTextField input;
    private final ModernTextField field;
    private final FontRenderer font = Minecraft.getMinecraft().fontRenderer;
    /** The chat has the list above the field, a command block below it and takes only commands. */
    private final boolean chat;
    private final int lineLimit;
    private final int lineStartOffset;

    private final List<String> usage = new ArrayList<>();
    private int usageX;
    private int usageWidth;
    private boolean usageIsError;
    private ParseResults<SuggestionContext> parse;
    private CompletableFuture<Suggestions> pending;
    private SuggestionList list;
    private boolean allowSuggestions;
    private boolean keepSuggestions;

    CommandSuggestions(GuiScreen screen, GuiTextField input, boolean chat) {
        this.screen = screen;
        this.input = input;
        this.field = (ModernTextField) input;
        this.chat = chat;
        this.lineLimit = chat ? 10 : 7;
        this.lineStartOffset = chat ? 1 : 0;
        this.allowSuggestions = !chat;
        this.field.text$setFormatter(this::format);
        update();
        this.field.text$setResponder(text -> {
            this.allowSuggestions = true;
            update();
        });
    }

    public void setAllowSuggestions(boolean allow) {
        this.allowSuggestions = allow;
        if (!allow) hide();
    }

    private void hide() {
        this.list = null;
        this.field.text$setSuggestion(null);
    }

    /** The server has sent other commands. */
    void commandsChanged() {
        this.parse = null;
        update();
    }

    /** Returns whether the key has done something here. */
    public boolean keyPressed(int key) {
        if (this.list != null && this.list.keyPressed(key)) return true;
        if (key != Keyboard.KEY_TAB || !this.input.isFocused()) return false;
        if (this.chat || this.list != null) showSuggestions();
        return this.chat || this.list != null;
    }

    public boolean mouseScrolled(int scroll) {
        return this.list != null && this.list.mouseScrolled(scroll);
    }

    public boolean mouseClicked(int x, int y, int button) {
        return this.list != null && button == 0 && this.list.mouseClicked(x, y);
    }

    private void showSuggestions() {
        if (this.pending == null || !this.pending.isDone() || this.pending.isCompletedExceptionally()) return;
        Suggestions suggestions = this.pending.join();
        if (suggestions.isEmpty()) return;
        int width = 0;
        for (Suggestion suggestion : suggestions.getList())
            width = Math.max(width, this.font.getStringWidth(FormatCodes.protect(suggestion.getText())));
        int x = getScreenX(
            suggestions.getRange()
                .getStart(),
            width);
        this.list = new SuggestionList(x, this.chat ? this.screen.height - 12 : 72, width, sort(suggestions));
    }

    private int getScreenX(int position, int width) {
        int max = this.field.text$getScreenX(0) + this.input.getWidth() - width;
        return Math.max(0, Math.min(this.field.text$getScreenX(position), max));
    }

    private List<Suggestion> sort(Suggestions suggestions) {
        String before = this.input.getText()
            .substring(0, this.input.getCursorPosition());
        String word = before.substring(lastWord(before))
            .toLowerCase(Locale.ROOT);
        List<Suggestion> result = new ArrayList<>();
        List<Suggestion> others = new ArrayList<>();
        for (Suggestion suggestion : suggestions.getList()) {
            String text = suggestion.getText();
            (text.startsWith(word) || text.startsWith("minecraft:" + word) ? result : others).add(suggestion);
        }
        result.addAll(others);
        return result;
    }

    private void update() {
        String command = this.input.getText();
        CommandDispatcher<SuggestionContext> dispatcher = ClientCommands.getDispatcher();
        if (this.parse != null && !this.parse.getReader()
            .getString()
            .equals(command)) this.parse = null;
        if (!this.keepSuggestions) hide();
        this.usage.clear();
        if (dispatcher == null) return;
        StringReader reader = new StringReader(command);
        boolean slash = reader.canRead() && reader.peek() == '/';
        if (slash) reader.skip();
        int cursor = this.input.getCursorPosition();
        if (slash || !this.chat) {
            int start = this.chat ? 1 : reader.getCursor();
            if (this.parse == null) this.parse = dispatcher.parse(reader, ClientCommands.getSource());
            if (cursor < start || this.list != null && this.keepSuggestions) return;
            CompletableFuture<Suggestions> asked = dispatcher.getCompletionSuggestions(this.parse, cursor);
            this.pending = asked;
            // An answer of the server that comes too late belongs to an older text.
            asked.thenAccept(suggestions -> { if (this.pending == asked) showUsage(suggestions); });
        } else if (command.trim()
            .isEmpty()) {
                this.pending = null;
            } else {
                String before = command.substring(0, cursor);
                this.pending = Suggest.strings(
                    ClientCommands.getSource()
                        .onlinePlayerNames(),
                    new SuggestionsBuilder(before, lastWord(before)));
            }
    }

    private static int lastWord(String text) {
        int result = 0;
        Matcher matcher = WHITESPACE.matcher(text);
        while (matcher.find()) result = matcher.end();
        return result;
    }

    private static String message(CommandSyntaxException error) {
        IChatComponent message = Texts.fromMessage(error.getRawMessage());
        String context = error.getContext();
        return (context == null ? message
            : Texts.tr("command.context.parse_error", message, error.getCursor(), context)).getFormattedText();
    }

    private void showUsage(Suggestions suggestions) {
        ParseResults<SuggestionContext> parse = this.parse;
        if (parse == null) return;
        this.usage.clear();
        boolean trailing = false;
        if (this.input.getCursorPosition() == this.input.getText()
            .length()) {
            if (suggestions.isEmpty() && !parse.getExceptions()
                .isEmpty()) {
                boolean literals = false;
                for (CommandSyntaxException error : parse.getExceptions()
                    .values()) {
                    if (error.getType() == CommandSyntaxException.BUILT_IN_EXCEPTIONS.literalIncorrect())
                        literals = true;
                    else this.usage.add(message(error));
                }
                if (literals) this.usage.add(
                    message(
                        CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument()
                            .createWithContext(parse.getReader())));
            } else {
                trailing = parse.getReader()
                    .canRead();
            }
        }
        com.marrybye.retromcrenewed.common.brigadier.context.SuggestionContext<SuggestionContext> at = parse
            .getContext()
            .findSuggestionContext(this.input.getCursorPosition());
        this.usageIsError = !this.usage.isEmpty();
        if (this.usage.isEmpty()) {
            for (Map.Entry<CommandNode<SuggestionContext>, String> entry : ClientCommands.getDispatcher()
                .getSmartUsage(at.parent, ClientCommands.getSource())
                .entrySet()) {
                if (entry.getKey() instanceof LiteralCommandNode) continue;
                this.usage.add(EnumChatFormatting.GRAY + usageOf(entry.getKey(), entry.getValue(), at.parent));
            }
            if (this.usage.isEmpty() && trailing) {
                this.usageIsError = true;
                this.usage.add(message(Commands.getParseException(parse)));
            }
        }
        this.usage.replaceAll(FormatCodes::protect);
        this.usageWidth = 0;
        for (String line : this.usage) this.usageWidth = Math.max(this.usageWidth, this.font.getStringWidth(line));
        this.usageX = this.usage.isEmpty() ? 0 : getScreenX(at.startPos, this.usageWidth);
        this.list = null;
        if (this.allowSuggestions) showSuggestions();
    }

    /** Commands of 1.7.10 describe their arguments in a sentence: "/warp <name>". */
    private static String usageOf(CommandNode<SuggestionContext> node, String usage,
        CommandNode<SuggestionContext> parent) {
        if (!(node instanceof ArgumentCommandNode<?, ?>argument && argument.getType() instanceof LegacyArgument legacy)
            || legacy.getUsage()
                .isEmpty())
            return usage;
        String text = I18n.format(legacy.getUsage());
        String name = "/" + parent.getName() + " ";
        return text.startsWith(name) ? text.substring(name.length()) : text;
    }

    private String format(String text, int offset) {
        if (this.parse == null || !this.parse.getReader()
            .getString()
            .equals(this.input.getText())) return null;
        StringBuilder result = new StringBuilder();
        int done = 0;
        int color = -1;
        CommandContextBuilder<SuggestionContext> context = this.parse.getContext()
            .getLastChild();
        for (ParsedArgument<SuggestionContext, ?> argument : context.getArguments()
            .values()) {
            color = (color + 1) % ARGUMENT_COLORS.length;
            int start = Math.max(
                argument.getRange()
                    .getStart() - offset,
                0);
            if (start >= text.length()) break;
            int end = Math.min(
                argument.getRange()
                    .getEnd() - offset,
                text.length());
            if (end <= 0) continue;
            result.append(EnumChatFormatting.GRAY)
                .append(text, done, start)
                .append(ARGUMENT_COLORS[color])
                .append(text, start, end);
            done = end;
        }
        ImmutableStringReader reader = this.parse.getReader();
        if (reader.canRead()) {
            int start = Math.max(reader.getCursor() - offset, 0);
            if (start < text.length()) {
                int end = Math.min(start + reader.getRemainingLength(), text.length());
                result.append(EnumChatFormatting.GRAY)
                    .append(text, done, start)
                    .append(EnumChatFormatting.RED)
                    .append(text, start, end);
                done = end;
            }
        }
        return FormatCodes.protect(
            result.append(EnumChatFormatting.GRAY)
                .append(text, done, text.length())
                .toString());
    }

    /** Returns a tooltip for the mouse, or null. */
    public String draw(int mouseX, int mouseY) {
        // Above the tooltips of the chat.
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, 400.0F);
        String tooltip = drawAll(mouseX, mouseY);
        GL11.glPopMatrix();
        return tooltip;
    }

    private String drawAll(int mouseX, int mouseY) {
        String tooltip = this.list == null ? null : this.list.draw(mouseX, mouseY);
        // 26.4 hides the arguments while the list is open. Here both are visible, but no mistakes of unfinished words.
        if (this.list != null && this.usageIsError) return tooltip;
        int bottom = this.chat ? this.screen.height - 27 : 72;
        if (this.list != null) bottom = this.chat ? this.list.y - 2 - LINE_HEIGHT : this.list.y + this.list.height + 2;
        for (int i = 0; i < this.usage.size(); i++) {
            int y = this.chat ? bottom - LINE_HEIGHT * i : bottom + LINE_HEIGHT * i;
            Gui.drawRect(this.usageX - 1, y, this.usageX + this.usageWidth + 1, y + LINE_HEIGHT, FILL);
            this.font.drawStringWithShadow(this.usage.get(i), this.usageX, y + 2, 0xFFFFFFFF);
        }
        return tooltip;
    }

    private final class SuggestionList {

        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final String original = CommandSuggestions.this.input.getText();
        private final List<Suggestion> entries;
        private int offset;
        private int current;
        private int lastMouseX;
        private int lastMouseY;
        private boolean tabCycles;

        SuggestionList(int x, int y, int width, List<Suggestion> entries) {
            this.entries = entries;
            this.width = width + 1;
            this.height = Math.min(entries.size(), CommandSuggestions.this.lineLimit) * LINE_HEIGHT;
            // The field of the chat has no border, that of a command block has one.
            this.x = CommandSuggestions.this.chat ? x - 1 : x;
            this.y = CommandSuggestions.this.chat ? y - 3 - this.height : y - 1;
            select(0);
        }

        private boolean contains(int mouseX, int mouseY) {
            return mouseX >= this.x && mouseX < this.x + this.width
                && mouseY >= this.y
                && mouseY < this.y + this.height;
        }

        private void dots(int y) {
            for (int i = 0; i < this.width; i += 2) Gui.drawRect(this.x + i, y, this.x + i + 1, y + 1, 0xFFFFFFFF);
        }

        String draw(int mouseX, int mouseY) {
            int lines = this.height / LINE_HEIGHT;
            boolean previous = this.offset > 0;
            boolean next = this.entries.size() > this.offset + lines;
            boolean moved = this.lastMouseX != mouseX || this.lastMouseY != mouseY;
            this.lastMouseX = mouseX;
            this.lastMouseY = mouseY;
            int bottom = this.y + this.height;
            if (previous || next) {
                Gui.drawRect(this.x, this.y - 1, this.x + this.width, this.y, FILL);
                Gui.drawRect(this.x, bottom, this.x + this.width, bottom + 1, FILL);
                if (previous) dots(this.y - 1);
                if (next) dots(bottom);
            }
            boolean hovered = false;
            Gui.drawRect(this.x, this.y, this.x + this.width, bottom, FILL);
            for (int i = 0; i < lines; i++) {
                int top = this.y + LINE_HEIGHT * i;
                if (mouseX > this.x && mouseX < this.x + this.width && mouseY > top && mouseY < top + LINE_HEIGHT) {
                    if (moved) select(i + this.offset);
                    hovered = true;
                }
                CommandSuggestions.this.font.drawStringWithShadow(
                    FormatCodes.protect(
                        this.entries.get(i + this.offset)
                            .getText()),
                    this.x + 1,
                    top + 2,
                    i + this.offset == this.current ? SELECTED : UNSELECTED);
            }
            if (contains(mouseX, mouseY)) Cursors.request(CursorType.POINTING_HAND);
            Message tooltip = this.entries.get(this.current)
                .getTooltip();
            return hovered && tooltip != null ? Texts.fromMessage(tooltip)
                .getFormattedText() : null;
        }

        boolean mouseClicked(int mouseX, int mouseY) {
            if (!contains(mouseX, mouseY)) return false;
            select((mouseY - this.y) / LINE_HEIGHT + this.offset);
            use();
            return true;
        }

        private void scrollTo(int line) {
            this.offset = Math.max(0, Math.min(line, this.entries.size() - CommandSuggestions.this.lineLimit));
        }

        boolean mouseScrolled(int scroll) {
            if (!contains(Cursors.mouseX(), Cursors.mouseY())) return false;
            scrollTo(this.offset - scroll);
            return true;
        }

        boolean keyPressed(int key) {
            switch (key) {
                case Keyboard.KEY_UP, Keyboard.KEY_DOWN -> {
                    cycle(key == Keyboard.KEY_UP ? -1 : 1);
                    this.tabCycles = false;
                }
                case Keyboard.KEY_TAB -> {
                    if (this.tabCycles) cycle(GuiScreen.isShiftKeyDown() ? -1 : 1);
                    use();
                }
                case Keyboard.KEY_ESCAPE -> hide();
                default -> {
                    return false;
                }
            }
            return true;
        }

        private void cycle(int direction) {
            select(this.current + direction);
            if (this.current < this.offset) scrollTo(this.current);
            else if (this.current > this.offset + CommandSuggestions.this.lineLimit - 1)
                scrollTo(this.current + CommandSuggestions.this.lineStartOffset - CommandSuggestions.this.lineLimit);
        }

        private void select(int index) {
            this.current = Math.floorMod(index, this.entries.size());
            String typed = CommandSuggestions.this.input.getText();
            String whole = this.entries.get(this.current)
                .apply(this.original);
            CommandSuggestions.this.field
                .text$setSuggestion(whole.startsWith(typed) ? whole.substring(typed.length()) : null);
        }

        private void use() {
            Suggestion suggestion = this.entries.get(this.current);
            CommandSuggestions.this.keepSuggestions = true;
            CommandSuggestions.this.input.setText(suggestion.apply(this.original));
            CommandSuggestions.this.input.setCursorPosition(
                suggestion.getRange()
                    .getStart()
                    + suggestion.getText()
                        .length());
            select(this.current);
            CommandSuggestions.this.keepSuggestions = false;
            this.tabCycles = true;
        }
    }
}
