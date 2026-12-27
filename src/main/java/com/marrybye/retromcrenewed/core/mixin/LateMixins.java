package com.marrybye.retromcrenewed.core.mixin;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

import cpw.mods.fml.relauncher.FMLLaunchHandler;

/** Mixins into other mods, below {@code mixins.late}. A new mixin has to be added here. */
@LateMixin
public final class LateMixins implements ILateMixinLoader {

    private static final List<MixinSet> SETS = Arrays.asList(
        new MixinSet("movement.client", "MixinHatHelper").clientOnly()
            .with("Hats"),
        new MixinSet("combat", "MixinAbilityHelper MixinCleaver MixinWeapon").with("TConstruct"),
        new MixinSet("tweaks", "MixinBopLeavesDecay").with("BiomesOPlenty"),
        new MixinSet("weather", "MixinThaumcraftBiomes MixinThaumcraftHilltop").with("Thaumcraft"),
        new MixinSet("weather.client", "MixinBopPlantColor").clientOnly()
            .with("BiomesOPlenty"),
        // Salis Arcana lets Angelica draw the text of the Thaumonomicon.
        new MixinSet("text.client", "TCFontRendererMixin").clientOnly()
            .with("Thaumcraft")
            .without("salisarcana"),
        new MixinSet("text.client", "SmallFontRendererMixin").clientOnly()
            .with("Mantle"));

    @Override
    public String getMixinConfig() {
        return "mixins.retromcrenewed.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        return MixinSet.select(
            SETS,
            FMLLaunchHandler.side()
                .isClient(),
            loadedMods);
    }

    /** Every mixin, whatever its condition. */
    static List<String> all() {
        return MixinSet.all(SETS);
    }
}
