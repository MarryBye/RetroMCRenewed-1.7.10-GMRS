package com.marrybye.retromcrenewed.modules.end.client;

import net.minecraft.client.renderer.entity.RenderDragon;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityEnderCrystal;

/** The dragon of 1.7.10 with the beam of 26.4. */
public class RenderModernDragon extends RenderDragon {

    @Override
    public void doRender(EntityDragon dragon, double x, double y, double z, float yaw, float partialTicks) {
        EntityEnderCrystal crystal = dragon.healingEnderCrystal;
        dragon.healingEnderCrystal = null;
        super.doRender(dragon, x, y, z, yaw, partialTicks);
        dragon.healingEnderCrystal = crystal;
        if (crystal == null) return;
        double left = 1 - partialTicks;
        CrystalBeam.drawToDragon(
            crystal,
            x,
            y,
            z,
            crystal.posX - dragon.posX - (dragon.prevPosX - dragon.posX) * left,
            crystal.posY - dragon.posY - (dragon.prevPosY - dragon.posY) * left,
            crystal.posZ - dragon.posZ - (dragon.prevPosZ - dragon.posZ) * left,
            partialTicks);
    }
}
