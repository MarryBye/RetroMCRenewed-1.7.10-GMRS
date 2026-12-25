package com.marrybye.retromcrenewed.common.leash;

import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;

/** The leash of something that is no mob. */
public final class Leash {

    private static final String KEY = "Leash";

    Entity holder;
    /** Whom to look for after loading. */
    private NBTTagCompound saved;

    public void write(NBTTagCompound tag) {
        NBTTagCompound leash = this.holder == null ? this.saved : Leashes.write(this.holder);
        if (leash != null) tag.setTag(KEY, leash);
    }

    public void read(NBTTagCompound tag) {
        this.saved = tag.hasKey(KEY) ? tag.getCompoundTag(KEY) : null;
    }

    void restore(Entity entity) {
        if (this.saved == null) return;
        Entity found = Leashes.find(entity, this.saved);
        if (found != null) Leashes.attach(entity, found);
        else if (entity.ticksExisted > Leashes.RESTORE_TICKS) entity.func_145778_a(Items.lead, 1, 0);
        else return;
        this.saved = null;
    }
}
