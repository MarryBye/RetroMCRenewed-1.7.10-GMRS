package com.marrybye.retromcrenewed.modules.signs;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntitySign;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;
import com.marrybye.retromcrenewed.common.sign.SignData;
import com.marrybye.retromcrenewed.common.sign.SignKind;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public final class SignsNetwork {

    private static final ModuleChannel CHANNEL = ModuleChannel.create("signs");

    private SignsNetwork() {}

    static void init() {
        CHANNEL.toClient(OpenHandler.class, Open.class)
            .toServer(UpdateHandler.class, Update.class);
    }

    static void open(EntityPlayerMP player, TileEntitySign sign, int side) {
        Open message = new Open();
        message.at(sign, side);
        message.kind = SignKind.of(sign.getBlockType());
        sign.writeToNBT(message.tag = new NBTTagCompound());
        CHANNEL.sendTo(message, player);
    }

    /** The player is done with a sign. */
    public static void update(TileEntitySign sign, int side) {
        Update message = new Update();
        message.at(sign, side);
        message.lines = SignData.getLines(sign, side);
        message.glowing = SignData.of(sign)
            .isGlowing(side);
        CHANNEL.sendToServer(message);
    }

    abstract static class SignMessage implements IMessage {

        int x;
        int y;
        int z;
        int side;

        void at(TileEntitySign sign, int side) {
            this.x = sign.xCoord;
            this.y = sign.yCoord;
            this.z = sign.zCoord;
            this.side = side;
        }

        @Override
        public void fromBytes(ByteBuf buffer) {
            this.x = buffer.readInt();
            this.y = buffer.readInt();
            this.z = buffer.readInt();
            this.side = buffer.readByte() & 1;
        }

        @Override
        public void toBytes(ByteBuf buffer) {
            buffer.writeInt(this.x);
            buffer.writeInt(this.y);
            buffer.writeInt(this.z);
            buffer.writeByte(this.side);
        }
    }

    public static final class Open extends SignMessage {

        private SignKind kind;
        private NBTTagCompound tag;

        @Override
        public void fromBytes(ByteBuf buffer) {
            super.fromBytes(buffer);
            this.kind = SignKind.values()[buffer.readByte()];
            this.tag = ByteBufUtils.readTag(buffer);
        }

        @Override
        public void toBytes(ByteBuf buffer) {
            super.toBytes(buffer);
            buffer.writeByte(this.kind.ordinal());
            ByteBufUtils.writeTag(buffer, this.tag);
        }
    }

    public static final class OpenHandler implements IMessageHandler<Open, IMessage> {

        @Override
        public IMessage onMessage(Open message, MessageContext context) {
            SignsModule.get()
                .openScreen(message.x, message.y, message.z, message.kind, message.side, message.tag);
            return null;
        }
    }

    public static final class Update extends SignMessage {

        private String[] lines;
        private boolean glowing;

        @Override
        public void fromBytes(ByteBuf buffer) {
            super.fromBytes(buffer);
            this.glowing = buffer.readBoolean();
            this.lines = new String[SignData.LINES];
            for (int i = 0; i < this.lines.length; i++) this.lines[i] = ByteBufUtils.readUTF8String(buffer);
        }

        @Override
        public void toBytes(ByteBuf buffer) {
            super.toBytes(buffer);
            buffer.writeBoolean(this.glowing);
            for (String line : this.lines) ByteBufUtils.writeUTF8String(buffer, line);
        }
    }

    public static final class UpdateHandler implements IMessageHandler<Update, IMessage> {

        @Override
        public IMessage onMessage(Update message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (player.worldObj.blockExists(message.x, message.y, message.z)
                && player.worldObj.getTileEntity(message.x, message.y, message.z) instanceof TileEntitySign sign) {
                SignEditing.update(player, sign, message.side, message.lines, message.glowing);
            }
            return null;
        }
    }
}
