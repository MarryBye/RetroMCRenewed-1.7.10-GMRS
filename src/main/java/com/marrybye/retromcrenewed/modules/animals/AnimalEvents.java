package com.marrybye.retromcrenewed.modules.animals;

import java.util.List;

import net.minecraft.entity.ai.EntityAITargetNonTamed;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import com.marrybye.retromcrenewed.api.info.MobDrop;
import com.marrybye.retromcrenewed.api.info.MobDrops;
import com.marrybye.retromcrenewed.modules.animals.block.BlockHoney;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityArmadillo;
import com.marrybye.retromcrenewed.modules.animals.entity.EntityRabbit;
import com.marrybye.retromcrenewed.modules.animals.entity.TemptGoal;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** What newer versions changed about the animals of 1.7.10. */
public final class AnimalEvents {

    private static final double SPIDER_FEAR = 6;
    private static final int SPIDER_LOOK_TICKS = 10;

    static void addDrops() {
        if (!AnimalsConfig.dropMutton) return;
        addMutton(new ItemStack(AnimalItems.mutton), "raw", false);
        addMutton(new ItemStack(AnimalItems.cookedMutton), "burning", true);
    }

    private static void addMutton(ItemStack meat, String condition, boolean isBurning) {
        MobDrops.add(
            EntitySheep.class,
            MobDrop.of(meat)
                .count(1, 2)
                .looting(1)
                .only(sheep -> !sheep.isChild())
                .when("drop.retromcrenewed." + condition, event -> event.entityLiving.isBurning() == isBurning));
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

    /**
     * Spiders keep away from armadillos that are not rolled up. Those of 1.7.10 have no list of goals, so they get a
     * way
     * to go instead.
     */
    @SubscribeEvent
    public void onSpiderUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntitySpider spider) || spider.worldObj.isRemote
            || spider.ticksExisted % SPIDER_LOOK_TICKS != 0) return;
        List<?> near = spider.worldObj
            .getEntitiesWithinAABB(EntityArmadillo.class, spider.boundingBox.expand(SPIDER_FEAR, 3, SPIDER_FEAR));
        for (Object other : near) {
            EntityArmadillo armadillo = (EntityArmadillo) other;
            if (armadillo.isScared()) continue;
            Vec3 place = RandomPositionGenerator.findRandomTargetBlockAwayFrom(
                spider,
                16,
                7,
                Vec3.createVectorHelper(armadillo.posX, armadillo.posY, armadillo.posZ));
            if (place == null) return;
            spider.setTarget(null);
            spider.setPathToEntity(
                spider.worldObj.getEntityPathToXYZ(
                    spider,
                    MathHelper.floor_double(place.xCoord),
                    MathHelper.floor_double(place.yCoord),
                    MathHelper.floor_double(place.zCoord),
                    16,
                    true,
                    false,
                    false,
                    true));
            return;
        }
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
