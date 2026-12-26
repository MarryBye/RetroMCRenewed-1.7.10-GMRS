package com.marrybye.retromcrenewed.modules.chests;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.inventory.ITieredChest;
import com.marrybye.retromcrenewed.common.item.OreNames;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Chests in boats and minecarts become larger when they are clicked with a template. The piece of material that the
 * smithing table takes comes from the inventory.
 */
public final class VehicleUpgrade {

    @SubscribeEvent
    public void onInteract(EntityInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack template = player.getHeldItem();
        if (template == null || template.getItem() != ChestsModule.template
            || !(event.target instanceof ITieredChest chest)) return;
        ChestTier tier = ChestTier.get(template.getItemDamage());
        if (ChestTier.getNext(chest.getChestTier()) != tier) return;
        event.setCanceled(true);
        if (player.worldObj.isRemote) return;
        if (!player.capabilities.isCreativeMode) {
            if (!takeMaterial(player, tier)) {
                player.addChatMessage(
                    new ChatComponentTranslation(
                        "retromcrenewed.chests.noMaterial",
                        new ChatComponentTranslation(
                            "item.retromcrenewed.smithing_template." + tier.getName() + "_chest_upgrade.ingredients")));
                return;
            }
            if (--template.stackSize <= 0) player.destroyCurrentEquippedItem();
        }
        chest.setChestTier(tier);
        player.worldObj.playSoundAtEntity(event.target, "retromcrenewed:block.smithing_table.use", 1, 1);
    }

    private static boolean takeMaterial(EntityPlayer player, ChestTier tier) {
        for (int slot = 0; slot < player.inventory.mainInventory.length; slot++) {
            if (!OreNames.is(player.inventory.mainInventory[slot], tier.material)) continue;
            player.inventory.decrStackSize(slot, 1);
            return true;
        }
        return false;
    }
}
