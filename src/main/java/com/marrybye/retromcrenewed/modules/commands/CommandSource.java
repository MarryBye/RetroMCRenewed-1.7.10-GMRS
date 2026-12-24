package com.marrybye.retromcrenewed.modules.commands;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.minecraft.command.ICommandSender;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.rcon.RConConsoleSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.marrybye.retromcrenewed.common.brigadier.context.CommandContext;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.suggestion.Suggestions;

/** Who runs a command, where and how: CommandSourceStack in 26.4. Every change makes a new source. */
public final class CommandSource implements SuggestionContext, Cloneable {

    public static final int ALL = 0;
    public static final int MODERATORS = 1;
    public static final int GAMEMASTERS = 2;
    public static final int ADMINS = 3;
    public static final int OWNERS = 4;

    private static final SimpleCommandExceptionType ERROR_NOT_PLAYER = Errors.simple("permissions.requires.player");
    private static final SimpleCommandExceptionType ERROR_NOT_ENTITY = Errors.simple("permissions.requires.entity");

    /** Gets the messages and has the permissions, also when the command runs as somebody else. */
    private final ICommandSender sender;
    private Entity entity;
    private WorldServer world;
    private Vec3 position;
    private Vec2 rotation;
    private EntityAnchor anchor = EntityAnchor.FEET;
    private boolean silent;
    private ResultCallback callback = ResultCallback.EMPTY;

    public CommandSource(ICommandSender sender) {
        this.sender = sender;
        this.entity = sender instanceof Entity e ? e : null;
        World senderWorld = sender.getEntityWorld();
        this.world = senderWorld instanceof WorldServer server ? server
            : MinecraftServer.getServer()
                .worldServerForDimension(0);
        if (this.entity != null) {
            this.position = feet(this.entity);
            this.rotation = new Vec2(this.entity.rotationPitch, this.entity.rotationYaw);
        } else {
            ChunkCoordinates at = sender.getPlayerCoordinates();
            // Command blocks run in the middle of their block, the console at the spawn point.
            this.position = sender instanceof MinecraftServer ? spawn(this.world)
                : Vec3.createVectorHelper(at.posX + 0.5D, at.posY, at.posZ + 0.5D);
            this.rotation = Vec2.ZERO;
        }
    }

    private static Vec3 spawn(World world) {
        ChunkCoordinates spawn = world.getSpawnPoint();
        return Vec3.createVectorHelper(spawn.posX, spawn.posY, spawn.posZ);
    }

    /** Boats, minecarts and others have their position above their feet. */
    public static Vec3 feet(Entity entity) {
        return Vec3.createVectorHelper(entity.posX, entity.posY - entity.yOffset, entity.posZ);
    }

