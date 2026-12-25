package com.marrybye.retromcrenewed.modules.potions;

import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.potions.entity.EntityAreaEffectCloud;
import com.marrybye.retromcrenewed.modules.potions.entity.EntityLingeringPotion;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/** Newer effects and potions, lingering potions and the arrows that carry them. */
public class PotionsModule extends Module {

    private static PotionsModule instance;

    public PotionsModule() {
        super("potions");
        instance = this;
    }

    public static PotionsModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        PotionsConfig.FILE.load(event.getModConfigurationDirectory());
        ModernEffects.init();
        PotionItems.init();
        ModEntityRegistry.register(EntityLingeringPotion.class, "lingering_potion", 64, 10, true);
        ModEntityRegistry.register(EntityAreaEffectCloud.class, "area_effect_cloud", 160, 10, false);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        PotionItems.addRecipes();
        Brewing.init();
    }

    /** A particle of the breath of the dragon; only on the client. */
    public void showBreath(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {}
}
