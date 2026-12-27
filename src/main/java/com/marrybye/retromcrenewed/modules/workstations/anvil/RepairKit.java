package com.marrybye.retromcrenewed.modules.workstations.anvil;

import com.marrybye.retromcrenewed.api.repair.RepairLevel;

/** The kits. The place in the list is the damage of the item, which worlds save: it is that of {@link RepairLevel}. */
public enum RepairKit {

    WOODEN(150, 1),
    STONE(300, 1),
    IRON(750, 2),
    GOLDEN(1000, 3),
    DIAMOND(3000, 5),
    NETHERITE(6000, 7);

    private static final RepairKit[] ALL = values();

    /** How much durability a new kit gives back. */
    public final int points;
    /** Levels that the repair of a whole thing of this material costs. */
    public final int worth;

    RepairKit(int points, int worth) {
        this.points = points;
        this.worth = worth;
    }

    public static RepairKit of(RepairLevel level) {
        return ALL[level.ordinal()];
    }

    static RepairKit byDamage(int damage) {
        return ALL[Math.max(0, Math.min(ALL.length - 1, damage))];
    }

    public String getItemName() {
        return name().toLowerCase(java.util.Locale.ROOT) + "_repair_kit";
    }

    public boolean repairs(RepairLevel level) {
        return level != null && level.ordinal() <= ordinal();
    }
}
