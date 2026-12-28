package com.marrybye.retromcrenewed.core;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * A dedicated server lacks everything of the game that is marked with {@code @SideOnly(Side.CLIENT)}, also single
 * methods of common classes. The compiler and the game with its own server do not notice when common code calls them.
 */
public class ServerSideTest {

    private static final Path CLASSES = Paths.get("build/classes/java/main");
    private static final String SIDE_ONLY = "Lcpw/mods/fml/relauncher/SideOnly;";
    private static final String OURS = "com/marrybye/retromcrenewed/";

    /** Only the client calls them, on whatever class they are. */
    private static final List<String> FOR_THE_CLIENT = Arrays.asList("onDataPacket", "readSpawnData", "getTint");
    /** They ask for the side before. */
    private static final List<String> CAREFUL = Arrays.asList(
        "MixinTileEntity.tweaks$chestData",
        "SwingThroughGrassHelper.getViewerEyePosition",
        "EntityEvoker.onUpdate",
        "SnowSupport.columnSnowState",
        "SnowSupport.isSnowyBiome");

    private final Map<String, ClassNode> classes = new HashMap<>();

    @Test
    public void commonCodeCallsNothingOfTheClient() throws IOException {
        TreeSet<String> mistakes = new TreeSet<>();
        for (Path file : files()) {
            String path = CLASSES.relativize(file)
                .toString()
                .replace('\\', '/');
            if (path.contains("/client/") || path.contains("/Client")
                || path.contains("common/ui/")
                || path.contains("/api/emi/")) continue;
            ClassNode owner = read(Files.readAllBytes(file));
            if (isClientOnly(owner.visibleAnnotations)) continue;
            for (MethodNode method : owner.methods) {
                String name = owner.name.substring(owner.name.lastIndexOf('/') + 1) + "." + method.name;
                if (isClientOnly(method.visibleAnnotations) || FOR_THE_CLIENT.contains(method.name)
                    || CAREFUL.contains(name)
                    || isMissing(owner.superName, method.name, method.desc)) continue;
                for (AbstractInsnNode insn : method.instructions.toArray()) {
                    String used = null;
                    if (insn instanceof MethodInsnNode call && isMissing(call.owner, call.name, call.desc)) {
                        used = call.owner + "." + call.name;
                    } else if (insn instanceof FieldInsnNode field && isMissing(field.owner, field.name, field.desc)) {
                        used = field.owner + "." + field.name;
                    }
                    if (used != null) mistakes.add(owner.name + "." + method.name + " uses " + used);
                }
            }
        }
        assertEquals(Collections.emptySet(), mistakes);
    }

    private static List<Path> files() throws IOException {
        try (Stream<Path> files = Files.walk(CLASSES)) {
            return files.filter(
                path -> path.toString()
                    .endsWith(".class"))
                .collect(Collectors.toList());
        }
    }

    /** Whether the declaration that is found first, from the class upwards, is only there on the client. */
    private boolean isMissing(String owner, String name, String desc) throws IOException {
        // Not marked itself, but it calls Block.getItem.
        if (name.equals("getPickBlock") && owner.startsWith("net/minecraft/")) return true;
        for (String type = owner; isOfTheGame(type);) {
            ClassNode node = load(type);
            if (node == null) return false;
            if (isClientOnly(node.visibleAnnotations)) return true;
            for (MethodNode method : node.methods) {
                if (method.name.equals(name) && method.desc.equals(desc)) {
                    // What of ours overrides something of the client is only for it as well.
                    return isClientOnly(method.visibleAnnotations)
                        || node.name.startsWith(OURS) && !name.startsWith("<") && isMissing(node.superName, name, desc);
                }
            }
            for (FieldNode field : node.fields) {
                if (field.name.equals(name) && field.desc.equals(desc)) return isClientOnly(field.visibleAnnotations);
            }
            type = node.superName;
        }
        return false;
    }

    private static boolean isOfTheGame(String type) {
        return type != null
            && (type.startsWith("net/minecraft") || type.startsWith("cpw/mods/fml/") || type.startsWith(OURS));
    }

    private static boolean isClientOnly(List<AnnotationNode> annotations) {
        if (annotations == null) return false;
        for (AnnotationNode annotation : annotations) {
            if (annotation.desc.equals(SIDE_ONLY)) return ((String[]) annotation.values.get(1))[1].equals("CLIENT");
        }
        return false;
    }

    private ClassNode load(String type) throws IOException {
        if (this.classes.containsKey(type)) return this.classes.get(type);
        ClassNode node = null;
        try (InputStream in = getClass().getResourceAsStream("/" + type + ".class")) {
            if (in != null) {
                node = new ClassNode();
                new ClassReader(in).accept(node, ClassReader.SKIP_DEBUG);
            }
        }
        this.classes.put(type, node);
        return node;
    }

    private static ClassNode read(byte[] bytes) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, ClassReader.SKIP_DEBUG);
        return node;
    }
}
