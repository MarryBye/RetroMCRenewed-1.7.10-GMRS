package com.marrybye.retromcrenewed.modules.potions;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import com.marrybye.retromcrenewed.common.entity.Glowing;
import com.marrybye.retromcrenewed.common.registry.PotionIds;

/** Glowing, levitation and slow falling; the numbers are in LivingEntity of 26.4. */
public final class ModernEffects {

    public static Potion glowing;
    public static Potion levitation;
    public static Potion slowFalling;

    private static final double SLOW_GRAVITY = 0.01D;

    private ModernEffects() {}

    static void init() {
        glowing = create(PotionsConfig.glowingId, false, 0x94A061, "glowing");
        levitation = create(PotionsConfig.levitationId, true, 0xCEFFFF, "levitation");
        slowFalling = create(PotionsConfig.slowFallingId, false, 0xF3CFB9, "slow_falling");
    }

    private static Potion create(int preferred, boolean bad, int color, String name) {
        return new ModernPotion(PotionIds.allocate(name, preferred), bad, color, name);
    }

    /** What is taken from the vertical speed in a tick. */
    public static double getGravity(EntityLivingBase entity, double gravity) {
        PotionEffect levitates = entity.getActivePotionEffect(levitation);
        if (levitates != null) return -(0.05D * (levitates.getAmplifier() + 1) - entity.motionY) * 0.2D;
        return entity.motionY <= 0 && entity.isPotionActive(slowFalling) ? Math.min(gravity, SLOW_GRAVITY) : gravity;
    }

    public static void tick(EntityLivingBase entity) {
        if (entity.isPotionActive(levitation) || entity.isPotionActive(slowFalling)) entity.fallDistance = 0;
        if (!entity.worldObj.isRemote) Glowing.setGlowing(entity, entity.isPotionActive(glowing));
    }
}
