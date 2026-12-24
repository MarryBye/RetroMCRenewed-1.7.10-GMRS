package com.marrybye.retromcrenewed.modules.commands;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.brigadier.LiteralMessage;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.SuggestionsBuilder;
import com.marrybye.retromcrenewed.modules.commands.arguments.LegacyArgument;

/** Commands that are written for 1.7.10. They appear in the dispatcher as a name with free text behind it. */
public final class LegacyCommands {

    /** Someone else at another place, for commands of mods behind /execute. */
    private static final class SourceSender implements ICommandSender {

        private final CommandSource source;

        SourceSender(CommandSource source) {
            this.source = source;
        }

        @Override
        public String getCommandSenderName() {
            return this.source.getTextName();
        }

        @Override
        public IChatComponent func_145748_c_() {
            return this.source.getDisplayName();
        }

        @Override
        public void addChatMessage(IChatComponent message) {
            this.source.sendMessage(message);
        }

        @Override
        public boolean canCommandSenderUseCommand(int level, String command) {
            return this.source.hasPermission(level, command);
        }

        @Override
        public ChunkCoordinates getPlayerCoordinates() {
            Vec3 position = this.source.getPosition();
            return new ChunkCoordinates(
                MathHelper.floor_double(position.xCoord),
                MathHelper.floor_double(position.yCoord),
                MathHelper.floor_double(position.zCoord));
        }

        @Override
        public World getEntityWorld() {
            return this.source.getWorld();
        }
    }

    /** The command has already told why it failed. */
    static final SimpleCommandExceptionType SILENT = new SimpleCommandExceptionType(new LiteralMessage(""));

    private LegacyCommands() {}

    static LiteralArgumentBuilder<CommandSource> wrap(String name, ICommand command) {
        return Commands.literal(name)
            .requires(source -> canUse(command, source.getSender()))
            .executes(context -> run(context.getSource(), command, name))
            .then(
                Commands.argument("args", new LegacyArgument(usage(command)))
                    .suggests((context, builder) -> suggest(command, context.getSource(), builder))
                    .executes(
                        context -> run(
                            context.getSource(),
                            command,
                            name + " " + context.getArgument("args", String.class))));
    }

    private static boolean canUse(ICommand command, ICommandSender sender) {
        try {
            return command.canCommandSenderUseCommand(sender);
        } catch (RuntimeException e) {
            // Some commands of mods only know players.
            return false;
        }
    }

    private static String usage(ICommand command) {
        try {
            String usage = command.getCommandUsage(MinecraftServer.getServer());
            return usage == null ? "" : usage;
        } catch (RuntimeException e) {
            return "";
        }
    }

    private static ICommandSender sender(CommandSource source, ICommand command) {
        ICommandSender sender = source.getSender();
        if (sender == source.getEntity() || source.getEntity() == null) return sender;
        return source.getPlayer() != null && canUse(command, source.getPlayer()) ? source.getPlayer()
            : new SourceSender(source);
    }

    private static int run(CommandSource source, ICommand command, String text) throws CommandSyntaxException {
        int result = source.getServer()
            .getCommandManager()
            .executeCommand(sender(source, command), text);
        if (result == 0) throw SILENT.create();
        return result;
    }

    private static CompletableFuture<Suggestions> suggest(ICommand command, CommandSource source,
        SuggestionsBuilder builder) {
        return suggest(command, source.getSender(), builder);
    }

    /** These suggestions always replace the last word. */
    public static CompletableFuture<Suggestions> suggest(ICommand command, ICommandSender sender,
        SuggestionsBuilder builder) {
        String typed = builder.getRemaining();
        SuggestionsBuilder word = builder.createOffset(builder.getStart() + typed.lastIndexOf(' ') + 1);
        try {
            List<?> options = command.addTabCompletionOptions(sender, typed.split(" ", -1));
            if (options != null) for (Object option : options) word.suggest(String.valueOf(option));
        } catch (RuntimeException e) {
            CommandsModule.LOG.debug("No suggestions from /{}", command.getCommandName(), e);
        }
        return word.buildFuture();
    }
}
