package com.marrybye.retromcrenewed.core;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.zip.ZipFile;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;

import com.google.common.eventbus.EventBus;

import cpw.mods.fml.common.DummyModContainer;
import cpw.mods.fml.common.LoadController;
import cpw.mods.fml.common.ModMetadata;

/**
 * Mods that were made for Baubles find its classes without it: ours have another package in the file, so that they are
 * never in the way of Baubles itself, and get the right one while they are loaded.
 */
public class BaublesFallback implements IClassTransformer {

    private static final String REAL = "baubles.";
    private static final String BRIDGE = "com.marrybye.retromcrenewed.modules.accessories.baubles.";
    private static final String OURS = BRIDGE + "original.";
    private static final String MAIN_CLASS = "baubles/common/Baubles.class";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        try {
            if (bytes == null && name.startsWith(REAL)) {
                if (Launch.classLoader.getResource(MAIN_CLASS) != null) return null;
                byte[] ours = Launch.classLoader.getClassBytes(OURS + name.substring(REAL.length()));
                return ours == null ? null : relocate(ours);
            }
            return bytes != null && name.startsWith(BRIDGE) ? relocate(bytes) : bytes;
        } catch (IOException e) {
            throw new IllegalStateException(name, e);
        }
    }

    /** Changes the package in all names and descriptors of the constant pool. */
    static byte[] relocate(byte[] bytes) throws IOException {
        String from = OURS.replace('.', '/');
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes));
        ByteArrayOutputStream result = new ByteArrayOutputStream(bytes.length);
        DataOutputStream out = new DataOutputStream(result);
        out.writeLong(in.readLong());
        int count = in.readUnsignedShort();
        out.writeShort(count);
        for (int i = 1; i < count; i++) {
            int tag = in.readUnsignedByte();
            out.writeByte(tag);
            if (tag == 1) {
                out.writeUTF(
                    in.readUTF()
                        .replace(from, "baubles/")
                        .replace(OURS, REAL));
                continue;
            }
            byte[] value = new byte[switch (tag) {
                case 5, 6 -> 8;
                case 7, 8, 16, 19, 20 -> 2;
                case 15 -> 3;
                default -> 4;
            }];
            in.readFully(value);
            out.write(value);
            // Long numbers take two places.
            if (tag == 5 || tag == 6) i++;
        }
        byte[] rest = new byte[in.available()];
        in.readFully(rest);
        out.write(rest);
        return result.toByteArray();
    }

    /** Whether Baubles is among the mods. Asked before they are on the class path. */
    static boolean isInstalled() {
        if (Launch.classLoader.getResource(MAIN_CLASS) != null) return true;
        File mods = new File(Launch.minecraftHome == null ? new File(".") : Launch.minecraftHome, "mods");
        return contains(mods) || contains(new File(mods, "1.7.10"));
    }

    private static boolean contains(File folder) {
        File[] files = folder.listFiles((parent, name) -> name.endsWith(".jar") || name.endsWith(".zip"));
        if (files == null) return false;
        for (File file : files) {
            try (ZipFile zip = new ZipFile(file)) {
                if (zip.getEntry(MAIN_CLASS) != null) return true;
            } catch (IOException e) {
                // FML complains about broken files itself.
            }
        }
        return false;
    }

    /** Mods can require Baubles or ask whether it is loaded. */
    public static class Container extends DummyModContainer {

        public Container() {
            super(new ModMetadata());
            ModMetadata data = getMetadata();
            data.modId = "Baubles";
            data.name = "Baubles API of RetroMC Renewed";
            data.version = "2.1.2";
            data.parent = "retromcrenewed";
        }

        @Override
        public boolean registerBus(EventBus bus, LoadController controller) {
            return true;
        }
    }
}
