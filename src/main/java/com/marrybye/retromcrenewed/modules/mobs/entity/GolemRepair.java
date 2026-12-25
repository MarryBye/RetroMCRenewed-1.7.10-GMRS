package com.marrybye.retromcrenewed.modules.mobs.entity;

import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import com.marrybye.retromcrenewed.modules.mobs.MobsConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** IronGolem and Crackiness of 26.4: a hurt golem gets cracks, and iron ingots repair it. */
public final class GolemRepair {

    private static final float INGOT_HEALTH = 25;

    /** @return from 0 for a golem without cracks to 3 */
    public static int getCrackiness(EntityIronGolem golem) {
        float health = golem.getHealth() / golem.getMaxHealth();
        return !MobsConfig.golemCracks || health >= 0.75F ? 0 : health >= 0.5F ? 1 : health >= 0.25F ? 2 : 3;
    }

    @SubscribeEvent
    public void onInteract(EntityInteractEvent event) {
        ItemStack stack = event.entityPlayer.getHeldItem();
        if (!MobsConfig.golemCracks || stack == null
            || stack.getItem() != Items.iron_ingot
            || !(event.target instanceof EntityIronGolem golem)
            || golem.getHealth() >= golem.getMaxHealth()
            || golem.isDead) return;
        event.setCanceled(true);
        event.entityPlayer.swingItem();
        if (golem.worldObj.isRemote) return;
        golem.heal(INGOT_HEALTH);
        golem.playSound(
            "retromcrenewed:entity.iron_golem.repair",
            1,
            1 + (golem.getRNG()
                .nextFloat()
                - golem.getRNG()
                    .nextFloat())
                * 0.2F);
        if (!event.entityPlayer.capabilities.isCreativeMode && --stack.stackSize == 0)
            event.entityPlayer.destroyCurrentEquippedItem();
    }
}
