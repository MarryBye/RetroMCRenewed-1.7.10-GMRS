package com.marrybye.retromcrenewed.common.entity;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldSettings.GameType;
import net.minecraftforge.common.util.EnumHelper;

/** The spectator mode, which came with 1.8. Mods add it under the same id; then theirs is used. */
public final class GameModes {

    private static final int SPECTATOR_ID = 3;

    private static GameType spectator;

    private GameModes() {}

    public static void init() {
        for (GameType mode : GameType.values()) if (mode.getID() == SPECTATOR_ID) spectator = mode;
        if (spectator == null) spectator = EnumHelper.addEnum(
            GameType.class,
            "SPECTATOR",
            new Class<?>[] { int.class, String.class },
            new Object[] { SPECTATOR_ID, "spectator" });
    }

    public static GameType getSpectator() {
        return spectator;
    }

    public static boolean isSpectator(GameType mode) {
        return mode != null && mode.getID() == SPECTATOR_ID;
    }

    /** Only the server knows the modes of players; on a client this is false. */
    public static boolean isSpectator(Object player) {
        return player instanceof EntityPlayerMP playerMP && isSpectator(playerMP.theItemInWorldManager.getGameType());
    }
}
