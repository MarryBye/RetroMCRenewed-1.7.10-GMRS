package com.marrybye.retromcrenewed.modules.tweaks;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.entity.GameModes;

/** 26.4 {@code SleepStatus}: how many players of a dimension have to sleep to skip the night. */
public final class SleepPercentage {

    /** Name of the 26.4 game rule. The value is stored with the world like every other rule. */
    public static final String RULE = "playersSleepingPercentage";
    public static final int DEFAULT = 100;

    private SleepPercentage() {}

    public static int get(World world) {
        GameRules rules = world.getGameRules();
        if (!rules.hasRule(RULE)) return DEFAULT;
        try {
            return Math.max(0, Integer.parseInt(rules.getGameRuleStringValue(RULE)));
        } catch (NumberFormatException e) {
            // The vanilla /gamerule command accepts any text.
            return DEFAULT;
        }
    }

    /** At least one player always has to sleep; above 100 percent the night cannot be skipped. */
    public static int sleepersNeeded(int players, int percentage) {
        return Math.max(1, MathHelper.ceiling_float_int(players * percentage / 100.0F));
    }

    /**
     * @param longEnough count only players who already slept long enough to skip the night
     */
    @SuppressWarnings("unchecked")
    public static boolean areEnoughSleeping(World world, int percentage, boolean longEnough) {
        int players = 0;
        int sleeping = 0;
        for (EntityPlayer player : (List<EntityPlayer>) world.playerEntities) {
            if (GameModes.isSpectator(player)) continue;
            players++;
            if (longEnough ? player.isPlayerFullyAsleep() : player.isPlayerSleeping()) sleeping++;
        }
        return sleeping >= sleepersNeeded(players, percentage);
    }
}
