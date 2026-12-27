package com.marrybye.retromcrenewed.bridges.mods.options;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.launchwrapper.IClassTransformer;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * BugTorch reads its config and chooses its mixins in one step, so there is no time to change the options. Instead its
 * config class only ever stores "false" in those that this mod does not need: trades with items that have metadata
 * belong to "village", trapdoors without a block beside them to "tweaks".
 */
public final class BugTorchOptions implements IClassTransformer {

    static final String CONFIG = "jss.bugtorch.config.BugTorchConfig";
    static final List<String> OPTIONS = Arrays.asList("fixVillagerTradeMetadataDetection", "enableFloatingTrapDoors");

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        return bytes == null || !name.equals(CONFIG) ? bytes : turnOff(bytes);
    }

    static byte[] turnOff(byte[] bytes) {
        ClassNode type = new ClassNode();
        new ClassReader(bytes).accept(type, 0);
        List<String> changed = new ArrayList<>();
        for (MethodNode method : type.methods) for (AbstractInsnNode code : method.instructions.toArray()) {
            if (code.getOpcode() != Opcodes.PUTSTATIC || !OPTIONS.contains(((FieldInsnNode) code).name)) continue;
            method.instructions.insertBefore(code, new InsnNode(Opcodes.POP));
            method.instructions.insertBefore(code, new InsnNode(Opcodes.ICONST_0));
            changed.add(((FieldInsnNode) code).name);
        }
        if (changed.isEmpty()) return bytes;
        ModOptions.report("BugTorch", changed);
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        type.accept(writer);
        return writer.toByteArray();
    }
}
