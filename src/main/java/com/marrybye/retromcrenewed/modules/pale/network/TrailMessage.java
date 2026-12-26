package com.marrybye.retromcrenewed.modules.pale.network;

import com.marrybye.retromcrenewed.modules.pale.PaleModule;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** TrailParticleOption of 26.4. */
public final class TrailMessage implements IMessage {

    private final double[] points;
    private int color;
    private int ticks;

    public TrailMessage() {
        this(new double[6], 0, 0);
    }

    TrailMessage(double[] points, int color, int ticks) {
        this.points = points;
        this.color = color;
        this.ticks = ticks;
    }

    @Override
    public void fromBytes(ByteBuf in) {
        for (int i = 0; i < this.points.length; i++) this.points[i] = in.readDouble();
        this.color = in.readInt();
        this.ticks = in.readShort();
    }

    @Override
    public void toBytes(ByteBuf out) {
        for (double point : this.points) out.writeDouble(point);
        out.writeInt(this.color);
        out.writeShort(this.ticks);
    }

    public static final class Handler implements IMessageHandler<TrailMessage, IMessage> {

        @Override
        public IMessage onMessage(TrailMessage message, MessageContext context) {
            double[] at = message.points;
            PaleModule.get()
                .showTrail(at[0], at[1], at[2], at[3], at[4], at[5], message.color, message.ticks);
            return null;
        }
    }
}
