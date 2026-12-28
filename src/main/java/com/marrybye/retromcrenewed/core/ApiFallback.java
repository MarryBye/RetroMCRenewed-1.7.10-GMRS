package com.marrybye.retromcrenewed.core;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipFile;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.launchwrapper.LaunchClassLoader;

import org.apache.logging.log4j.LogManager;

/**
 * Mods that were made for another mod find its classes without it: ours have another package in the file, so that they
 * are never in the way of the other mod itself, and get the right one while they are loaded.
 */
public class ApiFallback implements IClassTransformer {

    /** Loaded before this class is asked for others, or it would be asked for this one while it is being loaded. */
    private static final Api[] APIS = Api.values();

    /** The API of one mod. */
    enum Api {

        BAUBLES("baubles.", "com.marrybye.retromcrenewed.modules.accessories.baubles.", "baubles/common/Baubles.class"),
        NEI("codechicken.", "com.marrybye.retromcrenewed.modules.neiplugins.client.", "codechicken/nei/api/API.class");

        private final String real;
        /** The package of our classes that use the API. They look for it where the other mod has it. */
        private final String bridge;
        private final String ours;
        final String mainClass;

        Api(String real, String bridge, String mainClass) {
            this.real = real;
            this.bridge = bridge;
            this.ours = bridge + "original.";
            this.mainClass = mainClass;
        }

        byte[] relocate(byte[] bytes) throws IOException {
            return ApiFallback.relocate(bytes, this.ours, this.real);
        }

        /** Whether the other mod is there. Asked before the mods are on the class path. */
        boolean isInstalled() {
            if (this.isPresent()) return true;
            File mods = new File(Launch.minecraftHome == null ? new File(".") : Launch.minecraftHome, "mods");
            return this.isIn(mods) || this.isIn(new File(mods, "1.7.10"));
        }

        private boolean isIn(File folder) {
            File[] files = folder.listFiles((parent, name) -> name.endsWith(".jar") || name.endsWith(".zip"));
            if (files == null) return false;
            for (File file : files) {
                try (ZipFile zip = new ZipFile(file)) {
                    if (zip.getEntry(this.mainClass) != null) return true;
                } catch (IOException e) {
                    // FML complains about broken files itself.
                }
            }
            return false;
        }

        /** Whether the other mod is on the class path. */
        boolean isPresent() {
            return Launch.classLoader.getResource(this.mainClass) != null;
        }
    }

    /** Names without a file and the files that were read, both of the class loader; null if it has none. */
    private static Field[] caches = findCaches();

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        try {
            for (Api api : APIS) {
                if (bytes == null && name.startsWith(api.real)) return api.isPresent() ? null : find(api, name);
                if (bytes != null && name.startsWith(api.bridge)) return api.relocate(bytes);
            }
            return bytes;
        } catch (IOException e) {
            throw new IllegalStateException(name, e);
        }
    }

    private static byte[] find(Api api, String name) throws IOException {
        byte[] ours = Launch.classLoader.getClassBytes(api.ours + name.substring(api.real.length()));
        if (ours == null) return null;
        ours = api.relocate(ours);
        publish(name, ours);
        return ours;
    }

    /**
     * CodeChickenCore and Not Enough Items read the file of a class while it is being loaded. If there is none they
     * load
     * the class instead, for the second time, and the game stops.
     */
    private static void publish(String name, byte[] bytes) {
        if (caches == null) return;
        try {
            ((Set<?>) caches[0].get(Launch.classLoader)).remove(name);
            @SuppressWarnings("unchecked")
            Map<String, byte[]> files = (Map<String, byte[]>) caches[1].get(Launch.classLoader);
            files.put(name, bytes);
        } catch (ReflectiveOperationException | RuntimeException e) {
            caches = null;
            warnAboutCaches(e);
        }
    }

    private static Field[] findCaches() {
        try {
            Field missing = LaunchClassLoader.class.getDeclaredField("negativeResourceCache");
            Field files = LaunchClassLoader.class.getDeclaredField("resourceCache");
            missing.setAccessible(true);
            files.setAccessible(true);
            return new Field[] { missing, files };
        } catch (ReflectiveOperationException | RuntimeException e) {
            warnAboutCaches(e);
            return null;
        }
    }

    private static void warnAboutCaches(Exception e) {
        LogManager.getLogger("RetroMC Renewed")
            .warn("Not Enough Items may need the mods installed whose API is only copied here", e);
    }

    /**
     * Changes the package in all names and descriptors of the constant pool.
     *
     * @param from package with a dot at its end, as the other one
     */
    static byte[] relocate(byte[] bytes, String from, String to) throws IOException {
        String fromPath = from.replace('.', '/');
        String toPath = to.replace('.', '/');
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
                        .replace(fromPath, toPath)
                        .replace(from, to));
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
}
