package com.marrybye.retromcrenewed.modules.chests.client;

import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Boats and minecarts tell which chest is in them. */
public final class ChestTooltip {

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public void onTooltip(ItemTooltipEvent event) {
        ChestTier tier = ChestTier.read(event.itemStack.getTagCompound());
        if (tier != null) event.toolTip.add(
            1,
            EnumChatFormatting.GRAY + tier.getChest()
                .getDisplayName());
    }
}
