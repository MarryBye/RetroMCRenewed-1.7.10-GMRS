package com.marrybye.retromcrenewed.modules.commands;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.modules.commands.arguments.ScoreHolderArgument;
import com.marrybye.retromcrenewed.modules.commands.item.ItemParser;
import com.marrybye.retromcrenewed.modules.commands.nbt.NbtTools;
import com.marrybye.retromcrenewed.modules.commands.selector.EntitySelectorParser;

/**
 * Makes texts of the text components of 26.4, such as {text:"Hi",color:"red",click_event:{action:"run_command",...}}.
 * The older spelling of the events (clickEvent with value) works as well.
 */
public final class TextParser {

    private static final int MAX_DEPTH = 100;

    private TextParser() {}

    /** The source replaces selectors and scores; without one they are left out. */
    public static IChatComponent parse(NBTBase data, CommandSource source) throws CommandSyntaxException {
        return parse(data, source, 0);
    }

    private static IChatComponent parse(NBTBase data, CommandSource source, int depth) throws CommandSyntaxException {
        if (depth > MAX_DEPTH) return new ChatComponentText("");
        if (data instanceof NBTTagString text) return new ChatComponentText(text.func_150285_a_());
        if (data instanceof NBTTagList list) {
            IChatComponent result = null;
            for (NBTBase element : NbtTools.elements(list)) {
                IChatComponent part = parse(element, source, depth + 1);
                if (result == null) result = part;
                else result.appendSibling(part);
            }
            return result == null ? new ChatComponentText("") : result;
        }
        if (!(data instanceof NBTTagCompound compound)) return new ChatComponentText(String.valueOf(data));
        if (compound.hasKey("")) return parse(compound.getTag(""), source, depth + 1);
        IChatComponent result = content(compound, source, depth);
        if (compound.getTag("extra") instanceof NBTTagList extra) {
            for (NBTBase element : NbtTools.elements(extra)) result.appendSibling(parse(element, source, depth + 1));
        }
        applyStyle(result.getChatStyle(), compound, source, depth);
        return result;
    }

    private static IChatComponent content(NBTTagCompound data, CommandSource source, int depth)
        throws CommandSyntaxException {
        if (data.hasKey("text")) return new ChatComponentText(string(data, "text"));
        if (data.hasKey("translate")) {
            List<Object> arguments = new ArrayList<>();
            if (data.getTag("with") instanceof NBTTagList with) {
                for (NBTBase element : NbtTools.elements(with)) arguments.add(parse(element, source, depth + 1));
            }
            return new ChatComponentTranslation(string(data, "translate"), arguments.toArray());
        }
        if (data.hasKey("selector") && source != null) {
            return joinNames(
                new EntitySelectorParser(new StringReader(string(data, "selector")), true).parse()
                    .findEntities(source));
        }
        if (data.hasKey("score") && source != null) {
            NBTTagCompound score = data.getCompoundTag("score");
            Scoreboard scoreboard = source.getWorld()
                .getScoreboard();
            Collection<String> names = new ScoreHolderArgument(false).parse(new StringReader(string(score, "name")))
                .find(source);
            ScoreObjective objective = scoreboard.getObjective(string(score, "objective"));
            if (names.isEmpty() || objective == null) return new ChatComponentText("");
            Score value = (Score) scoreboard.func_96510_d(
                names.iterator()
                    .next())
                .get(objective);
            return new ChatComponentText(value == null ? "" : String.valueOf(value.getScorePoints()));
        }
        return new ChatComponentText(string(data, "keybind"));
    }

    public static IChatComponent joinNames(Collection<? extends Entity> entities) {
        IChatComponent result = new ChatComponentText("");
        String separator = "";
        for (Entity entity : entities) {
            result.appendText(separator)
                .appendSibling(entity.func_145748_c_());
            separator = ", ";
        }
        return result;
    }

