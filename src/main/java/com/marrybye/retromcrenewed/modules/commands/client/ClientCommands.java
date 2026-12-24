package com.marrybye.retromcrenewed.modules.commands.client;

import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.command.ICommand;
import net.minecraftforge.client.ClientCommandHandler;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.builder.LiteralArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.builder.RequiredArgumentBuilder;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.modules.commands.CommandsConfig;
import com.marrybye.retromcrenewed.modules.commands.LegacyCommands;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.arguments.LegacyArgument;
import com.marrybye.retromcrenewed.modules.commands.network.CommandTree;
import com.marrybye.retromcrenewed.modules.commands.network.CommandsNetwork;
import com.marrybye.retromcrenewed.modules.commands.network.TreeRequest;

/** The commands that this client may use on the server where it is, and those of mods that run on the client. */
public final class ClientCommands {

    /** As in 26.4. Servers without this mod read 100 letters. */
    private static final int MAX_MESSAGE = 256;
    private static final int OLD_MAX_MESSAGE = 100;

    private static CommandDispatcher<SuggestionContext> dispatcher;
    private static ClientSuggestionContext source;
    private static CommandSuggestions open;

    private ClientCommands() {}

    static void receive(byte[] tree) {
        CommandDispatcher<SuggestionContext> received = new CommandDispatcher<>(CommandTree.read(tree));
        for (Object entry : ClientCommandHandler.instance.getCommands()
            .entrySet()) {
            String name = (String) ((Map.Entry<?, ?>) entry).getKey();
            if (received.getRoot()
                .getChild(name) != null) continue;
            ICommand command = (ICommand) ((Map.Entry<?, ?>) entry).getValue();
            received.register(
                LiteralArgumentBuilder.<SuggestionContext>literal(name)
                    .executes(context -> 0)
                    .then(
                        RequiredArgumentBuilder
                            .<SuggestionContext, String>argument("args", new LegacyArgument(usage(command)))
                            .suggests(
                                (context, builder) -> LegacyCommands
                                    .suggest(command, Minecraft.getMinecraft().thePlayer, builder))
                            .executes(context -> 0)));
        }
        dispatcher = received;
        if (source == null) source = new ClientSuggestionContext();
        if (open != null) open.commandsChanged();
    }

    private static String usage(ICommand command) {
        try {
            return String.valueOf(command.getCommandUsage(Minecraft.getMinecraft().thePlayer));
        } catch (RuntimeException e) {
            return "";
        }
    }

    static void receive(int id, Suggestions suggestions) {
        if (source != null) source.complete(id, suggestions);
    }

    static void forget() {
        dispatcher = null;
        source = null;
    }

    static CommandDispatcher<SuggestionContext> getDispatcher() {
        return dispatcher;
    }

    static ClientSuggestionContext getSource() {
        return source;
    }

    public static int getMaxMessage() {
        return dispatcher == null ? OLD_MAX_MESSAGE : MAX_MESSAGE;
    }

    /**
     * Called when a screen with commands opens. Returns null if the server does not have this mod; then the game
     * completes words as it always did.
     */
    public static CommandSuggestions open(GuiScreen screen, GuiTextField input, boolean chat) {
        open = null;
        if (dispatcher == null || !CommandsConfig.commandSuggestions) return null;
        CommandsNetwork.INSTANCE.sendToServer(new TreeRequest());
        return open = new CommandSuggestions(screen, input, chat);
    }

    public static void close() {
        open = null;
    }
}
