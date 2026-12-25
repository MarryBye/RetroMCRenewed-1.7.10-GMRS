package com.marrybye.retromcrenewed.modules.potions.client;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.marrybye.retromcrenewed.common.client.render.GlowRenderer;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionScreen;
import com.marrybye.retromcrenewed.common.ui.widget.UiIcons;
import com.marrybye.retromcrenewed.modules.potions.PotionsConfig;
import com.marrybye.retromcrenewed.modules.potions.PotionsModule;
import com.marrybye.retromcrenewed.modules.potions.entity.EntityAreaEffectCloud;
import com.marrybye.retromcrenewed.modules.potions.entity.EntityLingeringPotion;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class PotionsClientModule extends PotionsModule {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MbUiRegistry.register(new OptionScreen(PotionsConfig.FILE, UiIcons.TUNE));
        GlowRenderer.INSTANCE.init();
        RenderingRegistry.registerEntityRenderingHandler(EntityLingeringPotion.class, new RenderLingeringPotion());
        RenderingRegistry.registerEntityRenderingHandler(EntityAreaEffectCloud.class, new RenderNothing());
    }

    /** The cloud is nothing but its particles. */
    private static final class RenderNothing extends Render {

        @Override
        public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {}

        @Override
        protected ResourceLocation getEntityTexture(Entity entity) {
            return null;
        }
    }
}
