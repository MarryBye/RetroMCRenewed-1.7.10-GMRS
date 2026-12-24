package com.marrybye.retromcrenewed.modules.caves.block;

import net.minecraft.util.DamageSource;

/** Damage of stalagmites, falling stalactites and axolotls out of water. */
public final class CaveDamage {

    /** Bypasses armour like a fall, 26.4 tag {@code bypasses_armor}. */
    public static final DamageSource STALAGMITE = new CaveSource("retromcrenewed.stalagmite", true);
    /** 26.4 {@code dry_out}: an axolotl that stays out of water for too long. */
    public static final DamageSource DRY_OUT = new CaveSource("retromcrenewed.dry_out", true);
    public static final DamageSource FALLING_STALACTITE = new CaveSource("retromcrenewed.falling_stalactite", false);

    private CaveDamage() {}

    private static final class CaveSource extends DamageSource {

        CaveSource(String name, boolean bypassArmor) {
            super(name);
            if (bypassArmor) setDamageBypassesArmor();
        }
    }
}
