package com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.expanded;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

import com.marrybye.retromcrenewed.modules.accessories.baubles.original.api.BaubleType;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.LoaderState;

/** The types of slots, and which slots players have. Mods add theirs during their pre-initialization. */
public class BaubleExpandedSlots {

    public static final int slotLimit = 20;
    public static final String invalidType = "";
    public static final String unknownType = "unknown";
    public static final String ringType = "ring";
    public static final String amuletType = "amulet";
    public static final String beltType = "belt";
    public static final String universalType = "universal";
    public static final String headType = "head";
    public static final String bodyType = "body";
    public static final String charmType = "charm";
    public static final String capeType = "cape";
    public static final String shieldType = "shield";
    public static final String quiverType = "quiver";
    public static final String gauntletType = "gauntlet";
    public static final String earringType = "earring";
    public static final String wingsType = "wings";

    private static final ArrayList<String> TYPES = new ArrayList<>(
        Arrays.asList(
            unknownType,
            ringType,
            amuletType,
            beltType,
            universalType,
            headType,
            bodyType,
            charmType,
            capeType,
            shieldType,
            quiverType,
            gauntletType,
            earringType,
            wingsType));
    private static final List<String> SLOTS = new ArrayList<>(Arrays.asList(amuletType, ringType, ringType, beltType));

    private static boolean canChange() {
        return Loader.instance()
            .getLoaderState() == LoaderState.PREINITIALIZATION;
    }

    private static boolean canAssign(String type) {
        return canChange() && isTypeRegistered(type) && !unknownType.equals(type);
    }

    public static boolean tryRegisterType(String type) {
        if (type == null || type.isEmpty()) return false;
        if (isTypeRegistered(type)) return true;
        return canChange() && TYPES.add(type);
    }

    public static boolean tryAssignSlotOfType(String type) {
        return canAssign(type) && SLOTS.size() < slotLimit && SLOTS.add(type);
    }

    public static boolean tryUnassignSlotOfType(String type) {
        int last = SLOTS.lastIndexOf(type);
        if (!canAssign(type) || last < 0) return false;
        SLOTS.remove(last);
        return true;
    }

    public static boolean tryAssignSlotsUpToMinimum(String type, int minimum) {
        if (minimum < 1 || !canAssign(type)) return false;
        while (totalCurrentlyAssignedSlotsOfType(type) < minimum) {
            if (!tryAssignSlotOfType(type)) return false;
        }
        return true;
    }

    public static boolean tryUnassignSlotsDownToMaximum(String type, int maximum) {
        if (!canAssign(type)) return false;
        while (totalCurrentlyAssignedSlotsOfType(type) > Math.max(0, maximum)) tryUnassignSlotOfType(type);
        return true;
    }

    public static int totalCurrentlyAssignedSlotsOfType(String type) {
        return getIndexesOfAssignedSlotsOfType(type).length;
    }

    public static int[] getIndexesOfAssignedSlotsOfType(String type) {
        return IntStream.range(0, SLOTS.size())
            .filter(
                slot -> SLOTS.get(slot)
                    .equals(type))
            .toArray();
    }

    public static boolean isTypeRegistered(String type) {
        return TYPES.contains(type);
    }

    public static int slotsCurrentlyUsed() {
        return SLOTS.size();
    }

    public static int slotsCurrentlyUnused() {
        return slotLimit - SLOTS.size();
    }

    public static String getSlotType(int slot) {
        return slot >= 0 && slot < SLOTS.size() ? SLOTS.get(slot) : unknownType;
    }

    public static int getIndexOfTypeInRegisteredTypes(String type) {
        return TYPES.indexOf(type);
    }

    public static ArrayList<String> getCurrentlyRegisteredTypes() {
        return TYPES;
    }

    public static String[] getCurrentSlotAssignments() {
        return SLOTS.toArray(new String[0]);
    }

    public static String getTypeFromBaubleType(BaubleType type) {
        return type == null ? invalidType
            : type.name()
                .toLowerCase(Locale.ENGLISH);
    }
}
