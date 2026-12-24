package com.marrybye.retromcrenewed.modules.commands.nbt;

import java.util.List;
import java.util.TreeSet;
import java.util.function.IntConsumer;
import java.util.regex.Pattern;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

/** Writes NBT as SNBT, coloured like TextComponentTagVisitor does in 26.4 or plain. */
public final class NbtText {

    private static final int MAX_DEPTH = 64;
    private static final int MAX_LENGTH = 128;
    private static final Pattern SIMPLE = Pattern.compile("[A-Za-z0-9._+-]+");

    private final boolean pretty;
    private final IChatComponent result = new ChatComponentText("");
    private final StringBuilder plain = new StringBuilder();

    private NbtText(boolean pretty) {
        this.pretty = pretty;
    }

    public static IChatComponent pretty(NBTBase value) {
        NbtText text = new NbtText(true);
        text.write(value, 0);
        return text.result;
    }

    public static String plain(NBTBase value) {
        NbtText text = new NbtText(false);
        text.write(value, 0);
        return text.plain.toString();
    }

    private NbtText add(String text, EnumChatFormatting color) {
        if (!this.pretty) {
            this.plain.append(text);
            return this;
        }
        IChatComponent part = new ChatComponentText(text);
        if (color != null) part.getChatStyle()
            .setColor(color);
        this.result.appendSibling(part);
        return this;
    }

    private void number(Object value, String suffix) {
        add(String.valueOf(value), EnumChatFormatting.GOLD);
        if (!suffix.isEmpty()) add(suffix, EnumChatFormatting.RED);
    }

    private void quoted(String text, EnumChatFormatting color) {
        String quoted = quote(text);
        String quote = quoted.substring(0, 1);
        add(quote, null).add(quoted.substring(1, quoted.length() - 1), color)
            .add(quote, null);
    }

    private void write(NBTBase value, int depth) {
        if (value instanceof NBTTagString string) {
            quoted(string.func_150285_a_(), EnumChatFormatting.GREEN);
        } else if (value instanceof NBTBase.NBTPrimitive number) {
            switch (value.getId()) {
                case 1 -> number(number.func_150290_f(), "b");
                case 2 -> number(number.func_150289_e(), "s");
                case 3 -> number(number.func_150287_d(), "");
                case 4 -> number(number.func_150291_c(), "L");
                case 5 -> number(number.func_150288_h(), "f");
                default -> number(number.func_150286_g(), "d");
            }
        } else if (value instanceof NBTTagByteArray array) {
            byte[] data = array.func_150292_c();
            array("B", data.length, i -> number(data[i], "b"));
        } else if (value instanceof NBTTagIntArray array) {
            int[] data = array.func_150302_c();
            array("I", data.length, i -> number(data[i], ""));
        } else if (value instanceof NBTTagList list) {
            List<NBTBase> elements = NbtTools.elements(list);
            add("[", null);
            if (depth >= MAX_DEPTH && !elements.isEmpty()) {
                add("<...>", EnumChatFormatting.GRAY);
            } else {
                int limit = this.pretty ? MAX_LENGTH : Integer.MAX_VALUE;
                for (int i = 0; i < elements.size() && i < limit; i++) {
                    if (i > 0) separator();
                    write(elements.get(i), depth + 1);
                }
                if (elements.size() > limit) add(", ", null).add("<...>", EnumChatFormatting.GRAY);
            }
            add("]", null);
        } else if (value instanceof NBTTagCompound compound) {
            add("{", null);
            if (depth >= MAX_DEPTH && !compound.hasNoTags()) {
                add("<...>", EnumChatFormatting.GRAY);
            } else {
                boolean first = true;
                for (String key : new TreeSet<>(NbtTools.keys(compound))) {
                    if (!first) separator();
                    first = false;
                    if (SIMPLE.matcher(key)
                        .matches()) add(key, EnumChatFormatting.AQUA);
                    else quoted(key, EnumChatFormatting.AQUA);
                    add(this.pretty ? ": " : ":", null);
                    write(compound.getTag(key), depth + 1);
                }
            }
            add("}", null);
        }
    }

    private void separator() {
        add(this.pretty ? ", " : ",", null);
    }

    private void array(String type, int length, IntConsumer element) {
        add("[", null).add(type, EnumChatFormatting.RED)
            .add(";", null);
        int limit = this.pretty ? MAX_LENGTH : Integer.MAX_VALUE;
        for (int i = 0; i < length && i < limit; i++) {
            if (i > 0) add(",", null);
            if (this.pretty) add(" ", null);
            element.accept(i);
        }
        if (length > limit) add("<...>", EnumChatFormatting.GRAY);
        add("]", null);
    }

    /** StringTag.quoteAndEscape: the quotation mark that needs less escaping. */
    public static String quote(String text) {
        int first = text.indexOf('"');
        int single = text.indexOf('\'');
        char quote = first >= 0 && (single < 0 || first < single) ? '\'' : '"';
        StringBuilder result = new StringBuilder().append(quote);
        for (char c : text.toCharArray()) {
            switch (c) {
                case '\\' -> result.append("\\\\");
                case '\n' -> result.append("\\n");
                case '\t' -> result.append("\\t");
                case '\r' -> result.append("\\r");
                case '\b' -> result.append("\\b");
                case '\f' -> result.append("\\f");
                default -> {
                    if (c == quote) result.append('\\');
                    if (c < ' ') result.append(String.format("\\x%02x", (int) c));
                    else result.append(c);
                }
            }
        }
        return result.append(quote)
            .toString();
    }
}
