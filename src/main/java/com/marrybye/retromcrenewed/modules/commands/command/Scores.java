package com.marrybye.retromcrenewed.modules.commands.command;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.event.HoverEvent;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.modules.commands.CommandSource;
import com.marrybye.retromcrenewed.modules.commands.Commands;
import com.marrybye.retromcrenewed.modules.commands.selector.EntitySelector;

/** Scores and teams as texts, and what the scoreboard of 1.7.10 cannot do by itself. */
final class Scores {

    private Scores() {}

    static Scoreboard board(CommandSource source) {
        return source.getWorld()
            .getScoreboard();
    }

    /** Null if there is none, without creating one. */
    static Score find(Scoreboard board, String holder, ScoreObjective objective) {
        Object score = ((Map<?, ?>) board.func_96510_d(holder)).get(objective);
        return (Score) score;
    }

    static void reset(Scoreboard board, String holder, ScoreObjective objective) {
        Map<?, ?> scores = board.func_96510_d(holder);
        if (scores.remove(objective) == null) return;
        if (scores.isEmpty()) {
            board.func_96515_c(holder);
            return;
        }
        // Clients only know how to forget all scores of a name, so they get the others again.
        board.func_96516_a(holder);
        for (Object score : scores.values()) board.func_96536_a((Score) score);
    }

    /** Entities have their unique id as name on the scoreboard. */
    static IChatComponent holder(String name) {
        if (name.length() == 36) try {
            Entity entity = EntitySelector.byUuid(UUID.fromString(name));
            if (entity != null) return Commands.name(entity);
        } catch (IllegalArgumentException e) {
            // Just a long name.
        }
        return new ChatComponentText(name);
    }

    private static IChatComponent inBrackets(String shown, String name) {
        IChatComponent text = new ChatComponentText("[" + shown + EnumChatFormatting.RESET + "]");
        text.getChatStyle()
            .setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(name)));
        return text;
    }

    static IChatComponent name(ScoreObjective objective) {
        return inBrackets(objective.getDisplayName(), objective.getName());
    }

    static IChatComponent name(ScorePlayerTeam team) {
        return inBrackets(team.func_96669_c(), team.getRegisteredName());
    }

    static IChatComponent join(List<IChatComponent> texts) {
        IChatComponent result = new ChatComponentText("");
        String separator = "";
        for (IChatComponent text : texts) {
            result.appendText(separator)
                .appendSibling(text);
            separator = ", ";
        }
        return result;
    }

    /** Messages of 1.7.10 have room for 32 letters of a name and 16 of a prefix. */
    static String cut(String text, int length) {
        return text.length() <= length ? text : text.substring(0, length);
    }
}
