package com.marrybye.retromcrenewed.api.info;

import java.util.Random;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

/** One thing that a mob leaves behind besides its own drops. */
public final class MobDrop {

    private final Supplier<ItemStack> item;
    private int min = 1;
    private int max = 1;
    private int looting;
    private float chance = 1;
    private Predicate<EntityLivingBase> mobs = mob -> true;
    private Predicate<LivingDropsEvent> condition = event -> true;
    private String conditionKey;

    private MobDrop(Supplier<ItemStack> item) {
        this.item = item;
    }

    public static MobDrop of(ItemStack item) {
        return of(() -> item);
    }

    /** For items that do not exist yet. */
    public static MobDrop of(Supplier<ItemStack> item) {
        return new MobDrop(item);
    }

    public MobDrop count(int min, int max) {
        this.min = min;
        this.max = max;
        return this;
    }

    /** @param more up to so many more for each level of Looting */
    public MobDrop looting(int more) {
        this.looting = more;
        return this;
    }

    /** @param chance from 0 to 1 */
    public MobDrop chance(float chance) {
        this.chance = chance;
        return this;
    }

    /** Only some mobs of the class have it, such as those that are grown up. */
    public MobDrop only(Predicate<EntityLivingBase> mobs) {
        this.mobs = mobs;
        return this;
    }

    /**
     * It depends on how the mob dies.
     *
     * @param key key of the text in the language files that says so to the player
     */
    public MobDrop when(String key, Predicate<LivingDropsEvent> condition) {
        this.conditionKey = key;
        this.condition = condition;
        return this;
    }

    public ItemStack getItem() {
        return this.item.get();
    }

    public int getMin() {
        return this.min;
    }

    public int getMax() {
        return this.max;
    }

    public int getLooting() {
        return this.looting;
    }

    public float getChance() {
        return this.chance;
    }

    /** Null if it does not matter how the mob dies. */
    public String getConditionKey() {
        return this.conditionKey;
    }

    public boolean isFor(EntityLivingBase mob) {
        return this.mobs.test(mob);
    }

    /** What falls this time, or null. */
    ItemStack roll(LivingDropsEvent event, Random random) {
        if (!this.isFor(event.entityLiving) || !this.condition.test(event)) return null;
        return this.roll(event.lootingLevel, random);
    }

    ItemStack roll(int lootingLevel, Random random) {
        if (this.chance < 1 && random.nextFloat() >= this.chance) return null;
        int count = this.min + random.nextInt(this.max - this.min + 1)
            + random.nextInt(this.looting * Math.max(0, lootingLevel) + 1);
        ItemStack stack = this.getItem();
        if (stack == null || count <= 0) return null;
        stack = stack.copy();
        stack.stackSize = count;
        return stack;
    }
}
