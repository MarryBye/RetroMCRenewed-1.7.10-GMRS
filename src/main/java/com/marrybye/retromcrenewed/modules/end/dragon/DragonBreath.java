package com.marrybye.retromcrenewed.modules.end.dragon;

import java.util.List;

import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.modules.potions.PotionItems;
import com.marrybye.retromcrenewed.modules.potions.entity.EntityAreaEffectCloud;

/** Filling bottles with the breath of the dragon: BottleItem of 26.4. */
public final class DragonBreath {

    private static final float USED_RADIUS = 0.5F;

    private DragonBreath() {}

    /** Whether there was breath around the player, which is in a bottle now. Only on the server. */
    @SuppressWarnings("unchecked")
    public static boolean collect(ItemStack bottles, EntityPlayer player) {
        List<EntityAreaEffectCloud> clouds = player.worldObj
            .getEntitiesWithinAABB(EntityAreaEffectCloud.class, player.boundingBox.expand(2, 2, 2));
        for (EntityAreaEffectCloud cloud : clouds) {
            if (!(cloud.getOwner() instanceof EntityDragon)) continue;
            cloud.setRadius(cloud.getRadius() - USED_RADIUS);
            player.worldObj.playSoundAtEntity(player, "retromcrenewed:item.bottle.fill_dragonbreath", 1, 1);
            // The slot is still needed for the bottles that are left.
            if (!player.capabilities.isCreativeMode) bottles.stackSize--;
            ItemStack breath = new ItemStack(PotionItems.dragonBreath);
            if (!player.inventory.addItemStackToInventory(breath)) player.dropPlayerItemWithRandomChoice(breath, false);
            return true;
        }
        return false;
    }
}