    private CommandSource copy() {
        try {
            return (CommandSource) clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    public CommandSource withEntity(Entity value) {
        CommandSource copy = copy();
        copy.entity = value;
        return copy;
    }

    public CommandSource withPosition(Vec3 value) {
        CommandSource copy = copy();
        copy.position = value;
        return copy;
    }

    public CommandSource withRotation(Vec2 value) {
        CommandSource copy = copy();
        copy.rotation = value;
        return copy;
    }

    public CommandSource withAnchor(EntityAnchor value) {
        CommandSource copy = copy();
        copy.anchor = value;
        return copy;
    }

    public CommandSource withCallback(ResultCallback value) {
        CommandSource copy = copy();
        copy.callback = value;
        return copy;
    }

    public CommandSource withSuppressedOutput() {
        CommandSource copy = copy();
        copy.silent = true;
        return copy;
    }

    public CommandSource withWorld(WorldServer value) {
        if (value == this.world) return this;
        CommandSource copy = copy();
        double scale = this.world.provider.getMovementFactor() / value.provider.getMovementFactor();
        copy.position = Vec3
            .createVectorHelper(this.position.xCoord * scale, this.position.yCoord, this.position.zCoord * scale);
        copy.world = value;
        return copy;
    }

    public CommandSource facing(Vec3 target) {
        return withRotation(EntityAnchor.lookAt(this.anchor.apply(this), target));
    }

    public ICommandSender getSender() {
        return this.sender;
    }

    public Entity getEntity() {
        return this.entity;
    }

    public Entity getEntityOrThrow() throws CommandSyntaxException {
        if (this.entity == null) throw ERROR_NOT_ENTITY.create();
        return this.entity;
    }

    public EntityPlayerMP getPlayer() {
        return this.entity instanceof EntityPlayerMP player ? player : null;
    }

    public EntityPlayerMP getPlayerOrThrow() throws CommandSyntaxException {
        if (this.entity instanceof EntityPlayerMP player) return player;
        throw ERROR_NOT_PLAYER.create();
    }

    public WorldServer getWorld() {
        return this.world;
    }

    public Vec3 getPosition() {
        return this.position;
    }

    public Vec2 getRotation() {
        return this.rotation;
    }

    public EntityAnchor getAnchor() {
        return this.anchor;
    }

    public ResultCallback getCallback() {
        return this.callback;
    }

    public MinecraftServer getServer() {
        return MinecraftServer.getServer();
    }

    public IChatComponent getDisplayName() {
        return this.entity != null && this.entity != this.sender ? this.entity.func_145748_c_()
            : this.sender.func_145748_c_();
    }

    public String getTextName() {
        return this.entity != null ? this.entity.getCommandSenderName() : this.sender.getCommandSenderName();
    }

    public boolean hasPermission(int level, String command) {
        return level <= ALL || this.sender.canCommandSenderUseCommand(level, command);
    }

    public void sendMessage(IChatComponent message) {
        if (!this.silent) this.sender.addChatMessage(message);
    }

    public void sendFailure(IChatComponent message) {
        if (this.silent) return;
        IChatComponent red = new ChatComponentText("").appendSibling(message);
        red.getChatStyle()
            .setColor(EnumChatFormatting.RED);
        this.sender.addChatMessage(red);
    }

    /** With broadcast, operators read it as well. */
    public void sendSuccess(IChatComponent message, boolean broadcast) {
        if (this.silent) return;
        boolean informs = !(this.sender instanceof CommandBlockLogic) || getServer().worldServerForDimension(0)
            .getGameRules()
            .getGameRuleBooleanValue("commandBlockOutput");
        // A command block stores its message as its last output, which must not depend on the rule.
        this.sender.addChatMessage(message);
        if (broadcast && informs) informOperators(message);
    }

    private void informOperators(IChatComponent message) {
        MinecraftServer server = getServer();
        IChatComponent text = new ChatComponentTranslation(
            "chat.type.admin",
            getDisplayName().createCopy(),
            message.createCopy());
        text.getChatStyle()
            .setColor(EnumChatFormatting.GRAY)
            .setItalic(true);
        if (!(this.sender instanceof RConConsoleSource) || server.func_152363_m()) {
            for (EntityPlayerMP player : getPlayers()) {
                if (player != this.sender && server.getConfigurationManager()
                    .func_152596_g(player.getGameProfile())) player.addChatMessage(text);
            }
        }
        if (this.sender != server) server.addChatMessage(text);
    }

    @SuppressWarnings("unchecked")
    public static List<EntityPlayerMP> getPlayers() {
        return MinecraftServer.getServer()
            .getConfigurationManager().playerEntityList;
    }

    public static EntityPlayerMP getPlayer(String name) {
        return MinecraftServer.getServer()
            .getConfigurationManager()
            .func_152612_a(name);
    }

    @Override
    public Collection<String> onlinePlayerNames() {
        return Arrays.asList(getServer().getAllUsernames());
    }

    @Override
    public Collection<String> allTeams() {
        return getServer().worldServerForDimension(0)
            .getScoreboard()
            .getTeamNames();
    }

    @Override
    public Collection<String> availableSounds() {
        return Collections.emptyList();
    }

    @Override
    public boolean allowsSelectors() {
        return hasPermission(GAMEMASTERS, "@");
    }

    @Override
    public CompletableFuture<Suggestions> customSuggestion(CommandContext<?> context) {
        return Suggestions.empty();
    }
}
