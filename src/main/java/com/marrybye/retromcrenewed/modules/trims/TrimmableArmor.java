package com.marrybye.retromcrenewed.modules.trims;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.launchwrapper.Launch;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * The tag trimmable_armor of 26.4, for the armour of all mods. The patterns fit the usual armour model, so armour with
 * a model of its own is left out. Forge has one method for such models, but only on the client. That is why this reads
 * the class files: a server finds the method there too, and both sides agree.
 */
final class TrimmableArmor {

    private static final String MODEL_METHOD = "getArmorModel";

    private static final Map<Class<?>, Boolean> OWN_MODELS = new HashMap<>();

    private TrimmableArmor() {}

    static boolean contains(Item item) {
        if (!(item instanceof ItemArmor)) return false;
        String name = Item.itemRegistry.getNameForObject(item);
        if (matches(TrimsConfig.untrimmable, name)) return false;
        return matches(TrimsConfig.trimmable, name) || !hasOwnModel(item.getClass());
    }

    private static boolean matches(String[] list, String name) {
        if (name == null) return false;
        for (String entry : list) {
            if (entry.equals(name) || entry.endsWith(":*") && name.startsWith(entry.substring(0, entry.length() - 1)))
                return true;
        }
        return false;
    }

    private static synchronized boolean hasOwnModel(Class<?> type) {
        if (type == ItemArmor.class) return false;
        Boolean known = OWN_MODELS.get(type);
        if (known == null) {
            known = declaresModel(type) || hasOwnModel(type.getSuperclass());
            OWN_MODELS.put(type, known);
        }
        return known;
    }

    private static boolean declaresModel(Class<?> type) {
        byte[] file;
        try {
            file = Launch.classLoader.getClassBytes(type.getName());
        } catch (IOException e) {
            return false;
        }
        // Classes that another mod makes while the game runs have no file.
        if (file == null) return false;
        boolean[] found = new boolean[1];
        new ClassReader(file).accept(new ClassVisitor(Opcodes.ASM5) {

            @Override
            public MethodVisitor visitMethod(int access, String name, String desc, String signature,
                String[] exceptions) {
                found[0] |= name.equals(MODEL_METHOD);
                return null;
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        return found[0];
    }
}
