package com.marrybye.retromcrenewed.modules.materials;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.apache.commons.lang3.ArrayUtils;

/** Horse armour of copper and netherite. A horse saves the item and tells the clients a number, 1 to 3 in 1.7.10. */
public final class HorseArmor {

    private static final int FIRST = 4;
    private static final int[] PROTECTION = { 4, 19 };
    private static final String[] TEXTURES = { "retromcrenewed:textures/entity/horse/armor/horse_armor_copper.png",
        "retromcrenewed:textures/entity/horse/armor/horse_armor_netherite.png" };
    /** Parts of the names under which the client keeps the composed textures. */
    private static final String[] TEXTURE_IDS = { "cop", "net" };

    private HorseArmor() {}

    private static Item[] getItems() {
        return new Item[] { MaterialItems.copperHorseArmor, MaterialItems.netheriteHorseArmor };
    }

    public static boolean isOwn(Item item) {
        return ArrayUtils.contains(getItems(), item);
    }

    /** Its number, or 0 if it is none of these. */
    public static int getIndex(ItemStack stack) {
        int own = stack == null ? -1 : ArrayUtils.indexOf(getItems(), stack.getItem());
        return own < 0 ? 0 : FIRST + own;
    }

    public static int[] addProtection(int[] values) {
        return ArrayUtils.addAll(values, PROTECTION);
    }

    public static String[] addTextures(String[] textures) {
        return ArrayUtils.addAll(textures, TEXTURES);
    }

    public static String[] addTextureIds(String[] ids) {
        return ArrayUtils.addAll(ids, TEXTURE_IDS);
    }
}
