package com.marrybye.retromcrenewed.modules.spears;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Zombies and zombie pigmen that carry spears. */
public final class SpearMobs {

    private static final double APPROACH = 10;
    private static final int PIGMAN_PAUSE = 40;

    private static final class Pigman {

        private final MobCharge charge;
        private int pause;

        private Pigman(EntityPigZombie mob) {
            this.charge = new MobCharge(mob);
        }
    }

    private final Map<EntityPigZombie, Pigman> pigmen = new WeakHashMap<>();

    /** Zombie.populateDefaultEquipmentSlots: swords and spears are equally rare, 1.7.10 has only the swords. */
    public static void equip(EntityZombie zombie) {
        ItemStack held = zombie.getHeldItem();
        if (!SpearsConfig.mobsWithSpears || held == null) return;
        Item item = held.getItem();
        if (item == Items.iron_sword && zombie.getRNG()
            .nextBoolean()) zombie.setCurrentItemOrArmor(0, new ItemStack(SpearsModule.iron));
        else if (item == Items.golden_sword && zombie.getRNG()
            .nextInt(20) == 0) zombie.setCurrentItemOrArmor(0, new ItemStack(SpearsModule.golden));
    }

    @SubscribeEvent
    public void onJoin(EntityJoinWorldEvent event) {
        if (!event.world.isRemote && event.entity instanceof EntityZombie zombie)
            zombie.tasks.addTask(1, new EntityAISpearUse(zombie, 1, APPROACH, 2));
    }

    /** They have no tasks in 1.7.10 and run at their target by themselves, so they cannot turn away in between. */
    @SubscribeEvent
    public void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entity instanceof EntityPigZombie mob) || mob.worldObj.isRemote
            || ItemSpear.of(mob.getHeldItem()) == null) return;
        Pigman pigman = this.pigmen.computeIfAbsent(mob, Pigman::new);
        pigman.charge.tick();
        Entity target = mob.getEntityToAttack();
        boolean near = target != null && target.isEntityAlive()
            && mob.getDistanceSqToEntity(target) < APPROACH * APPROACH;
        if (pigman.pause > 0) --pigman.pause;
        if (!pigman.charge.isActive()) {
            if (near && pigman.pause == 0) pigman.charge.start();
        } else if (!near || pigman.charge.isOver()) {
            pigman.charge.stop();
            pigman.pause = PIGMAN_PAUSE;
        }
    }
}
