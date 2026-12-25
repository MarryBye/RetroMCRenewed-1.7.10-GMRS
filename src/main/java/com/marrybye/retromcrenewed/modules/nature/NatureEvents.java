package com.marrybye.retromcrenewed.modules.nature;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;

import com.marrybye.retromcrenewed.modules.nature.world.NaturePlants;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public final class NatureEvents {

    @SubscribeEvent
    public void onDecorate(DecorateBiomeEvent.Pre event) {
        if (NatureConfig.generateBamboo)
            NaturePlants.generateBamboo(event.world, event.rand, event.chunkX >> 4, event.chunkZ >> 4);
    }

    /** LivingEntity.createWitherRose. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        EntityLivingBase victim = event.entityLiving;
        World world = victim.worldObj;
        if (world.isRemote || !(victim.func_94060_bK() instanceof EntityWither)) return;
        int x = MathHelper.floor_double(victim.posX);
        int y = MathHelper.floor_double(victim.posY);
        int z = MathHelper.floor_double(victim.posZ);
        if (world.getGameRules()
            .getGameRuleBooleanValue("mobGriefing") && world.isAirBlock(x, y, z)
            && NatureBlocks.witherRose.canBlockStay(world, x, y, z)) world.setBlock(x, y, z, NatureBlocks.witherRose);
        else victim.entityDropItem(new ItemStack(NatureBlocks.witherRose), 0);
    }
}
