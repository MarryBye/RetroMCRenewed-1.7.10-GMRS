package com.marrybye.retromcrenewed.modules.emisupport.client.recipe;

import java.util.List;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.api.emi.recipe.EmiRecipeCategory;
import com.marrybye.retromcrenewed.api.emi.render.EmiTexture;
import com.marrybye.retromcrenewed.api.emi.shim.text.Text;
import com.marrybye.retromcrenewed.api.emi.stack.EmiIngredient;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.emi.widget.SlotWidget;
import com.marrybye.retromcrenewed.api.emi.widget.WidgetHolder;
import com.marrybye.retromcrenewed.mixins.early.village.AccessorMerchantRecipe;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.Numbers;
import com.marrybye.retromcrenewed.modules.emisupport.client.info.TradeTable;
import com.marrybye.retromcrenewed.modules.village.client.ProfessionNames;
import com.marrybye.retromcrenewed.modules.village.entity.EntityWanderingTrader;
import com.marrybye.retromcrenewed.modules.village.trade.VillagerDataIEEP;

/** An offer of a villager: who has it, when, and for how much. */
public final class TradeEmiRecipe extends InfoEmiRecipe {

    private static final int LEFT = MobPicture.WIDTH + 4;
    private static final int TOP = 11;
    private static final int ARROW = 26;
    private static final String[] LEVELS = { "novice", "apprentice", "journeyman", "expert", "master" };

    private final TradeTable.Offer offer;
    private final int seed;

    public TradeEmiRecipe(EmiRecipeCategory category, ResourceLocation id, TradeTable.Offer offer,
        List<ItemStack> stations) {
        super(category, id, TOP + MobPicture.HEIGHT);
        this.offer = offer;
        this.seed = id.hashCode();
        this.inputs.add(all(MerchantRecipe::getItemToBuy));
        if (first().hasSecondItemToBuy()) this.inputs.add(all(MerchantRecipe::getSecondItemToBuy));
        this.outputs.addAll(all(MerchantRecipe::getItemToSell).getEmiStacks());
        for (ItemStack station : stations) this.catalysts.add(EmiStack.of(station));
    }

    private MerchantRecipe first() {
        return this.offer.examples.get(0);
    }

    private EmiIngredient all(Function<MerchantRecipe, ItemStack> slot) {
        return EmiIngredient.of(
            this.offer.examples.stream()
                .map(slot)
                .map(EmiStack::of)
                .distinct()
                .collect(Collectors.toList()));
    }

    private static String tr(String key, Object... values) {
        return StatCollector.translateToLocalFormatted(key, values);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        String name = this.offer.trader != null ? this.offer.trader.getName()
            : this.offer.profession == null ? tr("entity.retromcrenewed.wandering_trader.name")
                : ProfessionNames.get(this.offer.profession) + ", "
                    + tr("container.villagertrades." + LEVELS[this.offer.level - 1]);
        addLine(widgets, name, 0, 0, COLOR);
        widgets.add(new MobPicture(0, TOP, this::createTrader));
        int x = LEFT;
        this.addSlot(widgets, MerchantRecipe::getItemToBuy, x);
        x += SLOT;
        if (first().hasSecondItemToBuy()) {
            this.addSlot(widgets, MerchantRecipe::getSecondItemToBuy, x);
            x += SLOT;
        }
        widgets.addTexture(EmiTexture.EMPTY_ARROW, x + 1, TOP + 1);
        x += ARROW;
        this.addSlot(widgets, MerchantRecipe::getItemToSell, x)
            .recipeContext(this);
        if (!this.catalysts.isEmpty()) widgets.addSlot(EmiIngredient.of(this.catalysts), WIDTH - SLOT, TOP)
            .drawBack(false)
            .catalyst(true)
            .appendTooltip(Text.translatable("emi.retromcrenewed.trade.station"));

        int y = TOP + SLOT + 3;
        addLine(widgets, this.describePrice(), LEFT, y, COLOR);
        y += LINE;
        int stock = ((AccessorMerchantRecipe) first()).getMaxTradeUses();
        addLine(widgets, tr("emi.retromcrenewed.trade.stock", stock), LEFT, y, QUIET);
        y += LINE;
        if (this.offer.chance < 1)
            addLine(widgets, tr("emi.retromcrenewed.trade.chance", Numbers.percent(this.offer.chance)), LEFT, y, QUIET);
        else if (!this.offer.biomes.isEmpty()) addLine(
            widgets,
            this.offer.biomes.stream()
                .map(biome -> tr("emi.retromcrenewed.villager." + biome.getTextureName()))
                .collect(Collectors.joining(", ")),
            LEFT,
            y,
            QUIET);
    }

    private SlotWidget addSlot(WidgetHolder widgets, Function<MerchantRecipe, ItemStack> slot, int x) {
        // All slots get the same random numbers, so they show one and the same example.
        return widgets.addGeneratedSlot(random -> EmiStack.of(slot.apply(pick(random))), this.seed, x, TOP);
    }

    private MerchantRecipe pick(Random random) {
        return this.offer.examples.get(random.nextInt(this.offer.examples.size()));
    }

    private String describePrice() {
        String price = this.getRange(MerchantRecipe::getItemToBuy);
        if (first().hasSecondItemToBuy()) price += " + " + this.getRange(MerchantRecipe::getSecondItemToBuy);
        return tr("emi.retromcrenewed.trade.price", price, this.getRange(MerchantRecipe::getItemToSell));
    }

    private String getRange(Function<MerchantRecipe, ItemStack> slot) {
        int min = Integer.MAX_VALUE;
        int max = 0;
        for (MerchantRecipe example : this.offer.examples) {
            int size = slot.apply(example).stackSize;
            min = Math.min(min, size);
            max = Math.max(max, size);
        }
        return Numbers.range(min, max);
    }

    private EntityLivingBase createTrader(World world) {
        if (this.offer.trader != null) return this.offer.trader.create(world);
        if (this.offer.profession == null) return new EntityWanderingTrader(world);
        EntityVillager villager = new EntityVillager(world, this.offer.profession.getVanillaProfession());
        VillagerDataIEEP data = VillagerDataIEEP.get(villager);
        data.setProfession(this.offer.profession);
        data.setLevel(this.offer.level);
        data.setManaged(true);
        if (!this.offer.biomes.isEmpty()) data.setBiomeType(this.offer.biomes.get(0));
        return villager;
    }
}
