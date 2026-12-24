package com.marrybye.retromcrenewed.modules.commands;

import com.marrybye.retromcrenewed.common.config.Option;
import com.marrybye.retromcrenewed.common.config.OptionFile;

public final class CommandsConfig {

    public static final OptionFile FILE = new OptionFile("commands", CommandsConfig.class);

    @Option(
        comment = "Commands of 26.4 on the server: /gamemode creative, /execute, /data, /locate and others. The old forms still work. Takes effect when the world is loaded again.")
    public static boolean modernCommands = true;

    @Option(comment = "Show suggestions, arguments and mistakes above the chat while a command is typed.")
    public static boolean commandSuggestions = true;

    @Option(comment = "F3 + F4 opens the menu of game modes, F3 + N switches to spectator mode and back.")
    public static boolean gameModeSwitcher = true;

    private CommandsConfig() {}
}
