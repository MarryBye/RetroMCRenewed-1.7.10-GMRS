package com.marrybye.retromcrenewed.bridges;

import net.minecraft.entity.item.EntityItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import com.marrybye.retromcrenewed.modules.ocean.entity.EntityGuardian;
import com.marrybye.retromcrenewed.modules.trims.TrimPattern;
import com.marrybye.retromcrenewed.modules.trims.TrimsModule;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Elder guardians drop the template of the tide. */
public final class TrimsOceanBridge implements IBridge {

    private static final int CHANCE = 5;

    @Override
    public void connect() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onDrops(LivingDropsEvent event) {
        if (!(event.entity instanceof EntityGuardian guardian) || !guardian.isElder()
            || guardian.getRNG()
                .nextInt(CHANCE) != 0)
            return;
        event.drops.add(
            new EntityItem(
                guardian.worldObj,
                guardian.posX,
                guardian.posY,
                guardian.posZ,
                TrimsModule.get(TrimPattern.TIDE, 1)));
    }
}
