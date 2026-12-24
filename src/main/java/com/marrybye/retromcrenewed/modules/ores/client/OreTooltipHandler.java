package com.marrybye.retromcrenewed.modules.ores.client;

import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.modules.ores.config.OresConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Adds an item's ore-dictionary names to its advanced tooltip when the config option is enabled. */
@SideOnly(Side.CLIENT)
public class OreTooltipHandler {

    @SubscribeEvent
    public void onOreDictTooltip(ItemTooltipEvent event) {
        if (!OresConfig.oreDictTooltips) return;
        if (!event.showAdvancedItemTooltips) return;
        if (event.itemStack == null || event.itemStack.getItem() == null) return;

        for (int oreID : OreDictionary.getOreIDs(event.itemStack)) {
            event.toolTip.add(OreDictionary.getOreName(oreID));
        }
    }
}
