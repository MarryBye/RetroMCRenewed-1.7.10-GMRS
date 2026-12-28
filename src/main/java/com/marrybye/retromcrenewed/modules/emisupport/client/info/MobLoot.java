package com.marrybye.retromcrenewed.modules.emisupport.client.info;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.api.info.MobDrop;
import com.marrybye.retromcrenewed.api.info.MobDrops;
import com.marrybye.retromcrenewed.mixins.early.common.EntityLivingAccessor;
import com.marrybye.retromcrenewed.mixins.early.common.EntityLivingBaseAccessor;
import com.marrybye.retromcrenewed.modules.end.MobHeads;

/**
 * What a mob drops. Mobs of 1.7.10 have no tables that could be read, only code. So one is made and asked again and
 * again, in the same way as when it dies.
 */
public final class MobLoot {

    /** One thing with everything that is known about it. */
    public static final class Drop {

        public final ItemStack item;
        public final double chance;
        public final int min;
        public final int max;
        /** With Looting III. */
        public double lootingChance;
        public int lootingMax;
        /** Keys of texts that say when it falls. */
        public final List<String> conditions = new ArrayList<>();

        private Drop(ItemStack item, double chance, int min, int max) {
            this.item = item;
            this.chance = chance;
            this.min = min;
            this.max = max;
            this.lootingChance = chance;
            this.lootingMax = max;
        }

        /** Whether it falls under the same condition and equally often. Without a condition each is on its own. */
        public boolean fallsLike(Drop other) {
            return !this.conditions.isEmpty() && this.conditions.equals(other.conditions)
                && this.chance == other.chance
                && this.min == other.min
                && this.max == other.max
                && this.item.getItem()
                    .getClass()
                    == other.item.getItem()
                        .getClass();
        }
    }

    /** All drops of one mob. */
    public static final class Table {

        public final MobSample sample;
        /** Only to be asked for its name and the like. */
        public final EntityLiving mob;
        public final List<Drop> drops;

        private Table(MobSample sample, EntityLiving mob, List<Drop> drops) {
            this.sample = sample;
            this.mob = mob;
            this.drops = drops;
        }
    }

    /** Nothing that happens in the game changes them. */
    private static List<Table> tables;
    private static SampleWorld world;
    private static EntityPlayer player;

    private static final int TRIES = 1000;
    private static final int FEW_TRIES = 200;
    private static final int LOOTING = 3;
    private static final int BURN_SECONDS = 10;
    /** {@code EntityLivingBase.onDeath}: 5 of 200, and one more for each level of Looting. */
    private static final double RARE_CHANCE = 0.025D;
    private static final double RARE_LOOTING = 0.005D;
    private static final int RARE_ROLL = 200;
    /** Armour that only a few zombies wear would hide everything else. */
    private static final double LEAST_ARMOR = 0.01D;
    private static final String BY_PLAYER = "drop.retromcrenewed.player";
    private static final String BURNING = "drop.retromcrenewed.burning";
    private static final String EQUIPMENT = "drop.retromcrenewed.equipment";

    private final MobSample sample;
    private final World place;
    private final List<Drop> drops = new ArrayList<>();

    private MobLoot(MobSample sample, World place) {
        this.sample = sample;
        this.place = place;
    }

    /** An empty world that takes nothing in, for asking blocks and mobs. */
    public static synchronized World getWorld() {
        if (world == null) world = new SampleWorld();
        return world;
    }

    static synchronized EntityPlayer getPlayer() {
        if (player == null) player = new SamplePlayer(getWorld());
        return player;
    }

    /** Of all mobs that can be made. */
    public static synchronized List<Table> getTables() {
        if (tables != null) return tables;
        List<Table> found = new ArrayList<>();
        World world = getWorld();
        for (MobSample sample : MobSample.getAll()) {
            EntityLiving mob = sample.create(world);
            if (mob == null) continue;
            try {
                found.add(new Table(sample, mob, find(sample, mob, world)));
            } catch (RuntimeException | LinkageError e) {
                LogManager.getLogger("RetroMC Renewed")
                    .warn("The drops of {} are not known", sample.getId(), e);
            }
        }
        tables = found;
        return found;
    }

    private static List<Drop> find(MobSample sample, EntityLiving mob, World world) {
        MobLoot loot = new MobLoot(sample, world);
        loot.addOrdinary(mob);
        loot.addRare(mob);
        loot.addEquipment();
        loot.addDeclared(mob);
        loot.addForeign(mob);
        loot.drops.sort(
            Comparator.comparingDouble((Drop drop) -> drop.chance)
                .reversed());
        return loot.drops;
    }

    private static LootTally kill(EntityLiving mob, int tries, boolean byPlayer, int looting) {
        LootTally tally = new LootTally();
        for (int i = 0; i < tries; i++)
            tally.add(capture(mob, () -> ((EntityLivingBaseAccessor) mob).retro$dropFewItems(byPlayer, looting)));
        return tally;
    }

    private static List<ItemStack> capture(EntityLiving mob, Runnable drop) {
        mob.captureDrops = true;
        mob.capturedDrops.clear();
        drop.run();
        mob.captureDrops = false;
        List<ItemStack> items = new ArrayList<>();
        for (EntityItem item : mob.capturedDrops) items.add(item.getEntityItem());
        mob.capturedDrops.clear();
        return items;
    }

