package com.marrybye.retromcrenewed.modules.accessories;

/** The four slots for armour, from the head down. Everything else that is worn belongs to one of them. */
public enum BodyPart {

    HEAD,
    CHEST,
    LEGS,
    FEET;

    /** The index in {@code InventoryPlayer.armorInventory}, which begins with the boots. */
    public int getArmorIndex() {
        return 3 - ordinal();
    }

    /** The place of a type of Baubles. Hands belong to the chest, as the sleeves of armour do. */
    public static BodyPart of(String type) {
        return switch (type) {
            case "head", "earring", "amulet", "face", "hat" -> HEAD;
            case "belt", "sash", "legs" -> LEGS;
            case "feet", "boots", "shoes", "anklet" -> FEET;
            default -> CHEST;
        };
    }
}
