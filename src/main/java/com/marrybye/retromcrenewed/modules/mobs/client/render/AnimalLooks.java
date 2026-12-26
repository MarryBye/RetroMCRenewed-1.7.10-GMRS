package com.marrybye.retromcrenewed.modules.mobs.client.render;

import java.util.function.ToIntFunction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderBat;
import net.minecraft.client.renderer.entity.RenderChicken;
import net.minecraft.client.renderer.entity.RenderCow;
import net.minecraft.client.renderer.entity.RenderHorse;
import net.minecraft.client.renderer.entity.RenderMooshroom;
import net.minecraft.client.renderer.entity.RenderOcelot;
import net.minecraft.client.renderer.entity.RenderPig;
import net.minecraft.client.renderer.entity.RenderSheep;
import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.client.renderer.entity.RenderZombie;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.marrybye.retromcrenewed.common.client.model.BabyHumanoidModel;
import com.marrybye.retromcrenewed.common.client.model.PartModel;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.look.BabyEquipment;
import com.marrybye.retromcrenewed.common.client.render.look.MobLook;
import com.marrybye.retromcrenewed.common.client.render.look.MobLooks;
import com.marrybye.retromcrenewed.modules.mobs.MobsConfig;
import com.marrybye.retromcrenewed.modules.mobs.client.model.BabyFelineModel;
import com.marrybye.retromcrenewed.modules.mobs.client.model.BabyWolfModel;
import com.marrybye.retromcrenewed.modules.mobs.client.model.BatModel;
import com.marrybye.retromcrenewed.modules.mobs.client.model.ChickenModel;
import com.marrybye.retromcrenewed.modules.mobs.client.model.QuadrupedModel;
import com.marrybye.retromcrenewed.modules.mobs.client.model.SheepModel;
import com.marrybye.retromcrenewed.modules.mobs.entity.EntityLooks;

/**
 * The animals of 1.7.10 with the models of 26.4. Those that are the same in both versions, such as grown wolves and
 * cats, are
 * not here and keep the model of 1.7.10.
 */
public final class AnimalLooks {

    private static final int COLD = 2;
    private static final int WARM = 4;
    private static final String FOLDER = "retromcrenewed:textures/entity/";

    private AnimalLooks() {}

    public static void register() {
        MobLooks.init(() -> MobsConfig.modernModels);
        cows();
        mooshrooms();
        pigs();
        chickens();
        sheep();
        wolves();
        cats();
        bats();
        zombies();
        MobLooks.add(RenderHorse.class, HorseLooks.create());
    }

    static ResourceLocation texture(String name) {
        return new ResourceLocation(FOLDER + name + ".png");
    }

    /** The texture of every look of {@link EntityLooks}, the first one is that of 26.4 itself. */
    private static ResourceLocation[] textures(String name, String suffix, int looks) {
        ResourceLocation[] textures = new ResourceLocation[looks];
        for (int i = 0; i < looks; i++) {
            textures[i] = texture(name + (i == 0 ? "" : "_" + EntityLooks.NAMES[i]) + suffix);
        }
        return textures;
    }

    private static int look(EntityLivingBase entity) {
        return MobsConfig.climateAnimals ? EntityTextures.look(entity) : 0;
    }

    private static ResourceLocation pick(ResourceLocation[] textures, EntityLivingBase entity) {
        int look = look(entity);
        return textures[look < textures.length ? look : 0];
    }

    private static <E extends EntityLivingBase> MobLook<E> climates(PartModel model, String name, String suffix) {
        ResourceLocation[] textures = textures(name, suffix, EntityLooks.CLIMATES);
        return new MobLook<>(model, entity -> pick(textures, entity));
    }

    private static void cows() {
        ResourceLocation vanilla = new ResourceLocation("textures/entity/cow/cow.png");
        MobLook<EntityCow> calf = climates(new QuadrupedModel("cow_baby"), "cow/cow", "_baby");
        MobLook<EntityCow> temperate = climates(new QuadrupedModel("cow"), "cow/cow", "_full");
        MobLook<EntityCow> cold = climates(new QuadrupedModel("cold_cow"), "cow/cow", "_full");
        MobLook<EntityCow> warm = climates(new QuadrupedModel("warm_cow"), "cow/cow", "_full");
        MobLooks.add(RenderCow.class, entity -> {
            if (entity.getClass() != EntityCow.class || !MobLooks.isOriginal(vanilla)) return null;
            if (entity.isChild()) return calf;
            int look = look(entity);
            return look < COLD ? temperate : look < WARM ? cold : warm;
        });
    }

