package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.List;

import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.MobHome;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.MobSample;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Numbers;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Places;

/** One kind of place where a mob appears. */
public final class MobSpawnEmiRecipe extends InfoEmiRecipe {

    private static final int LEFT = MobPicture.WIDTH + 4;
    private static final int TOP = 11;

    private final MobSample sample;
    private final String name;
    private final MobHome home;

    public MobSpawnEmiRecipe(EmiRecipeCategory category, ResourceLocation id, MobSample sample, EntityLiving mob,
        MobHome home) {
        super(category, id, TOP + MobPicture.HEIGHT);
        this.sample = sample;
        this.name = sample.getName(mob);
        this.home = home;
        ItemStack egg = MobSample.getEgg(mob);
        if (egg != null) this.outputs.add(EmiStack.of(egg));
    }

    private static String tr(String key, Object... values) {
        return StatCollector.translateToLocalFormatted(key, values);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        addLine(widgets, this.name, 0, 0, COLOR);
        widgets.add(new MobPicture(0, TOP, this.sample::create));
        int y = TOP + 1;
        addLine(widgets, tr(this.home.place), LEFT, y, COLOR);
        y += LINE;
        addLine(widgets, Places.getDimension(this.home.dimension), LEFT, y, QUIET);
        y += LINE;
        if (!this.home.biomes.isEmpty()) {
            List<net.minecraft.world.biome.BiomeGenBase> biomes = this.home.biomes;
            addLine(
                widgets,
                Places.describe(biomes, this.home.dimension),
                LEFT,
                y,
                QUIET,
                Places.list(biomes, this.home.dimension));
            y += LINE;
        }
        addLine(
            widgets,
            tr("emi.retromcrenewed.group", Numbers.range(this.home.minGroup, this.home.maxGroup)),
            LEFT,
            y,
            QUIET);
        y += LINE;
        if (this.home.minY >= 0) addLine(
            widgets,
            tr("emi.retromcrenewed.heights", Numbers.range(this.home.minY, this.home.maxY)),
            LEFT,
            y,
            QUIET);
        else if (this.home.maxShare > 0) {
            String share = Numbers.percent(this.home.minShare);
            String most = Numbers.percent(this.home.maxShare);
            addLine(
                widgets,
                tr("emi.retromcrenewed.share", share.equals(most) ? share : share + " - " + most),
                LEFT,
                y,
                QUIET);
        }
    }
}