    private void addOrdinary(EntityLiving mob) {
        // The same numbers each time the game starts.
        mob.getRNG()
            .setSeed(
                this.sample.getId()
                    .hashCode());
        LootTally usual = kill(mob, TRIES, true, 0);
        LootTally looting = kill(mob, TRIES, true, LOOTING);
        LootTally alone = kill(mob, FEW_TRIES, false, 0);
        for (LootTally.Line line : looting.getLines()) {
            LootTally.Line plain = usual.find(line.getItem());
            Drop drop = plain == null ? new Drop(line.getItem(), 0, line.getMin(), line.getMax())
                : new Drop(line.getItem(), usual.getChance(plain), plain.getMin(), plain.getMax());
            drop.lootingChance = Math.max(drop.chance, looting.getChance(line));
            drop.lootingMax = Math.max(drop.max, line.getMax());
            if (alone.find(line.getItem()) == null && drop.chance * FEW_TRIES > 5) drop.conditions.add(BY_PLAYER);
            this.drops.add(drop);
        }
        mob.setFire(BURN_SECONDS);
        LootTally burning = kill(mob, FEW_TRIES, true, 0);
        mob.extinguish();
        for (LootTally.Line line : burning.getLines()) {
            if (looting.find(line.getItem()) != null) continue;
            Drop drop = new Drop(line.getItem(), burning.getChance(line), line.getMin(), line.getMax());
            drop.conditions.add(BURNING);
            this.drops.add(drop);
        }
    }

    private void addRare(EntityLiving mob) {
        LootTally tally = new LootTally();
        for (int i = 0; i < FEW_TRIES; i++)
            tally.add(capture(mob, () -> ((EntityLivingBaseAccessor) mob).retro$dropRareDrop(0)));
        for (LootTally.Line line : tally.getLines()) {
            double share = tally.getChance(line);
            Drop drop = new Drop(line.getItem(), share * RARE_CHANCE, line.getMin(), line.getMax());
            drop.lootingChance = share * (RARE_CHANCE + LOOTING * RARE_LOOTING);
            drop.conditions.add(BY_PLAYER);
            this.drops.add(drop);
        }
    }

    /** What it holds and wears when it spawns. */
    private void addEquipment() {
        Map<Object, double[]> chances = new HashMap<>();
        Map<Object, ItemStack> items = new HashMap<>();
        for (int i = 0; i < FEW_TRIES; i++) {
            EntityLiving mob = this.sample.create(this.place);
            if (mob == null) return;
            mob.getRNG()
                .setSeed(i);
            try {
                mob.onSpawnWithEgg(null);
            } catch (RuntimeException e) {
                return;
            }
            float[] dropChances = ((EntityLivingAccessor) mob).retro$getEquipmentDropChances();
            for (int slot = 0; slot < dropChances.length; slot++) {
                ItemStack worn = mob.getEquipmentInSlot(slot);
                if (worn == null || worn.getItem() == null || dropChances[slot] <= 0) continue;
                Object kind = LootTally.kindOf(worn);
                items.putIfAbsent(kind, worn);
                double[] sum = chances.computeIfAbsent(kind, key -> new double[2]);
                sum[slot == 0 ? 0 : 1] += Math.min(1, dropChances[slot]) / FEW_TRIES;
            }
        }
        chances.forEach((kind, sum) -> {
            if (sum[0] == 0 && sum[1] < LEAST_ARMOR) return;
            ItemStack item = new ItemStack(
                items.get(kind)
                    .getItem(),
                1,
                items.get(kind)
                    .isItemStackDamageable() ? 0
                        : items.get(kind)
                            .getItemDamage());
            Drop drop = new Drop(item, sum[0] + sum[1], 1, 1);
            drop.lootingChance = Math.min(1, drop.chance * (0.085D + LOOTING * 0.01D) / 0.085D);
            drop.conditions.add(EQUIPMENT);
            drop.conditions.add(BY_PLAYER);
            this.drops.add(drop);
        });
    }

    /** Things that other mods let fall from mobs that are not theirs. */
    private void addForeign(EntityLiving mob) {
        LootTally tally = new LootTally();
        DamageSource killer = DamageSource.causePlayerDamage(getPlayer());
        try {
            for (int i = 0; i < FEW_TRIES; i++) {
                ArrayList<EntityItem> items = new ArrayList<>();
                MinecraftForge.EVENT_BUS.post(
                    new LivingDropsEvent(
                        mob,
                        killer,
                        items,
                        0,
                        true,
                        mob.getRNG()
                            .nextInt(RARE_ROLL)));
                tally.add(
                    items.stream()
                        .map(EntityItem::getEntityItem)
                        .collect(Collectors.toList()));
            }
        } catch (RuntimeException | LinkageError e) {
            LogManager.getLogger("RetroMC Renewed")
                .debug("A mod does not tell what it adds to the drops of {}", this.sample.getId(), e);
        }
        for (LootTally.Line line : tally.getLines()) {
            Object kind = LootTally.kindOf(line.getItem());
            if (this.drops.stream()
                .anyMatch(
                    drop -> LootTally.kindOf(drop.item)
                        .equals(kind)))
                continue;
            Drop drop = new Drop(line.getItem(), tally.getChance(line), line.getMin(), line.getMax());
            drop.conditions.add(BY_PLAYER);
            this.drops.add(drop);
        }
    }

    private void addDeclared(EntityLiving mob) {
        ItemStack head = MobHeads.getHead(mob);
        if (head != null) {
            Drop drop = new Drop(head, 1, 1, 1);
            drop.conditions.add("drop.retromcrenewed.charged_creeper");
            this.drops.add(drop);
        }
        for (MobDrop declared : MobDrops.of(mob)) {
            ItemStack item = declared.getItem();
            if (item == null || item.getItem() == null) continue;
            Drop drop = new Drop(item, declared.getChance(), declared.getMin(), declared.getMax());
            drop.lootingMax += declared.getLooting() * LOOTING;
            if (declared.getConditionKey() != null) drop.conditions.add(declared.getConditionKey());
            this.drops.add(drop);
        }
    }
}
