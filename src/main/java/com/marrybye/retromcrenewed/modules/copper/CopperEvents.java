package com.marrybye.retromcrenewed.modules.copper;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.animals.AnimalItems;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Honeycombs wax copper, axes scrape off the wax and then the oxidation: HoneycombItem and AxeItem of 26.4. */
public final class CopperEvents {

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onInteract(PlayerInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getHeldItem();
        if (event.isCanceled() || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || held == null) return;
        boolean wax = held.getItem() == AnimalItems.honeycomb;
        if (!wax && !(held.getItem() instanceof ItemAxe)) return;
        World world = event.world;
        Block block = world.getBlock(event.x, event.y, event.z);
        CopperFamily family = CopperFamily.of(block);
        if (family == null || !player.canPlayerEdit(event.x, event.y, event.z, event.face, held)) return;
        boolean opens = block instanceof BlockDoor || block instanceof BlockTrapDoor || block instanceof BlockChest;
        if (opens && !player.isSneaking()) return;
        int state = family.getState(block, world.getBlockMetadata(event.x, event.y, event.z));
        boolean waxed = (state & CopperFamily.WAXED) != 0;
        if ((wax ? waxed : state == 0) || Offhand.wantsShield(player)) return;
        CopperModule.Change change = wax ? CopperModule.Change.WAX_ON
            : waxed ? CopperModule.Change.WAX_OFF : CopperModule.Change.SCRAPE;
        if (world.isRemote) {
            // Not cancelled, since the server would not hear of the click.
            player.swingItem();
            CopperModule.get()
                .showChange(world, event.x, event.y, event.z, change);
            return;
        }
        event.setCanceled(true);
        family.setState(world, event.x, event.y, event.z, wax || waxed ? state ^ CopperFamily.WAXED : state - 1);
        world.playSoundEffect(event.x + 0.5D, event.y + 0.5D, event.z + 0.5D, change.sound, 1, 1);
        if (!wax) held.damageItem(1, player);
        else if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) player.destroyCurrentEquippedItem();
    }
}
