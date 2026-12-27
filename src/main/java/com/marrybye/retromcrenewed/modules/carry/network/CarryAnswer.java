package com.marrybye.retromcrenewed.modules.carry.network;

import com.marrybye.retromcrenewed.modules.carry.CarryModule;
import com.marrybye.retromcrenewed.modules.carry.Carrying;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** What became of a {@link CarryRequest}. */
public class CarryAnswer implements IMessage {

    private Carrying.Result result;

    public CarryAnswer() {}

    CarryAnswer(Carrying.Result result) {
        this.result = result;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        this.result = Carrying.Result.values()[buffer.readUnsignedByte()];
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(this.result.ordinal());
    }

    public static class Handler implements IMessageHandler<CarryAnswer, IMessage> {

        @Override
        public IMessage onMessage(CarryAnswer message, MessageContext context) {
            CarryModule.get()
                .showAnswer(message.result);
            return null;
        }
    }
}
