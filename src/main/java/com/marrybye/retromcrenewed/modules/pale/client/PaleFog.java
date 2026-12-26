package com.marrybye.retromcrenewed.modules.pale.client;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.EntityViewRenderEvent;

import com.marrybye.retromcrenewed.modules.pale.PaleConfig;
import com.marrybye.retromcrenewed.modules.pale.world.PaleBiomes;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The fog of the pale garden, relative to the one that 1.7.10 has everywhere in the overworld. */
public final class PaleFog {

    private static final float RED = 0x81 / (float) 0xC0;
    private static final float GREEN = 0x77 / (float) 0xD8;
    private static final float BLUE = 0x70 / (float) 0xFF;
    private static final int RANGE = 12;
    private static final int STEP = 4;

    @SubscribeEvent
    public void onFogColor(EntityViewRenderEvent.FogColors event) {
        if (!PaleConfig.paleFog || PaleBiomes.paleGarden == null || event.block.getMaterial() != Material.air) return;
        float amount = getAmount(event.entity);
        event.red *= 1 + (RED - 1) * amount;
        event.green *= 1 + (GREEN - 1) * amount;
        event.blue *= 1 + (BLUE - 1) * amount;
    }

    /** The part of the biomes around that is pale. */
    private static float getAmount(Entity viewer) {
        World world = viewer.worldObj;
        int x = MathHelper.floor_double(viewer.posX);
        int z = MathHelper.floor_double(viewer.posZ);
        int count = 0;
        int all = 0;
        for (int dx = -RANGE; dx <= RANGE; dx += STEP) for (int dz = -RANGE; dz <= RANGE; dz += STEP) {
            all++;
            if (world.getBiomeGenForCoords(x + dx, z + dz) == PaleBiomes.paleGarden) count++;
        }
        return (float) count / all;
    }
}
