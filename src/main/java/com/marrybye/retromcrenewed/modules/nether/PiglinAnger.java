package com.marrybye.retromcrenewed.modules.nether;

import net.minecraft.block.Block;
import net.minecraft.inventory.IInventory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;

import com.marrybye.retromcrenewed.modules.nether.entity.EntityPiglin;
import com.marrybye.retromcrenewed.modules.nether.entity.PiglinItems;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Piglins do not like it when somebody takes their gold or looks into their chests. */
public final class PiglinAnger {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBreak(BlockEvent.BreakEvent event) {
        if (!event.world.isRemote && PiglinItems.isGuarded(event.block, event.blockMetadata))
            EntityPiglin.anger(event.getPlayer(), false);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onOpen(PlayerInteractEvent event) {
        if (event.world.isRemote || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) return;
        Block block = event.world.getBlock(event.x, event.y, event.z);
        boolean chest = event.world.getTileEntity(event.x, event.y, event.z) instanceof IInventory;
        if (chest && PiglinItems.isGuarded(block, event.world.getBlockMetadata(event.x, event.y, event.z)))
            EntityPiglin.anger(event.entityPlayer, true);
    }
}
