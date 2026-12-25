package com.marrybye.retromcrenewed.migrator;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reads and writes the tags of Minecraft without the game. Numbers, strings and arrays are the Java types of the same
 * name.
 */
final class Nbt {

    private static final int DEEPEST = 512;

    /** A compound that keeps the order of its tags. */
    static final class Compound extends LinkedHashMap<String, Object> {

        private static final long serialVersionUID = 1L;

        Compound getCompound(String name) {
            Object tag = this.get(name);
            return tag instanceof Compound ? (Compound) tag : new Compound();
        }

        /** An empty one if there is none, which is not part of the compound. */
        List getList(String name) {
            Object tag = this.get(name);
            return tag instanceof List ? (List) tag : new List(10);
        }

        int getInt(String name) {
            Object tag = this.get(name);
            return tag instanceof Number ? ((Number) tag).intValue() : 0;
        }

        byte[] getBytes(String name) {
            Object tag = this.get(name);
            return tag instanceof byte[] ? (byte[]) tag : null;
        }
    }

    static final class List extends ArrayList<Object> {

        private static final long serialVersionUID = 1L;

        private int type;

        List(int type) {
            this.type = type;
        }

        void append(Object tag) {
            if (this.isEmpty()) this.type = typeOf(tag);
            this.add(tag);
        }
    }

    private Nbt() {}

    static Compound read(DataInput in) throws IOException {
        if (in.readByte() != 10) throw new IOException("No compound");
        in.readUTF();
        return (Compound) read(in, 10, 0);
    }

    private static Object read(DataInput in, int type, int depth) throws IOException {
        if (depth > DEEPEST) throw new IOException("Tags are nested too deeply");
        switch (type) {
            case 1:
                return in.readByte();
            case 2:
                return in.readShort();
            case 3:
                return in.readInt();
            case 4:
                return in.readLong();
            case 5:
                return in.readFloat();
            case 6:
                return in.readDouble();
            case 7:
                byte[] bytes = new byte[in.readInt()];
                in.readFully(bytes);
                return bytes;
            case 8:
                return in.readUTF();
            case 9:
                int inside = in.readByte();
                int size = in.readInt();
                List list = new List(inside);
                for (int i = 0; i < size; i++) list.add(read(in, inside, depth + 1));
                return list;
            case 10:
                Compound compound = new Compound();
                for (int next = in.readByte(); next != 0; next = in.readByte()) {
                    String name = in.readUTF();
                    compound.put(name, read(in, next, depth + 1));
                }
                return compound;
            case 11:
                int[] ints = new int[in.readInt()];
                for (int i = 0; i < ints.length; i++) ints[i] = in.readInt();
                return ints;
            default:
                throw new IOException("Unknown tag " + type);
        }
    }

    static void write(DataOutput out, Compound compound) throws IOException {
        out.writeByte(10);
        out.writeUTF("");
        writeTag(out, compound);
    }

    private static void writeTag(DataOutput out, Object tag) throws IOException {
        switch (typeOf(tag)) {
            case 1:
                out.writeByte((Byte) tag);
                break;
            case 2:
                out.writeShort((Short) tag);
                break;
            case 3:
                out.writeInt((Integer) tag);
                break;
            case 4:
                out.writeLong((Long) tag);
                break;
            case 5:
                out.writeFloat((Float) tag);
                break;
            case 6:
                out.writeDouble((Double) tag);
                break;
            case 7:
                out.writeInt(((byte[]) tag).length);
                out.write((byte[]) tag);
                break;
            case 8:
                out.writeUTF((String) tag);
                break;
            case 9:
                List list = (List) tag;
                out.writeByte(list.type);
                out.writeInt(list.size());
                for (Object element : list) writeTag(out, element);
                break;
            case 10:
                for (Map.Entry<String, Object> entry : ((Compound) tag).entrySet()) {
                    out.writeByte(typeOf(entry.getValue()));
                    out.writeUTF(entry.getKey());
                    writeTag(out, entry.getValue());
                }
                out.writeByte(0);
                break;
            default:
                out.writeInt(((int[]) tag).length);
                for (int value : (int[]) tag) out.writeInt(value);
        }
    }

    private static int typeOf(Object tag) {
        if (tag instanceof Byte) return 1;
        if (tag instanceof Short) return 2;
        if (tag instanceof Integer) return 3;
        if (tag instanceof Long) return 4;
        if (tag instanceof Float) return 5;
        if (tag instanceof Double) return 6;
        if (tag instanceof byte[]) return 7;
        if (tag instanceof String) return 8;
        if (tag instanceof List) return 9;
        if (tag instanceof Compound) return 10;
        if (tag instanceof int[]) return 11;
        throw new IllegalArgumentException("No tag: " + tag);
    }
}
