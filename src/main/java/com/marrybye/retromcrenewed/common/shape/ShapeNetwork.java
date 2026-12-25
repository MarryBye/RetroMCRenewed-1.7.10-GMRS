package com.marrybye.retromcrenewed.common.shape;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import com.marrybye.retromcrenewed.common.network.ModuleChannel;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Tells clients which numbers the materials of other mods have on the server. */
public final class ShapeNetwork {

    private static final ModuleChannel CHANNEL = ModuleChannel.create("shapes");

    private ShapeNetwork() {}

    static void register() {
        CHANNEL.toClient(Handler.class, Numbers.class);
        FMLCommonHandler.instance()
            .bus()
            .register(new ShapeNetwork.Listener());
    }

    public static final class Listener {

        @SubscribeEvent
        public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            // Without a dedicated server both sides share the table.
            if (event.player instanceof EntityPlayerMP player && MinecraftServer.getServer()
                .isDedicatedServer()) {
                CHANNEL.sendTo(new Numbers(), player);
            }
        }
    }

    public static final class Numbers implements IMessage {

        private Map<String, Integer> numbers = ShapeMaterials.getForeignNumbers();

        @Override
        public void fromBytes(ByteBuf buffer) {
            this.numbers = new HashMap<>();
            for (int left = buffer.readShort(); left > 0; left--) {
                this.numbers.put(ByteBufUtils.readUTF8String(buffer), (int) buffer.readShort());
            }
        }

        @Override
        public void toBytes(ByteBuf buffer) {
            buffer.writeShort(this.numbers.size());
            this.numbers.forEach((name, number) -> {
                ByteBufUtils.writeUTF8String(buffer, name);
                buffer.writeShort(number);
            });
        }
    }

    public static final class Handler implements IMessageHandler<Numbers, IMessage> {

        @Override
        public IMessage onMessage(Numbers message, MessageContext context) {
            ShapeMaterials.setForeignNumbers(message.numbers);
            return null;
        }
    }
}
