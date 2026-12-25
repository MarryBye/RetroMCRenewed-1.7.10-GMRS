package com.marrybye.retromcrenewed.modules.mobs.client.render;

import java.util.function.Function;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.common.client.model.PartModel;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.look.MobLook;
import com.marrybye.retromcrenewed.common.client.render.look.MobLooks;
import com.marrybye.retromcrenewed.modules.mobs.client.model.EquineModel;

/** Horses, donkeys, mules and the undead horses of 26.4 with their markings, armour, chests and saddles. */
final class HorseLooks {

    private static final String[] COLORS = { "white", "creamy", "chestnut", "brown", "black", "gray", "darkbrown" };
    private static final String[] MARKINGS = { null, "white", "whitefield", "whitedots", "blackdots" };
    /** By the number that a horse tells about its armour, those of the {@code materials} module come last. */
    private static final String[] ARMOR = { null, "iron", "gold", "diamond", "copper", "netherite" };
    private static final String[] KINDS = { null, "donkey", "mule", "horse_zombie", "horse_skeleton" };
    private static final String[] MODELS = { "horse", "donkey", "mule", "zombie_horse", "skeleton_horse" };
    private static final ResourceLocation VANILLA = new ResourceLocation("textures/entity/horse/horse_brown.png");

    private HorseLooks() {}

    static Function<EntityLivingBase, MobLook<?>> create() {
        MobLook<?>[] grown = new MobLook<?>[KINDS.length];
        MobLook<?>[] foals = new MobLook<?>[KINDS.length];
        for (int kind = 0; kind < KINDS.length; kind++) {
            boolean donkey = kind == 1 || kind == 2;
            grown[kind] = look(new EquineModel(MODELS[kind]), kind, "").add(
                TextureLayer.<EntityHorse>of(pickArmor())
                    .model(new EquineModel(kind > 2 ? "undead_horse_armor" : "horse_armor"))
                    .when(horse -> !donkey))
                .add(
                    TextureLayer.<EntityHorse>of(AnimalLooks.texture("equipment/" + MODELS[kind] + "_saddle/saddle"))
                        .model(new EquineModel(MODELS[kind] + "_saddle"))
                        .when(EntityHorse::isHorseSaddled));
            PartModel foal = donkey ? new EquineModel.DonkeyFoal("donkey_baby") : new EquineModel.Foal("horse_baby");
            foals[kind] = look(foal, kind, "_baby");
        }
        return entity -> {
            if (entity.getClass() != EntityHorse.class || !MobLooks.isOriginal(VANILLA)) return null;
            int kind = ((EntityHorse) entity).getHorseType();
            if (kind < 0 || kind >= KINDS.length) return null;
            return entity.isChild() ? foals[kind] : grown[kind];
        };
    }

    private static MobLook<EntityHorse> look(PartModel model, int kind, String age) {
        if (kind != 0) {
            ResourceLocation texture = AnimalLooks.texture("horse/" + KINDS[kind] + age);
            return new MobLook<>(model, horse -> texture);
        }
        ResourceLocation[] colors = textures("horse/horse_", COLORS, age);
        ResourceLocation[] markings = textures("horse/horse_markings_", MARKINGS, age);
        return new MobLook<EntityHorse>(model, horse -> colors[(horse.getHorseVariant() & 255) % colors.length]).add(
            TextureLayer.<EntityHorse>of(horse -> markings[(horse.getHorseVariant() >> 8 & 255) % markings.length])
                .blended());
    }

    private static Function<EntityHorse, ResourceLocation> pickArmor() {
        ResourceLocation[] armor = textures("equipment/horse_body/", ARMOR, "");
        return horse -> horse.func_110241_cb() < armor.length ? armor[horse.func_110241_cb()] : null;
    }

    private static ResourceLocation[] textures(String prefix, String[] names, String suffix) {
        ResourceLocation[] textures = new ResourceLocation[names.length];
        for (int i = 0; i < names.length; i++) {
            if (names[i] != null) textures[i] = AnimalLooks.texture(prefix + names[i] + suffix);
        }
        return textures;
    }
}
