package com.marrybye.retromcrenewed.modules.mobs;

import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeCreeper;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeEnderman;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeSkeleton;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeSlime;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeSpider;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeZombie;
import com.marrybye.retromcrenewed.modules.mobs.entity.EntityIceBall;

/** The entities of the climate mobs. */
final class MobEntities {

    private MobEntities() {}

    static void register() {
        ModEntityRegistry.register(EntityIceBall.class, "ice_ball", 64, 10, true);
        // The sulfur slime keeps the name of the sulfur cube, which it replaced.
        ModEntityRegistry.registerMob(BiomeSlime.Sulfur.class, "sulfur_cube");
        ModEntityRegistry.registerMob(BiomeZombie.Husk.class, "husk");
        ModEntityRegistry.registerMob(BiomeZombie.Mired.class, "mired");
        ModEntityRegistry.registerMob(BiomeZombie.Frostbite.class, "frostbite");
        ModEntityRegistry.registerMob(BiomeZombie.Overgrown.class, "overgrown");
        ModEntityRegistry.registerMob(BiomeZombie.Scorched.class, "scorched");
        ModEntityRegistry.registerMob(BiomeZombie.Corroded.class, "corroded");
        ModEntityRegistry.registerMob(BiomeSkeleton.Parched.class, "parched");
        ModEntityRegistry.registerMob(BiomeSkeleton.Bogged.class, "bogged");
        ModEntityRegistry.registerMob(BiomeSkeleton.Stray.class, "stray");
        ModEntityRegistry.registerMob(BiomeSkeleton.Sprouted.class, "sprouted");
        ModEntityRegistry.registerMob(BiomeSkeleton.Charred.class, "charred");
        ModEntityRegistry.registerMob(BiomeSkeleton.Caustic.class, "caustic");
        ModEntityRegistry.registerMob(BiomeSpider.Dune.class, "dune_spider");
        ModEntityRegistry.registerMob(BiomeSpider.Marsh.class, "marsh_spider");
        ModEntityRegistry.registerMob(BiomeSpider.Frost.class, "frost_spider");
        ModEntityRegistry.registerMob(BiomeSpider.Moss.class, "moss_spider");
        ModEntityRegistry.registerMob(BiomeSpider.Ember.class, "ember_spider");
        ModEntityRegistry.registerMob(BiomeSpider.Acid.class, "acid_spider");
        ModEntityRegistry.registerMob(BiomeCreeper.Sand.class, "sand_creeper");
        ModEntityRegistry.registerMob(BiomeCreeper.Bog.class, "bog_creeper");
        ModEntityRegistry.registerMob(BiomeCreeper.Frozen.class, "frozen_creeper");
        ModEntityRegistry.registerMob(BiomeCreeper.Blooming.class, "blooming_creeper");
        ModEntityRegistry.registerMob(BiomeCreeper.Magma.class, "magma_creeper");
        ModEntityRegistry.registerMob(BiomeCreeper.Sulfur.class, "sulfur_creeper");
        ModEntityRegistry.registerMob(BiomeZombie.Entangled.class, "entangled");
        ModEntityRegistry.registerMob(BiomeZombie.Claybound.class, "claybound");
        ModEntityRegistry.registerMob(BiomeZombie.Petrified.class, "petrified");
        ModEntityRegistry.registerMob(BiomeSkeleton.Vinebound.class, "vinebound");
        ModEntityRegistry.registerMob(BiomeSkeleton.Drifter.class, "drifter");
        ModEntityRegistry.registerMob(BiomeSkeleton.Calcified.class, "calcified");
        ModEntityRegistry.registerMob(BiomeSpider.Vine.class, "vine_spider");
        ModEntityRegistry.registerMob(BiomeSpider.Canyon.class, "canyon_spider");
        ModEntityRegistry.registerMob(BiomeSpider.Dripstone.class, "dripstone_spider");
        ModEntityRegistry.registerMob(BiomeCreeper.Vine.class, "vine_creeper");
        ModEntityRegistry.registerMob(BiomeCreeper.Canyon.class, "canyon_creeper");
        ModEntityRegistry.registerMob(BiomeCreeper.Dripstone.class, "dripstone_creeper");
        ModEntityRegistry.registerMob(BiomeEnderman.Sand.class, "sand_enderman");
        ModEntityRegistry.registerMob(BiomeEnderman.Bog.class, "bog_enderman");
        ModEntityRegistry.registerMob(BiomeEnderman.Frozen.class, "frozen_enderman");
        ModEntityRegistry.registerMob(BiomeEnderman.Blooming.class, "blooming_enderman");
        ModEntityRegistry.registerMob(BiomeEnderman.Magma.class, "magma_enderman");
        ModEntityRegistry.registerMob(BiomeEnderman.Sulfur.class, "sulfur_enderman");
        ModEntityRegistry.registerMob(BiomeEnderman.Vine.class, "vine_enderman");
        ModEntityRegistry.registerMob(BiomeEnderman.Canyon.class, "canyon_enderman");
        ModEntityRegistry.registerMob(BiomeEnderman.Dripstone.class, "dripstone_enderman");
        ModEntityRegistry.registerMob(BiomeSlime.Sand.class, "sand_slime");
        ModEntityRegistry.registerMob(BiomeSlime.Mud.class, "mud_slime");
        ModEntityRegistry.registerMob(BiomeSlime.Ice.class, "ice_slime");
        ModEntityRegistry.registerMob(BiomeSlime.Moss.class, "moss_slime");
        ModEntityRegistry.registerMob(BiomeSlime.Ember.class, "ember_slime");
        ModEntityRegistry.registerMob(BiomeSlime.Vine.class, "vine_slime");
        ModEntityRegistry.registerMob(BiomeSlime.Clay.class, "clay_slime");
        ModEntityRegistry.registerMob(BiomeSlime.Dripstone.class, "dripstone_slime");
    }
}
