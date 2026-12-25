package com.marrybye.retromcrenewed.modules.village.client.render.villager;

import net.minecraft.client.model.ModelZombieVillager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.village.VillagerProfession;
import com.marrybye.retromcrenewed.common.client.model.BabyHumanoidModel;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayers;
import com.marrybye.retromcrenewed.common.client.render.look.BabyEquipment;
import com.marrybye.retromcrenewed.common.client.render.look.MobLook;
import com.marrybye.retromcrenewed.common.client.render.look.MobLooks;
import com.marrybye.retromcrenewed.modules.village.trade.ZombieVillagers;

/** Zombie villagers in the clothes of their biome and profession. Other zombies keep the renderer they had. */
public class RenderZombieVillager extends RenderBiped implements MobLooks.Source {

    private static final ResourceLocation BODY = new ResourceLocation(
        "retromcrenewed",
        "textures/entity/zombie_villager/zombie_villager.png");

    private static final ResourceLocation BABY = new ResourceLocation(
        "retromcrenewed",
        "textures/entity/zombie_villager/zombie_villager_baby.png");

    private final Render zombieRenderer;
    private final ModelModernZombieVillager clothes = new ModelModernZombieVillager();
    private final TextureLayers<EntityZombie> layers = new TextureLayers<EntityZombie>()
        .add(
            TextureLayer
                .<EntityZombie>of(
                    zombie -> VillagerTextureResolver
                        .ofZombie(VillagerTextureResolver.getBiomeTexture(ZombieVillagers.getBiome(zombie))))
                .model(this.clothes)
                .prepare(
                    zombie -> this.clothes.setHatVisible(
                        VillagerTextureResolver
                            .isBiomeHatVisible(ZombieVillagers.getBiome(zombie), getProfession(zombie)))))
        .add(
            TextureLayer
                .<EntityZombie>of(
                    zombie -> VillagerTextureResolver
                        .ofZombie(VillagerTextureResolver.getProfessionTexture(getProfession(zombie))))
                .model(this.clothes)
                .prepare(zombie -> this.clothes.setHatVisible(true)))
        .add(
            TextureLayer
                .<EntityZombie>of(
                    zombie -> getProfession(zombie).isRealProfession() ? VillagerTextureResolver
                        .ofZombie(VillagerTextureResolver.getLevelTexture(ZombieVillagers.getLevel(zombie))) : null)
                .model(this.clothes));

    private final BabyHumanoidModel babyClothes = new BabyHumanoidModel("zombie_villager_baby");
    private final MobLook<EntityZombie> child = BabyEquipment.add(
        new MobLook<EntityZombie>(new BabyHumanoidModel("zombie_villager_baby"), zombie -> BABY).add(
            TextureLayer
                .<EntityZombie>of(
                    zombie -> VillagerTextureResolver
                        .ofZombie(VillagerTextureResolver.getBabyTexture(ZombieVillagers.getBiome(zombie))))
                .model(this.babyClothes)
                .prepare(
                    zombie -> this.babyClothes.setHeadVisible(
                        VillagerTextureResolver
                            .isBiomeHatVisible(ZombieVillagers.getBiome(zombie), VillagerProfession.NONE)))),
        "zombie_villager_baby");

    public RenderZombieVillager(Render zombieRenderer) {
        super(new ModelModernZombieVillager(), 0.5F);
        this.zombieRenderer = zombieRenderer;
    }

    @Override
    public MobLook<?> getLook(EntityLivingBase entity) {
        return entity.isChild() && BabyEquipment.canShow(entity) ? this.child : null;
    }

    /** Children wear no work clothes. */
    private static VillagerProfession getProfession(EntityZombie zombie) {
        return zombie.isChild() ? VillagerProfession.NONE : ZombieVillagers.getProfession(zombie);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        if (((EntityZombie) entity).isVillager()) super.doRender(entity, x, y, z, yaw, partialTicks);
        else this.zombieRenderer.doRender(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected void func_82421_b() {
        this.field_82423_g = new ModelZombieVillager(1.0F, 0.0F, true);
        this.field_82425_h = new ModelZombieVillager(0.5F, 0.0F, true);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityLiving entity) {
        return BODY;
    }

    @Override
    protected void renderModel(EntityLivingBase entity, float limbSwing, float limbAmount, float age, float headYaw,
        float headPitch, float scale) {
        super.renderModel(entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
        this.layers
            .render(this.mainModel, (EntityZombie) entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
    }

    /** Shakes while it is being cured, as in {@code RenderZombie}. */
    @Override
    protected void rotateCorpse(EntityLivingBase entity, float age, float yaw, float partialTicks) {
        if (((EntityZombie) entity).isConverting()) {
            yaw += (float) (Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.25D);
        }
        super.rotateCorpse(entity, age, yaw, partialTicks);
    }
}
