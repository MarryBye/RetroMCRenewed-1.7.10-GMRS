package com.marrybye.retromcrenewed.modules.end.dragon;

import java.util.List;

import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.WorldServer;

/** How four crystals bring the dragon back, DragonRespawnAnimation of 26.4. The order is saved. */
enum DragonRespawnStage {

    START {

        @Override
        void tick(WorldServer world, DragonFight fight, List<EntityEnderCrystal> crystals, int time) {
            aim(crystals, getSky());
            fight.setStage(PREPARING_TO_SUMMON_PILLARS);
        }
    },
    PREPARING_TO_SUMMON_PILLARS {

        @Override
        void tick(WorldServer world, DragonFight fight, List<EntityEnderCrystal> crystals, int time) {
            if (time >= 100) fight.setStage(SUMMONING_PILLARS);
            else if (time == 0 || time >= 50 && time <= 52 || time >= 95) DragonFight.growl(world);
        }
    },
    SUMMONING_PILLARS {

        @Override
        void tick(WorldServer world, DragonFight fight, List<EntityEnderCrystal> crystals, int time) {
            boolean start = time % PILLAR_TIME == 0;
            if (!start && time % PILLAR_TIME != PILLAR_TIME - 1) return;
            List<EndSpikes.Spike> spikes = EndSpikes.get(world);
            int index = time / PILLAR_TIME;
            if (index >= spikes.size()) {
                if (start) fight.setStage(SUMMONING_DRAGON);
                return;
            }
            EndSpikes.Spike spike = spikes.get(index);
            if (start) aim(crystals, new ChunkCoordinates(spike.x, spike.height + 1, spike.z));
            else renew(world, spike);
        }
    },
    SUMMONING_DRAGON {

        @Override
        void tick(WorldServer world, DragonFight fight, List<EntityEnderCrystal> crystals, int time) {
            if (time >= 100) {
                fight.setStage(null);
                fight.releaseCrystals();
                aim(crystals, null);
                for (EntityEnderCrystal crystal : crystals) {
                    world.createExplosion(crystal, crystal.posX, crystal.posY, crystal.posZ, 6, false);
                    crystal.setDead();
                }
            } else if (time == 0) aim(crystals, getSky());
            else if (time < 5 || time >= 80) DragonFight.growl(world);
        }
    };

    private static final int PILLAR_TIME = 40;
    private static final int CLEARED = 10;

    abstract void tick(WorldServer world, DragonFight fight, List<EntityEnderCrystal> crystals, int time);

    private static ChunkCoordinates getSky() {
        return new ChunkCoordinates(0, DragonFight.SPAWN_HEIGHT, 0);
    }

    private static void aim(List<EntityEnderCrystal> crystals, ChunkCoordinates target) {
        for (EntityEnderCrystal crystal : crystals) ((IModernCrystal) crystal).setBeamTarget(target);
    }

    private static void renew(WorldServer world, EndSpikes.Spike spike) {
        for (int x = spike.x - CLEARED; x <= spike.x + CLEARED; x++) {
            for (int y = spike.height - CLEARED; y <= spike.height + CLEARED; y++) {
                for (int z = spike.z - CLEARED; z <= spike.z + CLEARED; z++) {
                    if (!world.isAirBlock(x, y, z)) world.setBlockToAir(x, y, z);
                }
            }
        }
        world.createExplosion(null, spike.x + 0.5D, spike.height, spike.z + 0.5D, 5, true);
        EndSpikes.place(world, spike, true, getSky());
    }
}
