package com.marrybye.retromcrenewed.common.registry;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.IGuiHandler;

/** Forge allows one gui handler per mod, so this one passes every gui on to the module that owns its id. */
public final class ModGuis implements IGuiHandler {

    private static final Map<Integer, IGuiHandler> HANDLERS = new HashMap<>();

    /** The handler gets every id between the two. */
    public static void register(int firstId, int lastId, IGuiHandler handler) {
        for (int id = firstId; id <= lastId; id++) {
            if (HANDLERS.put(id, handler) != null) throw new IllegalArgumentException("Gui id " + id + " is in use");
        }
    }

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        IGuiHandler handler = HANDLERS.get(id);
        return handler == null ? null : handler.getServerGuiElement(id, player, world, x, y, z);
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        IGuiHandler handler = HANDLERS.get(id);
        return handler == null ? null : handler.getClientGuiElement(id, player, world, x, y, z);
    }
}
