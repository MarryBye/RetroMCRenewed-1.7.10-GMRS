package com.marrybye.retromcrenewed.modules.commands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;

import net.minecraft.command.CommandHandler;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.ParseResults;
import com.marrybye.retromcrenewed.common.brigadier.ResultConsumer;
import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.arguments.ArgumentType;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.RequiredArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.context.ContextChain;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.common.brigadier.tree.CommandNode;
import com.marrybye.retromcrenewed.common.brigadier.tree.RootCommandNode;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.common.text.FormatCodes;
import com.marrybye.retromcrenewed.mixins.early.commands.CommandHandlerAccessor;
import com.marrybye.retromcrenewed.modules.commands.command.AllCommands;
import com.marrybye.retromcrenewed.modules.commands.network.CommandTree;
import com.marrybye.retromcrenewed.modules.commands.network.CommandsNetwork;
import com.marrybye.retromcrenewed.modules.commands.network.TreeMessage;

/** The commands of the server, those of this mod and all others, and how they run: Commands in 26.4. */
public final class Commands {

    /** Values of the game rules max_command_forks and of the error for it. */
    private static final int MAX_FORKS = 65536;
    private static final DynamicCommandExceptionType ERROR_FORK_LIMIT = Errors.dynamic("command.forkLimit");
    private static final int CONTEXT_LENGTH = 10;

    private static CommandDispatcher<CommandSource> dispatcher = new CommandDispatcher<>();
    private static final Map<UUID, byte[]> SENT_TREES = new HashMap<>();

    private Commands() {}

    public static LiteralArgumentBuilder<CommandSource> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    /** The beginning of a command that needs a permission level. */
    public static LiteralArgumentBuilder<CommandSource> command(String name, int level) {
        return Commands.literal(name)
            .requires(source -> source.hasPermission(level, name));
    }

