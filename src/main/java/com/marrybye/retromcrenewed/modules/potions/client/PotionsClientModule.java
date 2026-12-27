package com.marrybye.retromcrenewed.modules.potions.client;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.client.particle.ParticleSpriteBatch;
import com.marrybye.retromcrenewed.common.client.render.GlowRenderer;
import com.marrybye.retromcrenewed.common.client.render.RenderNothing;
import com.marrybye.retromcrenewed.common.ui.config.MbUiRegistry;
import com.marrybye.retromcrenewed.common.ui.config.OptionGroup;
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
        MbUiRegistry.register(OptionGroup.EQUIPMENT, new OptionScreen(PotionsConfig.FILE, UiIcons.TUNE));
        GlowRenderer.INSTANCE.init();
        RenderingRegistry.registerEntityRenderingHandler(EntityLingeringPotion.class, new RenderLingeringPotion());
        // The cloud is nothing but its particles.
        RenderingRegistry.registerEntityRenderingHandler(EntityAreaEffectCloud.class, new RenderNothing());
    }

    @Override
    public void showBreath(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
        if (!ParticleSpriteBatch.isHidden(world))
            ParticleSpriteBatch.add(new DragonBreathParticle(world, x, y, z, motionX, motionY, motionZ));
    }
}
