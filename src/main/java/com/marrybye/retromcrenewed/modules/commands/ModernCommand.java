package com.marrybye.retromcrenewed.modules.commands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerSelector;
import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestion;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.tree.CommandNode;

/**
 * A command of the dispatcher as 1.7.10 knows commands. So everything that works with commands there works with these
 * as well: command blocks, permissions and events of other mods, and buttons that still send /gamemode 1.
 */
public final class ModernCommand implements ICommand {

    /**
     * Commands of 1.7.10 that read their old form if the new one does not fit. Not here are those where a mistake would
     * do harm: /kill ignored what followed it.
     */
    private static final Set<String> OLD_FORMS = new HashSet<>(
        Arrays.asList(
            "difficulty",
            "give",
            "clear",
            "effect",
            "enchant",
            "xp",
            "time",
            "summon",
            "setblock",
            "playsound",
            "spreadplayers",
            "scoreboard",
            "tellraw"));

    private static int lastResult = -1;

    private final CommandNode<CommandSource> node;
    private final ICommand old;

    ModernCommand(CommandNode<CommandSource> node, ICommand old) {
        this.node = node;
        this.old = old != null && OLD_FORMS.contains(node.getName()) ? old : null;
    }

    /** How often the last command succeeded, instead of the number that 1.7.10 has counted. */
    public static int takeResult(int counted) {
        int result = lastResult < 0 ? counted : lastResult;
        lastResult = -1;
        return result;
    }

    @Override
    public String getCommandName() {
        return this.node.getName();
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        StringBuilder usage = new StringBuilder("/").append(getCommandName());
        for (String line : Commands.getDispatcher()
            .getSmartUsage(this.node, new CommandSource(sender))
            .values())
            return usage.append(' ')
                .append(line)
                .toString();
        return usage.toString();
    }

    @Override
    public List<String> getCommandAliases() {
        return Collections.emptyList();
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return this.node.canUse(new CommandSource(sender));
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        String command = args.length == 0 ? getCommandName() : getCommandName() + " " + String.join(" ", args);
        int result = Commands.run(new CommandSource(sender), command, () -> runOldForm(sender, args));
        lastResult = result;
    }

    private boolean runOldForm(ICommandSender sender, String[] args) {
        if (this.old == null || args.length == 0) return false;
        try {
            for (int i = 0; i < args.length; i++) {
                if (!this.old.isUsernameIndex(args, i) || !PlayerSelector.matchesMultiplePlayers(args[i])) continue;
                EntityPlayerMP[] players = PlayerSelector.matchPlayers(sender, args[i]);
                for (EntityPlayerMP player : players) {
                    String[] copy = args.clone();
                    copy[i] = player.getCommandSenderName();
                    this.old.processCommand(sender, copy);
                }
                return players.length > 0;
            }
            this.old.processCommand(sender, args);
            return true;
        } catch (CommandException e) {
            return false;
        }
    }

    /** For consoles and clients that ask in the way of 1.7.10: the whole last word each time. */
    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        String command = getCommandName() + " " + String.join(" ", args);
        int word = command.lastIndexOf(' ') + 1;
        List<String> result = new ArrayList<>();
        Suggestions suggestions = Commands.suggest(new CommandSource(sender), command)
            .getNow(null);
        if (suggestions == null) return result;
        for (Suggestion suggestion : suggestions.getList()) {
            int start = suggestion.getRange()
                .getStart();
            if (start >= word) result.add(command.substring(word, start) + suggestion.getText());
        }
        return result;
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return false;
    }

    @Override
    public int compareTo(Object other) {
        return getCommandName().compareTo(((ICommand) other).getCommandName());
    }
}
