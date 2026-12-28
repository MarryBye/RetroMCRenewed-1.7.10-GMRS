package com.marrybye.retromcrenewed.core;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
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

/** What mods need besides the classes of Baubles, which {@link ApiFallback} gives them, if Baubles is not installed. */
public class BaublesFallback implements IClassTransformer {

    private static final String MAIN_CLASS = ApiFallback.Api.BAUBLES.mainClass;

    /** The end of the name: every mod has its copy in another package. */
    private static final String CORE_MOD = ".DepLoader";
    private static final String DOWNLOADER = CORE_MOD + "$DepLoadInst";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        return bytes != null && name.endsWith(DOWNLOADER) ? redirectSearch(bytes) : bytes;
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