    private static void mooshrooms() {
        ResourceLocation vanilla = new ResourceLocation("textures/entity/cow/mooshroom.png");
        ResourceLocation red = texture("cow/mooshroom_red");
        ResourceLocation small = texture("cow/mooshroom_red_baby");
        MobLook<EntityMooshroom> calf = new MobLook<>(new QuadrupedModel("cow_baby"), entity -> small);
        QuadrupedModel model = new QuadrupedModel("cow");
        MobLook<EntityMooshroom> grown = new MobLook<EntityMooshroom>(model, entity -> red)
            .equipment(entity -> renderMushrooms(entity, model));
        MobLooks.add(RenderMooshroom.class, entity -> {
            if (entity.getClass() != EntityMooshroom.class || !MobLooks.isOriginal(vanilla)) return null;
            return entity.isChild() ? calf : grown;
        });
    }

    /** {@code MushroomCowMushroomLayer}. */
    private static void renderMushrooms(EntityMooshroom cow, QuadrupedModel model) {
        if (cow.isInvisible()) return;
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.2F, -0.35F, 0.5F);
        renderMushroom(-48.0F);
        GL11.glRotatef(42.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.1F, 0.0F, -0.6F);
        renderMushroom(-48.0F);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        model.head.postRender(0.0625F);
        GL11.glTranslatef(0.0F, -0.7F, -0.2F);
        renderMushroom(-78.0F);
        GL11.glPopMatrix();
        GL11.glDisable(GL11.GL_CULL_FACE);
    }

    private static void renderMushroom(float angle) {
        GL11.glPushMatrix();
        GL11.glRotatef(angle, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        RenderBlocks.getInstance()
            .renderBlockAsItem(Blocks.red_mushroom, 0, 1.0F);
        GL11.glPopMatrix();
    }

    /** Only the pig of cold places has another shape. */
    private static void pigs() {
        ResourceLocation vanilla = new ResourceLocation("textures/entity/pig/pig.png");
        ResourceLocation saddle = texture("equipment/pig_saddle/saddle");
        MobLook<EntityPig> piglet = climates(new QuadrupedModel("pig_baby"), "pig/pig", "_baby");
        MobLook<EntityPig> cold = AnimalLooks.<EntityPig>climates(new QuadrupedModel("cold_pig"), "pig/pig", "_full")
            .add(
                TextureLayer.<EntityPig>of(saddle)
                    .model(new QuadrupedModel("pig_saddle"))
                    .when(EntityPig::getSaddled));
        MobLooks.add(RenderPig.class, entity -> {
            if (entity.getClass() != EntityPig.class || !MobLooks.isOriginal(vanilla)) return null;
            int look = look(entity);
            return entity.isChild() ? piglet : look >= COLD && look < WARM ? cold : null;
        });
    }

    private static void chickens() {
        ResourceLocation vanilla = new ResourceLocation("textures/entity/chicken.png");
        MobLook<EntityChicken> chick = climates(new ChickenModel("chicken_baby"), "chicken/chicken", "_baby");
        MobLook<EntityChicken> cold = climates(new ChickenModel("cold_chicken"), "chicken/chicken", "_full");
        MobLooks.add(RenderChicken.class, entity -> {
            if (entity.getClass() != EntityChicken.class || !MobLooks.isOriginal(vanilla)) return null;
            int look = look(entity);
            return entity.isChild() ? chick : look >= COLD && look < WARM ? cold : null;
        });
    }

    /** 26.4 shows the colour of the wool on the shorn skin too. */
    private static void sheep() {
        ResourceLocation vanilla = new ResourceLocation("textures/entity/sheep/sheep.png");
        ResourceLocation wool = new ResourceLocation("textures/entity/sheep/sheep_fur.png");
        ToIntFunction<EntitySheep> color = AnimalLooks::getWoolColor;
        // The wool of lambs has the shape of the lamb. A second model of it flickers through the first.
        MobLook<EntitySheep> lamb = AnimalLooks
            .<EntitySheep>climates(new SheepModel("sheep_baby"), "sheep/sheep", "_baby")
            .add(
                TextureLayer.<EntitySheep>of(texture("sheep/sheep_wool_baby"))
                    .when(sheep -> !sheep.getSheared())
                    .tint(color));
        ResourceLocation[] skins = textures("sheep/sheep", "", EntityLooks.CLIMATES);
        MobLook<EntitySheep> grown = new MobLook<EntitySheep>(
            new SheepModel("sheep"),
            sheep -> look(sheep) == 0 ? vanilla : pick(skins, sheep))
                .add(
                    TextureLayer.<EntitySheep>of(texture("sheep/sheep_wool_undercoat"))
                        .when(sheep -> isJeb(sheep) || sheep.getFleeceColor() != 0)
                        .tint(color))
                .add(
                    TextureLayer.<EntitySheep>of(wool)
                        .model(new SheepModel("sheep_wool"))
                        .when(sheep -> !sheep.getSheared())
                        .tint(color));
        MobLooks.add(RenderSheep.class, entity -> {
            if (entity.getClass() != EntitySheep.class || !MobLooks.isOriginal(vanilla) || !MobLooks.isOriginal(wool))
                return null;
            return entity.isChild() ? lamb : grown;
        });
    }

    private static boolean isJeb(EntitySheep sheep) {
        return sheep.hasCustomNameTag() && "jeb_".equals(sheep.getCustomNameTag());
    }

    /** As {@code RenderSheep}, also for the sheep with the name that changes its colours. */
    private static int getWoolColor(EntitySheep sheep) {
        float[][] colors = EntitySheep.fleeceColorTable;
        if (!isJeb(sheep)) return pack(colors[sheep.getFleeceColor()], colors[0], 0.0F);
        int step = sheep.ticksExisted / 25 + sheep.getEntityId();
        return pack(colors[step % colors.length], colors[(step + 1) % colors.length], sheep.ticksExisted % 25 / 25.0F);
    }

    private static int pack(float[] from, float[] to, float part) {
        int color = 0;
        for (int i = 0; i < 3; i++) color = color << 8 | (int) ((from[i] + (to[i] - from[i]) * part) * 255.0F);
        return color;
    }

    private static void wolves() {
        ResourceLocation vanilla = new ResourceLocation("textures/entity/wolf/wolf.png");
        ResourceLocation[] wild = textures("wolf/wolf", "_baby", EntityLooks.CLIMATES);
        ResourceLocation[] tame = textures("wolf/wolf", "_tame_baby", EntityLooks.CLIMATES);
        ResourceLocation[] angry = textures("wolf/wolf", "_angry_baby", EntityLooks.CLIMATES);
        MobLook<EntityWolf> pup = new MobLook<EntityWolf>(
            new BabyWolfModel("wolf_baby"),
            wolf -> pick(wolf.isTamed() ? tame : wolf.isAngry() ? angry : wild, wolf))
                .brightness(wolf -> wolf.getWolfShaking() ? wolf.getShadingWhileShaking(1.0F) : 1.0F)
                .add(
                    TextureLayer.<EntityWolf>of(texture("wolf/wolf_collar_baby"))
                        .when(EntityWolf::isTamed)
                        .tint(wolf -> pack(EntitySheep.fleeceColorTable[wolf.getCollarColor()], new float[3], 0.0F)));
        MobLooks.add(
            RenderWolf.class,
            entity -> entity.getClass() == EntityWolf.class && entity.isChild() && MobLooks.isOriginal(vanilla) ? pup
                : null);
    }

    private static void cats() {
        ResourceLocation vanilla = new ResourceLocation("textures/entity/cat/ocelot.png");
        ResourceLocation wild = texture("cat/ocelot_baby");
        ResourceLocation[] skins = { wild, texture("cat/cat_black_baby"), texture("cat/cat_red_baby"),
            texture("cat/cat_siamese_baby") };
        MobLook<EntityOcelot> kitten = new MobLook<>(
            new BabyFelineModel("ocelot_baby"),
            cat -> cat.getTameSkin() < skins.length ? skins[cat.getTameSkin()] : wild);
        MobLooks.add(
            RenderOcelot.class,
            entity -> entity.getClass() == EntityOcelot.class && entity.isChild() && MobLooks.isOriginal(vanilla)
                ? kitten
                : null);
    }

    private static void bats() {
        ResourceLocation vanilla = new ResourceLocation("textures/entity/bat.png");
        ResourceLocation[] textures = textures("bat/bat", "_full", EntityLooks.NAMES.length);
        MobLook<EntityBat> bat = new MobLook<>(new BatModel(), entity -> pick(textures, entity));
        MobLooks.add(
            RenderBat.class,
            entity -> entity.getClass() == EntityBat.class && MobLooks.isOriginal(vanilla) ? bat : null);
    }

    /** Children only: a grown zombie is the same. Those of the villagers are drawn by the {@code village} module. */
    private static void zombies() {
        ResourceLocation vanilla = new ResourceLocation("textures/entity/zombie/zombie.png");
        ResourceLocation texture = texture("zombie/zombie_baby");
        MobLook<EntityZombie> child = BabyEquipment
            .add(new MobLook<EntityZombie>(new BabyHumanoidModel("zombie_baby"), zombie -> texture), "zombie_baby");
        MobLooks.add(
            RenderZombie.class,
            entity -> entity.getClass() == EntityZombie.class && entity.isChild()
                && !((EntityZombie) entity).isVillager()
                && MobLooks.isOriginal(vanilla)
                && BabyEquipment.canShow(entity) ? child : null);
    }
}
