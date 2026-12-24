package com.marrybye.retromcrenewed.modules.village.item;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import com.marrybye.retromcrenewed.common.compat.BackhandCompat;
import com.marrybye.retromcrenewed.modules.village.VillageConfig;
import com.marrybye.retromcrenewed.modules.village.network.VillageNetwork;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Totem of Undying: cancels a death, see 26.4 LivingEntity.checkTotemDeathProtection. */
public class TotemHandler {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onDeath(LivingDeathEvent event) {
        EntityLivingBase entity = event.entityLiving;
        if (entity.worldObj.isRemote || event.source != null && event.source.canHarmInCreative()) {
            return;
        }
        ItemStack totem = takeTotem(entity);
        if (totem == null) {
            return;
        }
        event.setCanceled(true);
        entity.setHealth(1.0F);
        entity.clearActivePotions();
        entity.addPotionEffect(new PotionEffect(Potion.regeneration.id, 900, 1));
        entity.addPotionEffect(new PotionEffect(Potion.field_76444_x.id, 100, 1));
        entity.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 800, 0));
        VillageNetwork.sendTotemUsed(entity, totem);
    }

    /** Removes one totem from the hands (or the inventory when allowed) and returns a copy of it. */
    private static ItemStack takeTotem(EntityLivingBase entity) {
        ItemStack held = entity.getHeldItem();
        if (VillageItems.isTotem(held)) {
            ItemStack used = held.copy();
            if (entity instanceof EntityPlayer) {
                IInventory inventory = ((EntityPlayer) entity).inventory;
                inventory.decrStackSize(((EntityPlayer) entity).inventory.currentItem, 1);
            } else if (entity instanceof EntityLiving) {
                entity.setCurrentItemOrArmor(0, null);
            }
            return used;
        }
        if (!(entity instanceof EntityPlayer)) {
            return null;
        }
        EntityPlayer player = (EntityPlayer) entity;
        ItemStack offhand = BackhandCompat.getOffhandItem(player);
        if (VillageItems.isTotem(offhand)) {
            ItemStack used = offhand.copy();
            BackhandCompat.setOffhandItem(player, null);
            return used;
        }
        if (VillageConfig.totemFromInventory) {
            for (int slot = 0; slot < player.inventory.mainInventory.length; ++slot) {
                if (VillageItems.isTotem(player.inventory.mainInventory[slot])) {
                    return player.inventory.decrStackSize(slot, 1);
                }
            }
        }
        return null;
    }

}
