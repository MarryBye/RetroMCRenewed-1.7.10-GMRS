package com.marrybye.retromcrenewed.modules.spears.client;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.spears.ItemSpear;

/** Who charges with a spear, and who has just hit something with it. */
final class SpearUse {

    private static final int FEEDBACK_TICKS = 10;

    private static final Map<Entity, Integer> MOBS = new WeakHashMap<>();
    private static final Map<Entity, Integer> HITS = new WeakHashMap<>();

    private SpearUse() {}

    static void set(Entity mob, boolean charging) {
        if (charging) MOBS.put(mob, mob.ticksExisted);
        else MOBS.remove(mob);
    }

    /** @return false while the last hit is still shown */
    static boolean hit(Entity entity) {
        Integer last = HITS.get(entity);
        if (last != null && entity.ticksExisted - last <= FEEDBACK_TICKS) return false;
        HITS.put(entity, entity.ticksExisted);
        return true;
    }

    static float getTicksSinceHit(Entity entity, float partialTicks) {
        Integer last = HITS.get(entity);
        return last == null ? 0 : entity.ticksExisted - last + partialTicks;
    }

    /** How long the spear in the hand that is drawn right now is used, or 0. */
    static float getTicks(EntityLivingBase entity, float partialTicks) {
        if (entity instanceof EntityPlayer player) {
            if (ItemSpear.of(player.getItemInUse()) == null || Offhand.isUsing(player) != Offhand.isActive(player))
                return 0;
            return player.getItemInUseDuration() + partialTicks;
        }
        Integer start = MOBS.get(entity);
        return start == null ? 0 : entity.ticksExisted - start + partialTicks;
    }
}
