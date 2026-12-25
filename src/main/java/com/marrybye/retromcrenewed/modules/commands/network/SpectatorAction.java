package com.marrybye.retromcrenewed.modules.commands.network;

import net.minecraft.entity.player.EntityPlayerMP;

import com.marrybye.retromcrenewed.modules.commands.spectator.SpectatorActions;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** What a spectator wants to do: ServerboundSpectatorActionPacket and ServerboundTeleportToEntityPacket of 26.4. */
public final class SpectatorAction implements IMessage {

    public enum Type {
        /** Look through the eyes of the entity. */
        WATCH,
        STOP,
        /** To the player with the name. */
        TELEPORT,
        OPEN_BLOCK,
        OPEN_ENTITY
    }

    public Type type;
    /** The entity or the position of the block. */
    public int[] target = new int[0];
    public String name = "";

    public SpectatorAction() {}

    public SpectatorAction(Type type, int... target) {
        this.type = type;
        this.target = target;
    }

    public static SpectatorAction teleport(String player) {
        SpectatorAction action = new SpectatorAction(Type.TELEPORT);
        action.name = player;
        return action;
    }

    @Override
    public void fromBytes(ByteBuf in) {
        this.type = Type.values()[in.readUnsignedByte() % Type.values().length];
        int size = switch (this.type) {
            case WATCH, OPEN_ENTITY -> 1;
            case OPEN_BLOCK -> 3;
            default -> 0;
        };
        this.target = new int[size];
        for (int i = 0; i < size; i++) this.target[i] = in.readInt();
        if (this.type == Type.TELEPORT) this.name = ByteBufUtils.readUTF8String(in);
    }

    @Override
    public void toBytes(ByteBuf out) {
        out.writeByte(this.type.ordinal());
        for (int part : this.target) out.writeInt(part);
        if (this.type == Type.TELEPORT) ByteBufUtils.writeUTF8String(out, this.name);
    }

    public static final class Handler implements IMessageHandler<SpectatorAction, IMessage> {

        @Override
        public IMessage onMessage(SpectatorAction message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            CommandsNetwork.runOnServer(() -> SpectatorActions.handle(player, message));
            return null;
        }
    }
}
