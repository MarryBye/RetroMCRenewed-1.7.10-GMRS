package com.marrybye.retromcrenewed.modules.mobs.client.render;

import net.minecraft.client.model.ModelSkeleton;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityIronGolem;

import com.marrybye.retromcrenewed.modules.mobs.MobItems;
import com.marrybye.retromcrenewed.modules.mobs.client.model.ModelBogged;
import com.marrybye.retromcrenewed.modules.mobs.client.model.ModelFrostbite;
import com.marrybye.retromcrenewed.modules.mobs.client.model.ModelParched;
import com.marrybye.retromcrenewed.modules.mobs.client.model.ModelSkeletonClothes;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeCreeper;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeEnderman;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeSkeleton;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeSlime;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeSpider;
import com.marrybye.retromcrenewed.modules.mobs.entity.BiomeZombie;
import com.marrybye.retromcrenewed.modules.mobs.entity.EntityIceBall;

import cpw.mods.fml.client.registry.RenderingRegistry;

public final class BiomeMobRenderers {

    /** 26.4 {@code EntityTypes.HUSK} renders the husk a little larger than a zombie. */
    private static final float HUSK_SIZE = 1.0625F;

    private BiomeMobRenderers() {}

    private static void add(Class<? extends Entity> mob, Render render) {
        RenderingRegistry.registerEntityRenderingHandler(mob, render);
    }

    private static RenderBiomeBiped zombie(String name) {
        return new RenderBiomeBiped(new ModelZombie(), "zombie/" + name);
    }

    private static RenderBiomeBiped skeleton(String name) {
        return new RenderBiomeBiped(new ModelSkeleton(), "skeleton/" + name);
    }

    private static RenderBiomeBiped clothed(RenderBiomeBiped render, String name, float inflation) {
        return render.clothes(new ModelSkeletonClothes(inflation), "skeleton/" + name + "_overlay");
    }

