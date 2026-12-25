package com.marrybye.retromcrenewed.modules.nether.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

/** Outside of the Nether piglins and hoglins become undead after 15 seconds. */
final class Zombification {

    private static final int TICKS = 300;
    private static final int EQUIPMENT_SLOTS = 5;

    private final EntityLiving mob;
    boolean immune;
    int ticks;

    Zombification(EntityLiving mob) {
        this.mob = mob;
    }

    boolean isActive() {
        return !this.immune && !this.mob.worldObj.provider.isHellWorld;
    }

    /** True when it is time to convert. */
    boolean tick() {
        this.ticks = this.isActive() ? this.ticks + 1 : 0;
        return this.ticks > TICKS;
    }

    /** convertTo of 26.4. */
    void convertTo(EntityLiving next) {
        next.copyLocationAndAnglesFrom(this.mob);
        next.renderYawOffset = this.mob.renderYawOffset;
        next.rotationYawHead = this.mob.rotationYawHead;
        for (int slot = 0; slot < EQUIPMENT_SLOTS; ++slot) {
            ItemStack stack = this.mob.getEquipmentInSlot(slot);
            next.setCurrentItemOrArmor(slot, stack == null ? null : stack.copy());
        }
        if (this.mob.hasCustomNameTag()) {
            next.setCustomNameTag(this.mob.getCustomNameTag());
            next.setAlwaysRenderNameTag(this.mob.getAlwaysRenderNameTag());
        }
        if (this.mob.isNoDespawnRequired()) next.func_110163_bv();
        next.addPotionEffect(new PotionEffect(Potion.confusion.id, 200, 0));
        this.mob.setDead();
        this.mob.worldObj.spawnEntityInWorld(next);
    }
}
