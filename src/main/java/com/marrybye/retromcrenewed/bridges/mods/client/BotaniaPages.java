package com.marrybye.retromcrenewed.bridges.mods.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;

import com.marrybye.retromcrenewed.api.info.MobDrop;
import com.marrybye.retromcrenewed.api.info.MobDrops;
import com.marrybye.retromcrenewed.api.info.Multiblock;
import com.marrybye.retromcrenewed.api.info.Multiblocks;
import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.common.compat.Reading;
import com.marrybye.retromcrenewed.modules.emisupport.client.EmiSupportConfig;

/** The structures in the Lexica Botania and what its guardian leaves. The stations come from its plugin for recipes. */
final class BotaniaPages implements IBridge {

    private static final String PAGE = "vazkii.botania.common.lexicon.page.PageMultiblock";
    private static final String GUARDIAN = "vazkii.botania.common.entity.EntityDoppleganger";
    private static final String HARD = "emi.retromcrenewed.drop.gaia";
    private static final int SPIRIT = 5;
    private static final int WILLS = 6;

    @Override
    public void connect() {
        if (EmiSupportConfig.modPages) Multiblocks.add(BotaniaPages::getStructures);
    }

    /** EntityDoppleganger.dropFewItems. It only leaves something to players who fought, so it cannot be tried out. */
    @Override
    public void complete() {
        if (!EmiSupportConfig.modPages) return;
        describe(drop("manaResource", SPIRIT).count(6, 8));
        describeHard(drop("manaResource", SPIRIT).count(10, 16));
        describeHard(drop("dice", 0));
        for (int will = 0; will < WILLS; will++) describeHard(drop("ancientWill", will).chance(1F / WILLS));
        describeHard(
            drop("blackLotus", 0).count(1, 3)
                .chance(0.35F));
        describeHard(drop("blackLotus", 1).chance(0.15F));
        describeHard(
            drop("overgrowthSeed", 0).count(1, 3)
                .chance(0.25F));
        describeHard(drop("pinkinator", 0).chance(0.2F));
    }

    private static MobDrop drop(String item, int damage) {
        return MobDrop.of(new ItemStack((Item) Item.itemRegistry.getObject("Botania:" + item), 1, damage));
    }

    private static void describeHard(MobDrop drop) {
        describe(drop.when(HARD, event -> true));
    }

    private static void describe(MobDrop drop) {
        MobDrops.describe(
            Reading.find(GUARDIAN)
                .asSubclass(EntityLivingBase.class),
            drop);
    }

    private static List<Multiblock> getStructures() {
        List<Multiblock> all = new ArrayList<>();
        Class<?> kind = Reading.find(PAGE);
        for (Object entry : Reading.<List<?>>callStatic("vazkii.botania.api.BotaniaAPI", "getAllEntries")) {
            int count = 0;
            for (Object page : Reading.<List<?>>get(entry, "pages"))
                if (kind.isInstance(page)) all.add(read(entry, Reading.get(page, "set"), count++));
        }
        return all;
    }

    private static Multiblock read(Object entry, Object set, int number) {
        Object plan = Reading.call(set, "getForIndex", 0);
        List<ItemStack> materials = Reading.get(plan, "materials");
        ItemStack icon = Reading.call(entry, "getIcon");
        String name = Reading.call(entry, "getUnlocalizedName");
        Multiblock structure = Multiblock.of(
            "botania." + name.substring(name.lastIndexOf('.') + 1)
                .toLowerCase(Locale.ROOT) + (number == 0 ? "" : "_" + number),
            icon == null ? materials.get(0) : icon)
            .name(name);
        int left = Integer.MAX_VALUE;
        int lowest = Integer.MAX_VALUE;
        int back = Integer.MAX_VALUE;
        List<?> parts = Reading.get(plan, "components");
        for (Object part : parts) {
            ChunkCoordinates place = Reading.get(part, "relPos");
            left = Math.min(left, place.posX);
            lowest = Math.min(lowest, place.posY);
            back = Math.min(back, place.posZ);
        }
        for (Object part : parts) {
            ChunkCoordinates place = Reading.get(part, "relPos");
            ItemStack[] items = Reading.call(part, "getMaterials");
            Block block = Reading.get(part, "block");
            int meta = Reading.<Integer>get(part, "meta");
            Multiblock.State state = items == null || items.length == 0
                || items[0] == null
                || items[0].getItem() == null ? new Multiblock.State(block, meta)
                    : new Multiblock.State(block, meta, items[0]);
            structure.put(place.posX - left, place.posY - lowest, place.posZ - back, state);
        }
        return structure;
    }
}
