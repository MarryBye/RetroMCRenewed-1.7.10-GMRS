package com.marrybye.retromcrenewed.core;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipFile;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.launchwrapper.LaunchClassLoader;

import org.apache.logging.log4j.LogManager;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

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

    /** The end of the name: every mod has its copy in another package. */
    private static final String CORE_MOD = ".DepLoader";
    private static final String DOWNLOADER = CORE_MOD + "$DepLoadInst";

    /** Names without a file and the files that were read, both of the class loader; null if it has none. */
    private static Field[] caches = findCaches();

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        try {
            if (bytes != null && name.endsWith(DOWNLOADER)) return redirectSearch(bytes);
            if (bytes == null && name.startsWith(REAL)) {
                if (Launch.classLoader.getResource(MAIN_CLASS) != null) return null;
                byte[] ours = Launch.classLoader.getClassBytes(OURS + name.substring(REAL.length()));
                if (ours == null) return null;
                ours = relocate(ours);
                publish(name, ours);
                return ours;
            }
            return bytes != null && name.startsWith(BRIDGE) ? relocate(bytes) : bytes;
        } catch (IOException e) {
            throw new IllegalStateException(name, e);
        }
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
            .warn("Not Enough Items may need Baubles installed", e);
    }

    /** Changes the package in all names and descriptors of the constant pool. */
    static byte[] relocate(byte[] bytes) throws IOException {
        return relocate(bytes, OURS, REAL);
    }

    /** @param from package with a dot at its end, as the other one */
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

    /**
     * Thaumcraft brings a downloader that looks for the file of Baubles before Forge knows any mod, and stops the game
     * because the address does not exist any more. Its search goes through {@link #getResource}.
     */
    static byte[] redirectSearch(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new ClassWriter(reader, 0);
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {

            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] thrown) {
                return new MethodVisitor(Opcodes.ASM5, super.visitMethod(access, name, desc, signature, thrown)) {

                    @Override
                    public void visitMethodInsn(int opcode, String owner, String name, String desc, boolean itf) {
                        if (opcode == Opcodes.INVOKEVIRTUAL && owner.equals("java/lang/Class")
                            && name.equals("getResource")) {
                            super.visitMethodInsn(
                                Opcodes.INVOKESTATIC,
                                BaublesFallback.class.getName()
                                    .replace('.', '/'),
                                name,
                                "(Ljava/lang/Class;Ljava/lang/String;)Ljava/net/URL;",
                                false);
                        } else super.visitMethodInsn(opcode, owner, name, desc, itf);
                    }
                };
            }
        }, 0);
        return writer.toByteArray();
    }

    /** FML keeps transformers away from core mods and everything whose name starts like theirs. */
    static void reachDownloaders() {
        try {
            Field exceptions = LaunchClassLoader.class.getDeclaredField("transformerExceptions");
            exceptions.setAccessible(true);
            ((Set<?>) exceptions.get(Launch.classLoader)).removeIf(
                name -> name.toString()
                    .endsWith(CORE_MOD));
        } catch (ReflectiveOperationException | RuntimeException e) {
            LogManager.getLogger("RetroMC Renewed")
                .warn("Mods that download Baubles themselves may need it installed", e);
        }
    }

    /** Called by the downloader. Our own classes count as Baubles unless the mod itself is there. */
    public static URL getResource(Class<?> type, String path) {
        URL found = type.getResource(path);
        if (found != null || !path.equals("/" + MAIN_CLASS) || isInstalled()) return found;
        return type.getResource(
            "/" + BaublesFallback.class.getName()
                .replace('.', '/') + ".class");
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
