package com.marrybye.retromcrenewed.modules.accessories.baubles.original.api;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;

import com.marrybye.retromcrenewed.modules.accessories.baubles.original.common.lib.PlayerHandler;

public class BaublesApi {

    public static IInventory getBaubles(EntityPlayer player) {
        return PlayerHandler.getPlayerBaubles(player);
    }
}
