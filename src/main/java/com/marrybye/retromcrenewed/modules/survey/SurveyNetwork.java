package com.marrybye.retromcrenewed.modules.survey;

import java.io.IOException;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTSizeTracker;
import net.minecraft.nbt.NBTTagCompound;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

final class SurveyNetwork {

    private static final ModuleChannel CHANNEL = ModuleChannel.create("survey");
    /** What the game can send in one piece. */
    private static final int MOST_BYTES = 1 << 20;

    private SurveyNetwork() {}

    static void init() {
        CHANNEL.toClient(Handler.class, Ores.class);
    }

    static void send(SurveyData data, EntityPlayerMP player) {
        CHANNEL.sendTo(new Ores(data), player);
    }

    static void sendToAll(SurveyData data) {
        CHANNEL.sendToAll(new Ores(data));
    }

    public static final class Ores implements IMessage {

        private byte[] bytes = new byte[0];

        public Ores() {}

        Ores(SurveyData data) {
            try {
                byte[] packed = CompressedStreamTools.compress(data.write(false));
                if (packed.length <= MOST_BYTES) this.bytes = packed;
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }

        @Override
        public void fromBytes(ByteBuf buffer) {
            this.bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(this.bytes);
        }

        @Override
        public void toBytes(ByteBuf buffer) {
            buffer.writeBytes(this.bytes);
        }
    }

    public static final class Handler implements IMessageHandler<Ores, IMessage> {

        @Override
        public IMessage onMessage(Ores message, MessageContext context) {
            if (message.bytes.length == 0) return null;
            try {
                NBTTagCompound tag = CompressedStreamTools.func_152457_a(message.bytes, new NBTSizeTracker(1 << 26));
                KnownOres.set(SurveyData.read(tag));
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
            return null;
        }
    }
}