    public static <T> RequiredArgumentBuilder<CommandSource, T> argument(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    public static IChatComponent name(Entity entity) {
        return entity.func_145748_c_();
    }

    /** A list of names as 26.4 shows it: sorted and green. */
    public static IChatComponent list(Collection<String> names) {
        IChatComponent result = new ChatComponentText("");
        String separator = "";
        for (String name : new TreeSet<>(names)) {
            IChatComponent text = new ChatComponentText(name);
            text.getChatStyle()
                .setColor(EnumChatFormatting.GREEN);
            result.appendText(separator)
                .appendSibling(text);
            separator = ", ";
        }
        return result;
    }

    public static CommandDispatcher<CommandSource> getDispatcher() {
        return dispatcher;
    }

    /**
     * Replaces the commands of 1.7.10. If a mod has registered its own command with the same name, that one stays, as
     * it would without this mod.
     */
    static void start(MinecraftServer server) {
        dispatcher = new CommandDispatcher<>();
        SENT_TREES.clear();
        CommandDispatcher<CommandSource> modern = new CommandDispatcher<>();
        AllCommands.register(modern);
        if (!(server.getCommandManager() instanceof CommandHandler handler)) return;
        Map<String, ICommand> commands = commandMap(handler);
        RootCommandNode<CommandSource> root = dispatcher.getRoot();
        for (CommandNode<CommandSource> node : modern.getRoot()
            .getChildren()) {
            ICommand old = commands.get(node.getName());
            if (old != null && !old.getClass()
                .getName()
                .startsWith("net.minecraft.")) {
                CommandsModule.LOG.info("/{} stays the command of {}", node.getName(), old.getClass());
                continue;
            }
            root.addChild(node);
            ModernCommand command = new ModernCommand(node, old);
            commands.put(node.getName(), command);
            Set<ICommand> all = ((CommandHandlerAccessor) handler).commands$getCommands();
            if (old != null && !commands.containsValue(old)) all.remove(old);
            all.add(command);
        }
        addOthers(handler);
    }

    static void stop() {
        dispatcher = new CommandDispatcher<>();
        SENT_TREES.clear();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, ICommand> commandMap(CommandHandler handler) {
        return handler.getCommands();
    }

    /** Commands of mods, and those of 1.7.10 that 26.4 does not have or that are the same there. */
    private static void addOthers(CommandHandler handler) {
        for (Map.Entry<String, ICommand> entry : commandMap(handler).entrySet()) {
            String name = entry.getKey();
            ICommand command = entry.getValue();
            if (command instanceof ModernCommand || name.isEmpty()
                || dispatcher.getRoot()
                    .getChild(name) != null)
                continue;
            dispatcher.register(LegacyCommands.wrap(name, command));
        }
    }

    /** Sends the commands to a player if it does not have them yet. */
    public static void sendTree(EntityPlayerMP player) {
        if (player.mcServer.getCommandManager() instanceof CommandHandler handler) addOthers(handler);
        byte[] tree = CommandTree.write(dispatcher.getRoot(), new CommandSource(player));
        if (Arrays.equals(tree, SENT_TREES.put(player.getUniqueID(), tree))) return;
        CommandsNetwork.INSTANCE.sendTo(new TreeMessage(tree), player);
    }

    public static void forget(EntityPlayer player) {
        SENT_TREES.remove(player.getUniqueID());
    }

    public static CompletableFuture<Suggestions> suggest(CommandSource source, String command) {
        StringReader reader = new StringReader(command);
        if (reader.canRead() && reader.peek() == '/') reader.skip();
        return dispatcher.getCompletionSuggestions(dispatcher.parse(reader, source));
    }

    public static CommandSyntaxException getParseException(ParseResults<?> parse) {
        if (!parse.getReader()
            .canRead()) return null;
        if (parse.getExceptions()
            .size() == 1)
            return parse.getExceptions()
                .values()
                .iterator()
                .next();
        return (parse.getContext()
            .getRange()
            .isEmpty() ? CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand()
                : CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument())
                    .createWithContext(parse.getReader());
    }

    /**
     * Runs a command without a slash and returns how often it succeeded.
     *
     * @param fallback runs the command as 1.7.10 would if it is not valid here, and returns whether that worked
     */
    public static int run(CommandSource source, String command, BooleanSupplier fallback) {
        int[] successes = { 0 };
        CommandSource counting = source.withCallback(
            source.getCallback()
                .and((success, result) -> { if (success) successes[0]++; }));
        try {
            ParseResults<CommandSource> parse = dispatcher.parse(command, counting);
            CommandSyntaxException error = getParseException(parse);
            ContextChain<CommandSource> chain = error != null ? null
                : ContextChain.tryFlatten(
                    parse.getContext()
                        .build(command))
                    .orElse(null);
            if (chain == null) {
                if (fallback.getAsBoolean()) return 1;
                throw error != null ? error
                    : CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand()
                        .createWithContext(parse.getReader());
            }
            execute(chain, counting);
        } catch (CommandSyntaxException e) {
            sendError(source, command, e);
        } catch (RuntimeException e) {
            CommandsModule.LOG.error("Command exception: /{}", command, e);
            IChatComponent text = Texts.tr("command.failed");
            text.getChatStyle()
                .setChatHoverEvent(
                    new HoverEvent(
                        HoverEvent.Action.SHOW_TEXT,
                        new ChatComponentText(e.getMessage() == null ? e.toString() : e.getMessage())));
            source.sendFailure(text);
        }
        return successes[0];
    }

    /** BuildContexts and ExecuteCommand of 26.4: each part of an execute command multiplies the sources. */
    private static void execute(ContextChain<CommandSource> chain, CommandSource original)
        throws CommandSyntaxException {
        ResultConsumer<CommandSource> consumer = (context, success, result) -> context.getSource()
            .getCallback()
            .onResult(success, result);
        List<CommandSource> sources = Collections.singletonList(original);
        boolean forked = false;
        while (chain.getStage() == ContextChain.Stage.MODIFY) {
            CommandContext<CommandSource> modifier = chain.getTopContext();
            forked |= modifier.isForked();
            List<CommandSource> next = new ArrayList<>();
            for (CommandSource source : sources) {
                next.addAll(ContextChain.runModifier(modifier, source, (context, success, result) -> {}, forked));
                if (next.size() >= MAX_FORKS) {
                    if (forked) return;
                    throw ERROR_FORK_LIMIT.create(MAX_FORKS);
                }
            }
            sources = next;
            chain = chain.nextStage();
        }
        for (CommandSource source : sources)
            ContextChain.runExecutable(chain.getTopContext(), source, consumer, forked);
    }

    /** Tells about a command that does not exist, as run does for those that exist. */
    public static boolean explainUnknown(CommandHandler handler, ICommandSender sender, String text) {
        if (dispatcher.getRoot()
            .getChildren()
            .isEmpty()
            || handler != MinecraftServer.getServer()
                .getCommandManager())
            return false;
        String command = text.trim();
        if (command.startsWith("/")) command = command.substring(1);
        if (commandMap(handler).containsKey(command.split(" ", 2)[0])) return false;
        CommandSource source = new CommandSource(sender);
        CommandSyntaxException error = getParseException(dispatcher.parse(command, source));
        if (error == null) return false;
        sendError(source, command, error);
        return true;
    }

    private static void sendError(CommandSource source, String command, CommandSyntaxException error) {
        if (error.getType() == LegacyCommands.SILENT) return;
        source.sendFailure(Texts.fromMessage(error.getRawMessage()));
        if (error.getInput() == null || error.getCursor() < 0) return;
        int cursor = Math.min(
            error.getInput()
                .length(),
            error.getCursor());
        IChatComponent context = new ChatComponentText("");
        context.getChatStyle()
            .setColor(EnumChatFormatting.GRAY)
            .setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/" + command));
        if (cursor > CONTEXT_LENGTH) context.appendText("...");
        context.appendText(
            FormatCodes.protect(
                error.getInput()
                    .substring(Math.max(0, cursor - CONTEXT_LENGTH), cursor),
                "§7"));
        if (cursor < error.getInput()
            .length()) {
            IChatComponent rest = new ChatComponentText(
                FormatCodes.protect(
                    error.getInput()
                        .substring(cursor),
                    "§c§n"));
            rest.getChatStyle()
                .setColor(EnumChatFormatting.RED)
                .setUnderlined(true);
            context.appendSibling(rest);
        }
        IChatComponent here = Texts.tr("command.context.here");
        here.getChatStyle()
            .setColor(EnumChatFormatting.RED)
            .setItalic(true);
        source.sendFailure(context.appendSibling(here));
    }
}
