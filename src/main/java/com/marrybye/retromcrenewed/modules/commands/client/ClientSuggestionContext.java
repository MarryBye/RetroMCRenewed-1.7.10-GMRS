package com.marrybye.retromcrenewed.modules.commands.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.GuiPlayerInfo;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;

import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;
import com.marrybye.retromcrenewed.mixins.early.commands.client.SoundHandlerAccessor;
import com.marrybye.retromcrenewed.modules.commands.SuggestionContext;
import com.marrybye.retromcrenewed.modules.commands.network.CommandsNetwork;
import com.marrybye.retromcrenewed.modules.commands.network.SuggestionRequest;

/** What the client knows for suggestions: ClientSuggestionContext in 26.4. */
final class ClientSuggestionContext implements SuggestionContext {

    private int pendingId = -1;
    private CompletableFuture<Suggestions> pending;

    @Override
    public Collection<String> onlinePlayerNames() {
        List<String> names = new ArrayList<>();
        for (Object info : Minecraft.getMinecraft().thePlayer.sendQueue.playerInfoList)
            names.add(EnumChatFormatting.getTextWithoutFormattingCodes(((GuiPlayerInfo) info).name));
        return names;
    }

    private static MovingObjectPosition target(MovingObjectPosition.MovingObjectType type) {
        MovingObjectPosition target = Minecraft.getMinecraft().objectMouseOver;
        return target != null && target.typeOfHit == type ? target : null;
    }

    @Override
    public Collection<String> selectedEntities() {
        MovingObjectPosition target = target(MovingObjectPosition.MovingObjectType.ENTITY);
        // Without a message about it, clients of 1.7.10 only know the ids of players.
        return target == null || !(target.entityHit instanceof EntityPlayer) ? Collections.emptyList()
            : Collections.singleton(
                target.entityHit.getUniqueID()
                    .toString());
    }

    @Override
    public Collection<String> allTeams() {
        List<String> names = new ArrayList<>();
        for (Object name : Minecraft.getMinecraft().theWorld.getScoreboard()
            .getTeamNames()) names.add((String) name);
        return names;
    }

    @Override
    public Collection<String> availableSounds() {
        SoundHandler handler = Minecraft.getMinecraft()
            .getSoundHandler();
        Set<String> names = new TreeSet<>();
        for (Object sound : ((SoundHandlerAccessor) handler).commands$getSounds()
            .getKeys()) names.add(sound.toString());
        return names;
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    @Override
    public Collection<TextCoordinates> relevantCoordinates() {
        MovingObjectPosition target = target(MovingObjectPosition.MovingObjectType.BLOCK);
        if (target == null) return SuggestionContext.super.relevantCoordinates();
        return Collections.singleton(
            new TextCoordinates(
                String.valueOf(target.blockX),
                String.valueOf(target.blockY),
                String.valueOf(target.blockZ)));
    }

    @Override
    public Collection<TextCoordinates> absoluteCoordinates() {
        MovingObjectPosition target = target(MovingObjectPosition.MovingObjectType.BLOCK);
        if (target == null) return SuggestionContext.super.absoluteCoordinates();
        return Collections.singleton(
            new TextCoordinates(
                format(target.hitVec.xCoord),
                format(target.hitVec.yCoord),
                format(target.hitVec.zCoord)));
    }

    /** The server decides about it when the command runs. */
    @Override
    public boolean allowsSelectors() {
        return true;
    }

    @Override
    public CompletableFuture<Suggestions> customSuggestion(CommandContext<?> context) {
        if (this.pending != null) this.pending.cancel(false);
        this.pending = new CompletableFuture<>();
        CommandsNetwork.INSTANCE.sendToServer(new SuggestionRequest(++this.pendingId, context.getInput()));
        return this.pending;
    }

    void complete(int id, Suggestions suggestions) {
        if (id != this.pendingId || this.pending == null) return;
        CompletableFuture<Suggestions> answered = this.pending;
        this.pending = null;
        answered.complete(suggestions);
    }
}
