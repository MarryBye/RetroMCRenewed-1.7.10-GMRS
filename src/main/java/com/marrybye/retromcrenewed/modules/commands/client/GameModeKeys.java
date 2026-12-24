package com.marrybye.retromcrenewed.modules.commands.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.WorldSettings.GameType;

import org.lwjgl.input.Keyboard;

import com.marrybye.retromcrenewed.common.brigadier.CommandDispatcher;
import com.marrybye.retromcrenewed.common.brigadier.tree.ArgumentCommandNode;
import com.marrybye.retromcrenewed.common.brigadier.tree.CommandNode;
import com.marrybye.retromcrenewed.common.chat.Texts;
import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.mixins.early.commands.client.PlayerControllerAccessor;
import com.marrybye.retromcrenewed.modules.commands.CommandsConfig;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.arguments.GameModeArgument;
import com.marrybye.retromcrenewed.modules.commands.spectator.Spectators;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;

/** F3 + F4 and F3 + N, and F3 itself, which since 1.9 works when it is released without another key. */
public final class GameModeKeys {

    /** Keys that do something together with F3 in 1.7.10. */
    private static final int[] DEBUG_KEYS = { Keyboard.KEY_S, Keyboard.KEY_T, Keyboard.KEY_F, Keyboard.KEY_A,
        Keyboard.KEY_H, Keyboard.KEY_B, Keyboard.KEY_P, Keyboard.KEY_C };

    private static boolean pressed;
    private static boolean usedAsModifier;
    private static boolean profiler;
    private static GameType previousMode;

    /** Whether F3 waits for its release. */
    public static boolean delaysOverlay() {
        return CommandsConfig.gameModeSwitcher;
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (!CommandsConfig.gameModeSwitcher) return;
        Minecraft minecraft = Minecraft.getMinecraft();
        int key = Keyboard.getEventKey();
        boolean down = Keyboard.getEventKeyState();
        if (key == Keyboard.KEY_F3) {
            if (down) {
                pressed = true;
                usedAsModifier = false;
                profiler = GuiScreen.isShiftKeyDown();
            } else if (pressed) {
                pressed = false;
                if (!usedAsModifier) toggleOverlay(minecraft.gameSettings);
            }
        } else if (down && pressed && minecraft.currentScreen == null) {
            if (key == Keyboard.KEY_F4) {
                usedAsModifier = true;
                if (canSwitch()) minecraft.displayGuiScreen(new GameModeSwitcherScreen());
                else error("debug.gamemodes.error");
            } else if (key == Keyboard.KEY_N) {
                usedAsModifier = true;
                if (!canSwitch()) error("debug.creative_spectator.error");
                else if (!GameModes.isSpectator(getMode())) switchTo(GameModes.getSpectator());
                else switchTo(previousMode == null ? GameType.CREATIVE : previousMode);
            } else {
                for (int debug : DEBUG_KEYS) if (key == debug) usedAsModifier = true;
            }
        }
    }

    private static void toggleOverlay(GameSettings settings) {
        settings.showDebugInfo = !settings.showDebugInfo;
        settings.showDebugProfilerChart = profiler;
    }

    /** The screen takes the keys while it is open. */
    static void released() {
        pressed = false;
    }

    private static void error(String key) {
        IChatComponent text = new ChatComponentText("");
        IChatComponent prefix = Texts.tr("debug.prefix");
        prefix.getChatStyle()
            .setColor(EnumChatFormatting.YELLOW)
            .setBold(true);
        text.appendSibling(prefix)
            .appendText(" ")
            .appendSibling(Texts.tr(key));
        Minecraft.getMinecraft().ingameGUI.getChatGUI()
            .printChatMessage(text);
    }

    /** The server sends only the commands that the player may use. */
    private static CommandNode<SuggestionContext> getCommand() {
        CommandDispatcher<SuggestionContext> dispatcher = ClientCommands.getDispatcher();
        return dispatcher == null ? null
            : dispatcher.getRoot()
                .getChild("gamemode");
    }

    private static boolean canSwitch() {
        return getCommand() != null;
    }

    static GameType getMode() {
        return ((PlayerControllerAccessor) Minecraft.getMinecraft().playerController).commands$getMode();
    }

    static GameType getPreviousMode() {
        return previousMode;
    }

    static void switchTo(GameType mode) {
        CommandNode<SuggestionContext> command = getCommand();
        if (command == null || mode == getMode()) return;
        boolean modern = command.getChildren()
            .stream()
            .anyMatch(
                child -> child instanceof ArgumentCommandNode<?, ?>argument
                    && argument.getType() instanceof GameModeArgument);
        // The command of 1.7.10 knows the spectator mode only by its number.
        Minecraft.getMinecraft().thePlayer
            .sendChatMessage("/gamemode " + (modern ? mode.getName() : String.valueOf(mode.getID())));
    }

    /** Called after the mode of the own player has changed. */
    public static void changed(GameType from, GameType to) {
        if (from == to) return;
        previousMode = from == GameType.NOT_SET ? null : from;
        boolean spectator = GameModes.isSpectator(to);
        if (spectator != GameModes.isSpectator(from)) Spectators.changed(Minecraft.getMinecraft().thePlayer, spectator);
    }
}
