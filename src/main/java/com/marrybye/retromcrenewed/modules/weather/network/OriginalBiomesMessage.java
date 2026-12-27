package com.marrybye.retromcrenewed.modules.weather.network;

import java.util.Arrays;

import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

/** The biomes that a chunk was generated with, where it has others now. */
public class OriginalBiomesMessage implements IMessage {

    public static final int COLUMNS = 256;
    public static final short UNKNOWN = -1;

    private int chunkX;
    private int chunkZ;
    /** By z * 16 + x, like the biomes of a chunk. */
    private final short[] ids = new short[COLUMNS];

    public OriginalBiomesMessage() {
        Arrays.fill(this.ids, UNKNOWN);
    }

    public OriginalBiomesMessage(int chunkX, int chunkZ) {
        this();
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
    }

    public void add(int column, BiomeGenBase biome) {
        this.ids[column] = (short) biome.biomeID;
    }

    public boolean isEmpty() {
        for (short id : this.ids) if (id != UNKNOWN) return false;
        return true;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.chunkX = buf.readInt();
        this.chunkZ = buf.readInt();
        for (int count = buf.readShort(); count > 0; count--) {
            int column = buf.readUnsignedByte();
            this.ids[column] = buf.readShort();
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.chunkX);
        buf.writeInt(this.chunkZ);
        int count = 0;
        for (short id : this.ids) if (id != UNKNOWN) count++;
        buf.writeShort(count);
        for (int column = 0; column < COLUMNS; column++) {
            if (this.ids[column] == UNKNOWN) continue;
            buf.writeByte(column);
            buf.writeShort(this.ids[column]);
        }
    }

    public int getChunkX() {
        return this.chunkX;
    }

    public int getChunkZ() {
        return this.chunkZ;
    }

    public short[] getIds() {
        return this.ids;
    }
}
