package com.marrybye.retromcrenewed.modules.menu.client.screen;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.world.GameRules;
import net.minecraftforge.event.world.WorldEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The game rules that a world gets when it is created. 1.7.10 can only change them afterwards. */
public final class NewWorldRules {

    private static final Map<GuiCreateWorld, GameRules> COPIED = new WeakHashMap<>();

    /** Written by the client, used by the thread of the server that it starts. */
    private static volatile GameRules prepared;

    /** A world is created again, with everything as it was. */
    public static void copy(GuiCreateWorld screen, GameRules rules) {
        COPIED.put(screen, copy(rules));
    }

    static GameRules copied(GuiCreateWorld screen) {
        return COPIED.get(screen);
    }

    static GameRules copy(GameRules rules) {
        GameRules copy = new GameRules();
        copy.readGameRulesFromNBT(rules.writeGameRulesToNBT());
        return copy;
    }

    static void prepare(GameRules rules) {
        prepared = rules;
    }

    @SubscribeEvent
    public void onLoad(WorldEvent.Load event) {
        GameRules rules = prepared;
        if (rules == null || event.world.isRemote || event.world.provider.dimensionId != 0) return;
        prepared = null;
        if (event.world.getTotalWorldTime() == 0L) {
            event.world.getGameRules()
                .readGameRulesFromNBT(rules.writeGameRulesToNBT());
        }
    }
}
