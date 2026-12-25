package com.marrybye.retromcrenewed.modules.trims;

import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** The trim of a piece of armour. It is saved in the tag of the item as in 1.20: Trim: {material, pattern}. */
public final class ArmorTrim {

    private static final String TAG = "Trim";
    private static final String MATERIAL = "material";
    private static final String PATTERN = "pattern";
    private static final int TAG_COMPOUND = 10;

    public final TrimMaterial material;
    public final TrimPattern pattern;

    ArmorTrim(TrimMaterial material, TrimPattern pattern) {
        this.material = material;
        this.pattern = pattern;
    }

    /** The tag trimmable_armor, which here includes the armour of all mods. */
    public static boolean canHave(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemArmor;
    }

    /** The trim of an item, or null. */
    public static ArmorTrim of(ItemStack stack) {
        if (!canHave(stack) || !stack.hasTagCompound()
            || !stack.getTagCompound()
                .hasKey(TAG, TAG_COMPOUND))
            return null;
        NBTTagCompound tag = stack.getTagCompound()
            .getCompoundTag(TAG);
        for (TrimMaterial material : TrimMaterial.values()) {
            if (!material.getName()
                .equals(tag.getString(MATERIAL))) continue;
            for (TrimPattern pattern : TrimPattern.values()) {
                if (pattern.getName()
                    .equals(tag.getString(PATTERN))) return new ArmorTrim(material, pattern);
            }
        }
        return null;
    }

    boolean isSame(ArmorTrim other) {
        return other != null && other.material == this.material && other.pattern == this.pattern;
    }

    void put(ItemStack stack) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString(MATERIAL, this.material.getName());
        tag.setString(PATTERN, this.pattern.getName());
        stack.setTagInfo(TAG, tag);
    }
}
