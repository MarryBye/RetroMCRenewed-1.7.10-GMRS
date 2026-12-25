package com.marrybye.retromcrenewed.modules.animals;

import net.minecraft.entity.ai.EntityAITargetNonTamed;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import com.marrybye.retromcrenewed.modules.animals.block.BlockHoney;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityRabbit;
import com.marrybye.retromcrenewed.modules.animals.entity.TemptGoal;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** What newer versions changed about the animals of 1.7.10. */
public final class AnimalEvents {

    @SubscribeEvent
    public void onDrops(LivingDropsEvent event) {
        if (!AnimalsConfig.dropMutton || !(event.entityLiving instanceof EntitySheep sheep) || sheep.isChild()) return;
        int count = 1 + sheep.getRNG()
            .nextInt(2)
            + sheep.getRNG()
                .nextInt(event.lootingLevel + 1);
        ItemStack meat = new ItemStack(sheep.isBurning() ? AnimalItems.cookedMutton : AnimalItems.mutton, count);
        event.drops.add(new EntityItem(sheep.worldObj, sheep.posX, sheep.posY, sheep.posZ, meat));
    }

    @SubscribeEvent
    public void onJoin(EntityJoinWorldEvent event) {
        if (event.world.isRemote) return;
        // Wolves hunt rabbits too.
        if (event.entity instanceof EntityWolf wolf)
            wolf.targetTasks.addTask(4, new EntityAITargetNonTamed(wolf, EntityRabbit.class, 200, false));
        if (event.entity instanceof EntityHorse horse && AnimalsConfig.modernTemptation)
            horse.tasks.addTask(3, new TemptGoal(horse, 1.25D, AnimalEvents::isHorseTreat));
    }

    /** The tag {@code horse_tempt_items}. */
    private static boolean isHorseTreat(ItemStack stack) {
        return stack != null && (stack.getItem() == Items.golden_carrot || stack.getItem() == Items.golden_apple);
    }

    /** The jump factor of honey. */
    @SubscribeEvent
    public void onJump(LivingEvent.LivingJumpEvent event) {
        if (BlockHoney.isStandingOn(event.entityLiving)) event.entityLiving.motionY *= 0.5D;
    }
}
