package com.marrybye.retromcrenewed.modules.commands.command;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.modules.commands.CommandSource;

/** The commands of 26.4 that work in 1.7.10. */
public final class AllCommands {

    private AllCommands() {}

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        AttributeCommand.register(dispatcher);
        ChatCommands.register(dispatcher);
        ClearCommand.register(dispatcher);
        CloneCommand.register(dispatcher);
        DataCommands.register(dispatcher);
        DifficultyCommand.register(dispatcher);
        EffectCommand.register(dispatcher);
        EffectsCommands.register(dispatcher);
        EnchantCommand.register(dispatcher);
        EntityCommands.register(dispatcher);
        ExecuteCommand.register(dispatcher);
        ExperienceCommand.register(dispatcher);
        FillCommands.register(dispatcher);
        GameModeCommands.register(dispatcher);
        GiveCommand.register(dispatcher);
        InfoCommands.register(dispatcher);
        KillCommand.register(dispatcher);
        LocateCommand.register(dispatcher);
        RandomCommand.register(dispatcher);
        ScoreboardCommand.register(dispatcher);
        SpectateCommand.register(dispatcher);
        SpreadPlayersCommand.register(dispatcher);
        SummonCommand.register(dispatcher);
        TeamCommand.register(dispatcher);
        TeleportCommands.register(dispatcher);
        TimeCommand.register(dispatcher);
        WeatherCommand.register(dispatcher);
        WorldCommands.register(dispatcher);
    }
}