    public static void register() {
        add(
            BiomeZombie.Husk.class,
            zombie("husk").size(HUSK_SIZE)
                .children("zombie/husk", null));
        add(BiomeZombie.Mired.class, zombie("mired").children("zombie/mired", null));
        add(
            BiomeZombie.Frostbite.class,
            new RenderBiomeBiped(new ModelFrostbite(0.0F), "zombie/frostbite")
                .clothes(new ModelFrostbite(0.25F), "zombie/frostbite_outer_layer")
                .children("zombie/frostbite", null)
                .bareChildren());
        add(
            BiomeZombie.Overgrown.class,
            zombie("overgrown").glow("zombie/overgrown_glow")
                .children("zombie/overgrown", "zombie/overgrown_glow"));
        add(
            BiomeZombie.Scorched.class,
            zombie("scorched").glow("zombie/scorched_glow")
                .children("zombie/scorched", "zombie/scorched_glow"));
        add(BiomeZombie.Corroded.class, zombie("corroded").children("zombie/corroded", null));

        add(BiomeSkeleton.Parched.class, new RenderBiomeBiped(new ModelParched(), "skeleton/parched"));
        add(
            BiomeSkeleton.Bogged.class,
            clothed(new RenderBiomeBiped(new ModelBogged(), "skeleton/bogged"), "bogged", 0.2F));
        add(BiomeSkeleton.Stray.class, clothed(skeleton("stray"), "stray", 0.25F));
        add(
            BiomeSkeleton.Sprouted.class,
            clothed(skeleton("sprouted"), "sprouted", 0.25F).clothesGlow("skeleton/sprouted_overlay_glow"));
        add(BiomeSkeleton.Charred.class, skeleton("charred").glow("skeleton/charred_glow"));
        add(BiomeSkeleton.Caustic.class, clothed(skeleton("caustic").glow("skeleton/caustic_glow"), "caustic", 0.25F));

        add(BiomeSpider.Dune.class, new RenderBiomeSpider("dune"));
        add(BiomeSpider.Marsh.class, new RenderBiomeSpider("marsh"));
        add(BiomeSpider.Frost.class, new RenderBiomeSpider("frost"));
        add(BiomeSpider.Moss.class, new RenderBiomeSpider("moss"));
        add(BiomeSpider.Ember.class, new RenderBiomeSpider("ember"));
        add(BiomeSpider.Acid.class, new RenderBiomeSpider("acid"));

        add(BiomeCreeper.Sand.class, new RenderBiomeCreeper("sand", false));
        add(BiomeCreeper.Bog.class, new RenderBiomeCreeper("bog", false));
        add(BiomeCreeper.Frozen.class, new RenderBiomeCreeper("frozen", false));
        add(BiomeCreeper.Blooming.class, new RenderBiomeCreeper("blooming", true));
        add(BiomeCreeper.Magma.class, new RenderBiomeCreeper("magma", true));
        add(BiomeCreeper.Sulfur.class, new RenderBiomeCreeper("sulfur", false));

        add(BiomeZombie.Entangled.class, zombie("entangled").children("zombie/entangled", null));
        add(BiomeZombie.Claybound.class, zombie("claybound").children("zombie/claybound", null));
        add(BiomeZombie.Petrified.class, zombie("petrified").children("zombie/petrified", null));
        add(BiomeSkeleton.Vinebound.class, clothed(skeleton("vinebound"), "vinebound", 0.25F));
        add(BiomeSkeleton.Drifter.class, clothed(skeleton("drifter"), "drifter", 0.25F));
        add(BiomeSkeleton.Calcified.class, skeleton("calcified"));
        add(BiomeSpider.Vine.class, new RenderBiomeSpider("vine"));
        add(BiomeSpider.Canyon.class, new RenderBiomeSpider("canyon"));
        add(BiomeSpider.Dripstone.class, new RenderBiomeSpider("dripstone"));
        add(BiomeCreeper.Vine.class, new RenderBiomeCreeper("vine", false));
        add(BiomeCreeper.Canyon.class, new RenderBiomeCreeper("canyon", false));
        add(BiomeCreeper.Dripstone.class, new RenderBiomeCreeper("dripstone", false));

        add(BiomeEnderman.Sand.class, new RenderBiomeEnderman("sand"));
        add(BiomeEnderman.Bog.class, new RenderBiomeEnderman("bog"));
        add(BiomeEnderman.Frozen.class, new RenderBiomeEnderman("frozen"));
        add(BiomeEnderman.Blooming.class, new RenderBiomeEnderman("blooming"));
        add(BiomeEnderman.Magma.class, new RenderBiomeEnderman("magma"));
        add(BiomeEnderman.Sulfur.class, new RenderBiomeEnderman("sulfur"));
        add(BiomeEnderman.Vine.class, new RenderBiomeEnderman("vine"));
        add(BiomeEnderman.Canyon.class, new RenderBiomeEnderman("canyon"));
        add(BiomeEnderman.Dripstone.class, new RenderBiomeEnderman("dripstone"));

        add(BiomeSlime.Sand.class, new RenderBiomeSlime("sand"));
        add(BiomeSlime.Mud.class, new RenderBiomeSlime("mud"));
        add(BiomeSlime.Ice.class, new RenderBiomeSlime("ice"));
        add(BiomeSlime.Moss.class, new RenderBiomeSlime("moss"));
        add(BiomeSlime.Ember.class, new RenderBiomeSlime("ember"));
        add(BiomeSlime.Sulfur.class, new RenderSulfurSlime());
        add(BiomeSlime.Vine.class, new RenderBiomeSlime("vine"));
        add(BiomeSlime.Clay.class, new RenderBiomeSlime("clay"));
        add(BiomeSlime.Dripstone.class, new RenderBiomeSlime("dripstone"));

        add(EntityIceBall.class, new RenderSnowball(MobItems.iceBall));
        add(EntityIronGolem.class, new RenderCrackedGolem());
    }
}
