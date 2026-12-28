package com.marrybye.retromcrenewed.modules.end;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** A charged creeper takes the head off one of the mobs it blows up. */
public final class MobHeads {

    private static final String DROPPED = "retromcrenewed:dropped_head";

    @SubscribeEvent
    public void onDrops(LivingDropsEvent event) {
        Entity killer = event.source.getSourceOfDamage();
        if (!(killer instanceof EntityCreeper creeper) || !creeper.getPowered()
            || creeper.getEntityData()
                .getBoolean(DROPPED))
            return;
        ItemStack head = getHead(event.entityLiving);
        if (head == null) return;
        creeper.getEntityData()
            .setBoolean(DROPPED, true);
        event.entityLiving.entityDropItem(head, 0);
    }

    private static final Map<Class<?>, ItemStack> MORE = new HashMap<>();

    /** The head of a mob of another module. */
    public static void add(Class<? extends EntityLivingBase> mob, ItemStack head) {
        MORE.put(mob, head);
    }

    /** Null for mobs without one. */
    public static ItemStack getHead(EntityLivingBase mob) {
        if (mob instanceof EntitySkeleton skeleton)
            return new ItemStack(Items.skull, 1, skeleton.getSkeletonType() == 1 ? 1 : 0);
        // Zombies of other kinds are subclasses.
        if (mob.getClass() == EntityZombie.class && !((EntityZombie) mob).isVillager())
            return new ItemStack(Items.skull, 1, 2);
        if (mob instanceof EntityCreeper) return new ItemStack(Items.skull, 1, 4);
        ItemStack head = MORE.get(mob.getClass());
        return head == null ? null : head.copy();
    }
}
