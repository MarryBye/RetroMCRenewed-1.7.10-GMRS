package com.marrybye.retromcrenewed.modules.village.client.render.villager;

import java.util.function.Function;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderVillager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.api.village.VillagerBiomeType;
import com.marrybye.retromcrenewed.api.village.VillagerProfession;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayer;
import com.marrybye.retromcrenewed.common.client.render.layer.TextureLayers;
import com.marrybye.retromcrenewed.modules.village.VillageConfig;
import com.marrybye.retromcrenewed.modules.village.trade.VillagerTradeManager;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Layered modern villager renderer: base body, biome outfit, profession outfit and level badge on the belt. Children
 * use the adult model and textures at half size, as every version before the 26.x baby models did. Villagers
 * of other mods and unmanaged ones are drawn by the renderer that was registered before this one.
 */
@SideOnly(Side.CLIENT)
public class RenderModernVillager extends RenderVillager {

    private final Render previousRenderer;
    private final ModelVillagerOutfit outfitModel = new ModelVillagerOutfit();
    private final TextureLayers<EntityVillager> layers = new TextureLayers<EntityVillager>()
        .add(
            outfit(villager -> VillagerTextureResolver.getBiomeTexture(getBiome(villager))).prepare(
                villager -> this.outfitModel.setHatVisible(
                    VillagerTextureResolver.isBiomeHatVisible(getBiome(villager), getProfession(villager)))))
        .add(
            outfit(
                villager -> getProfession(villager) == VillagerProfession.NONE ? null
                    : VillagerTextureResolver.getProfessionTexture(getProfession(villager))))
        .add(
            outfit(
                villager -> getProfession(villager).isRealProfession() ? VillagerTextureResolver.getLevelTexture(
                    VillagerTradeManager.getData(villager)
                        .getLevel())
                    : null));

    public RenderModernVillager(Render previousRenderer) {
        super();
        this.previousRenderer = previousRenderer;
    }

    private static boolean usesModernRenderer(EntityVillager villager) {
        if (!VillageConfig.enableModernVillagerSkins || villager == null) {
            return false;
        }
        return VillagerTradeManager.isCustomizableVillager(villager)
            && (villager.isChild() || !VillagerTradeManager.getData(villager)
                .getProfession()
                .hasLegacyLook());
    }

    @Override
    public void doRender(EntityVillager villager, double x, double y, double z, float yaw, float partialTicks) {
        if (!usesModernRenderer(villager)) {
            if (this.previousRenderer != null && this.previousRenderer != this) {
                this.previousRenderer.doRender(villager, x, y, z, yaw, partialTicks);
                return;
            }
            super.doRender(villager, x, y, z, yaw, partialTicks);
            return;
        }
        super.doRender(villager, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityVillager villager) {
        if (usesModernRenderer(villager)) {
            return VillagerTextureResolver.getBaseTexture();
        }
        return super.getEntityTexture(villager);
    }

    @Override
    protected void renderModel(EntityLivingBase entity, float limbSwing, float limbAmount, float age, float headYaw,
        float headPitch, float scale) {
        super.renderModel(entity, limbSwing, limbAmount, age, headYaw, headPitch, scale);
        EntityVillager villager = (EntityVillager) entity;
        if (!usesModernRenderer(villager)) return;
        this.layers.render(this.mainModel, villager, limbSwing, limbAmount, age, headYaw, headPitch, scale);
    }

    private TextureLayer<EntityVillager> outfit(Function<EntityVillager, ResourceLocation> texture) {
        return TextureLayer.of(texture)
            .model(this.outfitModel)
            .prepare(villager -> this.outfitModel.setHatVisible(true));
    }

    private static VillagerBiomeType getBiome(EntityVillager villager) {
        return VillagerTradeManager.getData(villager)
            .getBiomeType();
    }

    /** Children wear no work clothes. */
    private static VillagerProfession getProfession(EntityVillager villager) {
        return villager.isChild() ? VillagerProfession.NONE
            : VillagerTradeManager.getData(villager)
                .getProfession();
    }
}
