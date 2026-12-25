package com.marrybye.retromcrenewed.modules.spears;

import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;

/** The use of an item by a mob, which 1.7.10 only knows from players. */
final class MobCharge {

    private final EntityLiving mob;
    private SpearCharges.Charge charge;
    private int ticks;

    MobCharge(EntityLiving mob) {
        this.mob = mob;
    }

    boolean isActive() {
        return this.charge != null;
    }

    void start() {
        this.charge = new SpearCharges.Charge();
        this.ticks = 0;
        SpearsNetwork.send(this.mob, SpearsNetwork.START);
    }

    void stop() {
        if (this.charge == null) return;
        this.charge = null;
        SpearsNetwork.send(this.mob, SpearsNetwork.STOP);
    }

    /** Every tick, also while the spear is not lowered: it has to know how fast the mob is. */
    void tick() {
        SpearCharges charges = SpearsModule.get()
            .getCharges();
        charges.remember(SpearHits.getRoot(this.mob));
        ItemStack held = this.mob.getHeldItem();
        if (this.charge == null) return;
        if (ItemSpear.of(held) == null) this.stop();
        else charges.tick(this.mob, held, ++this.ticks, this.charge);
    }

    boolean isOver() {
        ItemSpear spear = ItemSpear.of(this.mob.getHeldItem());
        return spear == null || this.ticks >= spear.stats.getChargeTicks();
    }
}
