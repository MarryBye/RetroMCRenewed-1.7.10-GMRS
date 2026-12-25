package com.marrybye.retromcrenewed.modules.animals;

import net.minecraft.entity.ai.EntityAITargetNonTamed;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import com.marrybye.retromcrenewed.modules.animals.block.BlockHoney;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityRabbit;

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

    /** Wolves hunt rabbits too. */
    @SubscribeEvent
    public void onJoin(EntityJoinWorldEvent event) {
        if (!event.world.isRemote && event.entity instanceof EntityWolf wolf)
            wolf.targetTasks.addTask(4, new EntityAITargetNonTamed(wolf, EntityRabbit.class, 200, false));
    }

    /** The jump factor of honey. */
    @SubscribeEvent
    public void onJump(LivingEvent.LivingJumpEvent event) {
        if (BlockHoney.isStandingOn(event.entityLiving)) event.entityLiving.motionY *= 0.5D;
    }
}