    private static String string(NBTTagCompound data, String key) {
        NBTBase value = data.getTag(key);
        if (value instanceof NBTTagString text) return text.func_150285_a_();
        if (value instanceof NBTBase.NBTPrimitive number && number.getId() < 5)
            return String.valueOf(number.func_150291_c());
        return value == null ? "" : value.toString();
    }

    private static Boolean flag(NBTTagCompound data, String key) {
        return data.hasKey(key) ? data.getBoolean(key) : null;
    }

    private static void applyStyle(ChatStyle style, NBTTagCompound data, CommandSource source, int depth)
        throws CommandSyntaxException {
        if (data.hasKey("color")) {
            EnumChatFormatting color = EnumChatFormatting.getValueByName(string(data, "color"));
            if (color != null && color.isColor()) style.setColor(color);
        }
        if (data.hasKey("bold")) style.setBold(flag(data, "bold"));
        if (data.hasKey("italic")) style.setItalic(flag(data, "italic"));
        if (data.hasKey("underlined")) style.setUnderlined(flag(data, "underlined"));
        if (data.hasKey("strikethrough")) style.setStrikethrough(flag(data, "strikethrough"));
        if (data.hasKey("obfuscated")) style.setObfuscated(flag(data, "obfuscated"));
        NBTTagCompound click = data.getCompoundTag(data.hasKey("click_event") ? "click_event" : "clickEvent");
        ClickEvent.Action action = ClickEvent.Action.getValueByCanonicalName(string(click, "action"));
        if (action != null && action.shouldAllowInChat()) {
            String key = click.hasKey("value") ? "value" : click.hasKey("url") ? "url" : "command";
            style.setChatClickEvent(new ClickEvent(action, string(click, key)));
        }
        NBTTagCompound hover = data.getCompoundTag(data.hasKey("hover_event") ? "hover_event" : "hoverEvent");
        String kind = string(hover, "action");
        NBTBase shown = hover.getTag(hover.hasKey("value") ? "value" : "contents");
        if (kind.equals("show_text") && shown != null) {
            style.setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, parse(shown, source, depth + 1)));
        } else if (kind.equals("show_item")) {
            ItemStack stack = stack(hover);
            if (stack != null) style.setChatHoverEvent(
                new HoverEvent(
                    HoverEvent.Action.SHOW_ITEM,
                    new ChatComponentText(
                        stack.writeToNBT(new NBTTagCompound())
                            .toString())));
        }
    }

    private static ItemStack stack(NBTTagCompound hover) {
        try {
            return ItemParser.parse(new StringReader(string(hover, "id")))
                .createStack(Math.max(1, hover.getInteger("count")));
        } catch (CommandSyntaxException e) {
            return null;
        }
    }

    /** For names of items, which are plain texts with formatting codes in 1.7.10. */
    public static String toFormattedText(NBTBase data) throws CommandSyntaxException {
        return toFormattedText(parse(data, null));
    }

    /** The method of the game for it is only there on the client. */
    public static String toFormattedText(IChatComponent text) {
        StringBuilder result = new StringBuilder();
        for (Object entry : text) {
            IChatComponent part = (IChatComponent) entry;
            ChatStyle style = part.getChatStyle();
            if (style.getColor() != null) result.append(style.getColor());
            if (style.getBold()) result.append(EnumChatFormatting.BOLD);
            if (style.getItalic()) result.append(EnumChatFormatting.ITALIC);
            if (style.getUnderlined()) result.append(EnumChatFormatting.UNDERLINE);
            if (style.getObfuscated()) result.append(EnumChatFormatting.OBFUSCATED);
            if (style.getStrikethrough()) result.append(EnumChatFormatting.STRIKETHROUGH);
            result.append(part.getUnformattedTextForChat())
                .append(EnumChatFormatting.RESET);
        }
        return result.toString()
            .replaceAll("(\u00a7r)+$", "");
    }
}
