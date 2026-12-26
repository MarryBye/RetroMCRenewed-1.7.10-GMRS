package com.marrybye.retromcrenewed.mixins.early.tweaks;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.item.Item;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.inventory.ITieredChest;
import com.marrybye.retromcrenewed.modules.tweaks.TweaksConfig;

/** Removes the extra chest that a broken chest minecart used to drop next to the standalone minecart item. */
@Mixin(EntityMinecartChest.class)
public class MixinEntityMinecartChest {

    @Redirect(
        method = "killMinecart",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/item/EntityMinecartChest;func_145778_a(Lnet/minecraft/item/Item;IF)Lnet/minecraft/entity/item/EntityItem;"))
    private EntityItem tweaks$noExtraChest(EntityMinecartChest minecart, Item item, int size, float offset) {
        if (TweaksConfig.isEnabled() && TweaksConfig.isMinecartChestNoExtraChest()) {
            return null;
        }
        ChestTier tier = ((ITieredChest) minecart).getChestTier();
        if (tier != null) return minecart.entityDropItem(tier.getChest(), offset);
        return minecart.func_145778_a(item, size, offset);
    }
}
