package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.SlotWidget;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.MobLoot;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.MobSample;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Numbers;

/** What a mob drops, with how many and how often. */
public final class MobLootEmiRecipe extends InfoEmiRecipe {

    private static final int COLUMNS = 2;
    private static final int LEFT = MobPicture.WIDTH + 4;
    private static final int COLUMN = (WIDTH - LEFT) / COLUMNS;
    private static final int TOP = 11;

    private final MobSample sample;
    private final String name;
    private final int health;
    /** Those that fall alike, like the discs of creepers, share one slot. */
    private final List<List<MobLoot.Drop>> drops;

    private MobLootEmiRecipe(EmiRecipeCategory category, ResourceLocation id, MobSample sample, EntityLiving mob,
        List<List<MobLoot.Drop>> drops) {
        super(category, id, TOP + Math.max(MobPicture.HEIGHT, (drops.size() + COLUMNS - 1) / COLUMNS * (SLOT + 2)));
        this.sample = sample;
        this.name = sample.getName(mob);
        this.health = Math.round(mob.getMaxHealth());
        this.drops = drops;
        ItemStack egg = MobSample.getEgg(mob);
        if (egg != null) this.catalysts.add(EmiStack.of(egg));
        for (List<MobLoot.Drop> group : drops) for (MobLoot.Drop drop : group) this.outputs.add(toStack(drop));
    }

    public static MobLootEmiRecipe create(EmiRecipeCategory category, ResourceLocation id, MobSample sample,
        EntityLiving mob, List<MobLoot.Drop> drops) {
        List<List<MobLoot.Drop>> groups = new ArrayList<>();
        for (MobLoot.Drop drop : drops) {
            List<MobLoot.Drop> last = groups.isEmpty() ? null : groups.get(groups.size() - 1);
            if (last != null && last.get(0)
                .fallsLike(drop)) last.add(drop);
            else groups.add(new ArrayList<>(Collections.singletonList(drop)));
        }
        return new MobLootEmiRecipe(category, id, sample, mob, groups);
    }

    private static EmiStack toStack(MobLoot.Drop drop) {
        return EmiStack.of(drop.item)
            .setAmount(1);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        addLine(
            widgets,
            this.name + "  " + StatCollector.translateToLocalFormatted("emi.retromcrenewed.health", this.health),
            0,
            0,
            COLOR);
        widgets.add(new MobPicture(0, TOP, this.sample::create));
        for (int i = 0; i < this.drops.size(); i++) {
            List<MobLoot.Drop> group = this.drops.get(i);
            MobLoot.Drop drop = group.get(0);
            double chance = drop.chance * group.size();
            int x = LEFT + i % COLUMNS * COLUMN;
            int y = TOP + i / COLUMNS * (SLOT + 2);
            SlotWidget slot = widgets.addSlot(
                EmiIngredient.of(
                    group.stream()
                        .map(MobLootEmiRecipe::toStack)
                        .collect(Collectors.toList())),
                x,
                y)
                .recipeContext(this);
            for (Text line : describe(drop, chance)) slot.appendTooltip(line);
            int color = drop.conditions.isEmpty() ? QUIET : CONDITION;
            widgets.addText(Text.literal(Numbers.range(drop.min, drop.max)), x + SLOT + 2, y + 1, COLOR, true);
            widgets.addText(Text.literal(Numbers.percent(chance)), x + SLOT + 2, y + 10, color, false);
        }
    }

    private static List<Text> describe(MobLoot.Drop drop, double chance) {
        List<Text> lines = new ArrayList<>();
        lines.add(
            Text.translatable("emi.retromcrenewed.drop", Numbers.range(drop.min, drop.max), Numbers.percent(chance)));
        if (drop.lootingMax > drop.max || drop.lootingChance > drop.chance * 1.05D) lines.add(
            Text.translatable(
                "emi.retromcrenewed.drop.looting",
                Numbers.range(drop.min, drop.lootingMax),
                Numbers.percent(drop.lootingChance)));
        for (String condition : drop.conditions) lines.add(Text.translatable(condition));
        return lines;
    }
}
