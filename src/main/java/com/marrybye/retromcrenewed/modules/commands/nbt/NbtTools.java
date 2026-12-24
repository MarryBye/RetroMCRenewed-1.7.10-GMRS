package com.marrybye.retromcrenewed.modules.commands.nbt;

import java.util.List;
import java.util.Set;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;

import com.marrybye.retromcrenewed.mixins.early.commands.NbtListAccessor;

/** NBT operations of 26.4 that 1.7.10 lacks. */
public final class NbtTools {

    private static final String[] TYPE_NAMES = { "end", "byte", "short", "int", "long", "float", "double", "byte[]",
        "string", "list", "compound", "int[]" };

    private NbtTools() {}

    /**
     * Lists of 1.7.10 hold one type. Numbers of several types become the largest one. In other
     * mixtures, the elements that do not fit to the first one are left out.
     */
    public static NBTTagList listOf(List<NBTBase> values) {
        int numberType = 0;
        for (NBTBase value : values) {
            if (!(value instanceof NBTBase.NBTPrimitive)) {
                numberType = 0;
                break;
            }
            numberType = Math.max(numberType, value.getId());
        }
        NBTTagList list = new NBTTagList();
        for (NBTBase value : values) list.appendTag(numberType == 0 ? value : convert(value, numberType));
        return list;
    }

    private static NBTBase convert(NBTBase value, int type) {
        if (value.getId() == type) return value;
        NBTBase.NBTPrimitive number = (NBTBase.NBTPrimitive) value;
        return switch (type) {
            case 2 -> new NBTTagShort(number.func_150289_e());
            case 3 -> new NBTTagInt(number.func_150287_d());
            case 4 -> new NBTTagLong(number.func_150291_c());
            case 5 -> new NBTTagFloat(number.func_150288_h());
            default -> new NBTTagDouble(number.func_150286_g());
        };
    }

    /** Adds an element unless the list has elements of another type. */
    public static boolean insert(NBTTagList list, int index, NBTBase value) {
        List<NBTBase> elements = elements(list);
        if (!elements.isEmpty() && elements.get(0)
            .getId() != value.getId()) return false;
        ((NbtListAccessor) list).commands$setType(value.getId());
        elements.add(index, value);
        return true;
    }

    public static void clear(NBTTagList list) {
        elements(list).clear();
        ((NbtListAccessor) list).commands$setType((byte) 0);
    }

    /** Names of the types, by their numbers. */
    public static String typeName(NBTBase value) {
        return TYPE_NAMES[value.getId()];
    }

    /** The elements themselves, not copies. */
    public static List<NBTBase> elements(NBTTagList list) {
        return ((NbtListAccessor) list).commands$getTags();
    }

    public static Set<String> keys(NBTTagCompound compound) {
        return compound.func_150296_c();
    }

    /** Whether everything in the pattern is in the value. Lists match if each element of the pattern is found. */
    public static boolean matches(NBTBase pattern, NBTBase value) {
        if (pattern == value || pattern == null) return true;
        if (value == null) return false;
        if (pattern instanceof NBTBase.NBTPrimitive a && value instanceof NBTBase.NBTPrimitive b) {
            // Many values have other number types than in 26.4, so the type is not compared.
            return a.func_150286_g() == b.func_150286_g();
        }
        if (pattern.getId() != value.getId()) return false;
        if (pattern instanceof NBTTagCompound a) {
            for (String key : keys(a)) if (!matches(a.getTag(key), ((NBTTagCompound) value).getTag(key))) return false;
            return true;
        }
        if (pattern instanceof NBTTagList a) {
            List<NBTBase> wanted = elements(a);
            List<NBTBase> given = elements((NBTTagList) value);
            if (wanted.isEmpty()) return given.isEmpty();
            for (NBTBase element : wanted) {
                boolean found = false;
                for (NBTBase other : given) found |= matches(element, other);
                if (!found) return false;
            }
            return true;
        }
        return pattern.equals(value);
    }

    /** Puts the values of one compound into another one, also into compounds inside. */
    public static void merge(NBTTagCompound target, NBTTagCompound source) {
        for (String key : keys(source)) {
            NBTBase value = source.getTag(key);
            if (value instanceof NBTTagCompound inner && target.getTag(key) instanceof NBTTagCompound old)
                merge(old, inner);
            else target.setTag(key, value.copy());
        }
    }
}
