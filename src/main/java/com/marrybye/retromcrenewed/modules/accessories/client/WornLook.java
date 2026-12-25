package com.marrybye.retromcrenewed.modules.accessories.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.accessories.BodyPart;
import com.marrybye.retromcrenewed.modules.accessories.PlayerAccessories;
import com.marrybye.retromcrenewed.modules.accessories.baubles.Baubles;

/** Exchanges what a player wears for what others see, only while the player is drawn. */
public final class WornLook {

    private WornLook() {}

    public static void apply(EntityPlayer player, Runnable draw) {
        PlayerAccessories accessories = PlayerAccessories.get(player);
        if (accessories == null) {
            draw.run();
            return;
        }
        ItemStack[] armor = player.inventory.armorInventory;
        ItemStack[] baubles = Baubles.getStacks(player);
        ItemStack[] wornArmor = armor.clone();
        ItemStack[] wornBaubles = baubles.clone();
        for (BodyPart part : BodyPart.values()) {
            ItemStack cosmetic = accessories.getCosmetic(part);
            if (accessories.isHidden(part.ordinal())) armor[part.getArmorIndex()] = null;
            else if (cosmetic != null) armor[part.getArmorIndex()] = cosmetic;
        }
        for (int slot = 0; slot < baubles.length; slot++) {
            if (accessories.isHidden(PlayerAccessories.FIRST_BAUBLE + slot)) baubles[slot] = null;
        }
        try {
            draw.run();
        } finally {
            System.arraycopy(wornArmor, 0, armor, 0, armor.length);
            System.arraycopy(wornBaubles, 0, baubles, 0, baubles.length);
        }
    }
}
