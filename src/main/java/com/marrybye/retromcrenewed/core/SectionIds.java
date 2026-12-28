package com.marrybye.retromcrenewed.core;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.chunk.NibbleArray;

/** Block ids in the saved form of a part of a chunk, which has up to three arrays for them. */
final class SectionIds {

    private static final String HIGH = "Add";
    /** Of EndlessIDs, for ids above 4095. */
    private static final String HIGHER = "BlocksB2Hi";

    final byte[] low;
    private final NBTTagCompound section;
    private NibbleArray high;
    private NibbleArray higher;

    SectionIds(NBTTagCompound section) {
        this.section = section;
        this.low = section.getByteArray("Blocks");
        this.high = this.read(HIGH);
        this.higher = this.read(HIGHER);
    }

    private NibbleArray read(String name) {
        return this.section.hasKey(name) ? new NibbleArray(this.section.getByteArray(name), 4) : null;
    }

    private NibbleArray create(String name) {
        NibbleArray created = new NibbleArray(this.low.length, 4);
        this.section.setByteArray(name, created.data);
        return created;
    }

    int get(int index) {
        int x = index & 15;
        int y = index >> 8;
        int z = index >> 4 & 15;
        return this.low[index] & 255 | (this.high == null ? 0 : this.high.get(x, y, z) << 8)
            | (this.higher == null ? 0 : this.higher.get(x, y, z) << 12);
    }

    void set(int index, int id) {
        int x = index & 15;
        int y = index >> 8;
        int z = index >> 4 & 15;
        this.low[index] = (byte) id;
        if (this.high == null && id > 255) this.high = this.create(HIGH);
        if (this.high != null) this.high.set(x, y, z, id >> 8 & 15);
        if (this.higher == null && id > 4095) this.higher = this.create(HIGHER);
        if (this.higher != null) this.higher.set(x, y, z, id >> 12);
    }
}
