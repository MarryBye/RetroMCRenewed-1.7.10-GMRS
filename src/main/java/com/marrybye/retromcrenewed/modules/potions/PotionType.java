package com.marrybye.retromcrenewed.modules.potions;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

/**
 * Potions that came after 1.7.10. There the damage of the item says what a potion does and has no room for more, so
 * these carry their effects as a list, which every mod understands, and their name as {@code Potion}, as in 26.4.
 */
public enum PotionType {

    LEAPING("leaping", jump(3600, 0)),
    LONG_LEAPING("leaping", jump(9600, 0)),
    STRONG_LEAPING("leaping", jump(1800, 1)),
    TURTLE_MASTER("turtle_master", turtle(400, 3, 2)),
    LONG_TURTLE_MASTER("turtle_master", turtle(800, 3, 2)),
    STRONG_TURTLE_MASTER("turtle_master", turtle(400, 5, 3)),
    SLOW_FALLING("slow_falling", new Part(() -> ModernEffects.slowFalling.id, 1800, 0)),
    LONG_SLOW_FALLING("slow_falling", new Part(() -> ModernEffects.slowFalling.id, 4800, 0));

    private static final String TAG = "Potion";
    private static final int DRINKABLE = 8192;
    private static final int SPLASH = 16384;

    /** Key of the text. */
    public final String base;
    private final Part[] parts;

    PotionType(String base, Part... parts) {
        this.base = base;
        this.parts = parts;
    }

    private static final class Part {

        /** The id is known only after the registration. */
        private final IntSupplier potion;
        private final int duration;
        private final int amplifier;

        private Part(IntSupplier potion, int duration, int amplifier) {
            this.potion = potion;
            this.duration = duration;
            this.amplifier = amplifier;
        }
    }

    private static Part jump(int duration, int amplifier) {
        return new Part(() -> Potion.jump.id, duration, amplifier);
    }

    private static Part[] turtle(int duration, int slowness, int resistance) {
        return new Part[] { new Part(() -> Potion.moveSlowdown.id, duration, slowness),
            new Part(() -> Potion.resistance.id, duration, resistance) };
    }

    public List<PotionEffect> getEffects() {
        List<PotionEffect> effects = new ArrayList<>();
        for (Part part : this.parts) {
            effects.add(new PotionEffect(part.potion.getAsInt(), part.duration, part.amplifier));
        }
        return effects;
    }

    public ItemStack create(boolean splash) {
        return this.writeTo(new ItemStack(Items.potionitem, 1, splash ? SPLASH : DRINKABLE));
    }

    ItemStack writeTo(ItemStack stack) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString(
            TAG,
            "minecraft:" + this.name()
                .toLowerCase());
        NBTTagList effects = new NBTTagList();
        for (PotionEffect effect : this.getEffects()) {
            effects.appendTag(effect.writeCustomPotionEffectToNBT(new NBTTagCompound()));
        }
        tag.setTag("CustomPotionEffects", effects);
        stack.setTagCompound(tag);
        return stack;
    }

    /** The type of a potion or of an arrow, or null if it is one of 1.7.10 or of a mod. */
    public static PotionType of(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) return null;
        String name = stack.getTagCompound()
            .getString(TAG)
            .replace("minecraft:", "");
        for (PotionType type : values()) {
            if (type.name()
                .equalsIgnoreCase(name)) return type;
        }
        return null;
    }

    /** Effects of any potion, lingering potion or arrow as if it were drunk; empty for water. */
    public static List<PotionEffect> getEffects(ItemStack stack) {
        ItemStack potion = new ItemStack(Items.potionitem, 1, stack.getItemDamage() & ~SPLASH);
        if (potion.getItemDamage() != 0) potion.setItemDamage(potion.getItemDamage() | DRINKABLE);
        potion.setTagCompound(stack.getTagCompound());
        List<PotionEffect> effects = Items.potionitem.getEffects(potion);
        return effects == null ? new ArrayList<>() : effects;
    }

    /** The same with another duration, for lingering potions and arrows; instant ones keep it. */
    public static List<PotionEffect> getEffects(ItemStack stack, float durationScale) {
        List<PotionEffect> effects = new ArrayList<>();
        for (PotionEffect effect : getEffects(stack)) {
            int duration = Potion.potionTypes[effect.getPotionID()].isInstant() ? effect.getDuration()
                : Math.max((int) (effect.getDuration() * durationScale), 1);
            effects.add(new PotionEffect(effect.getPotionID(), duration, effect.getAmplifier(), effect.getIsAmbient()));
        }
        return effects;
    }

    /** One drinkable example of every potion that 1.7.10 brews, and of ours. */
    public static List<ItemStack> all(Item item) {
        List<ItemStack> stacks = new ArrayList<>();
        List<List<PotionEffect>> known = new ArrayList<>();
        for (int potion = 1; potion <= 15; ++potion) {
            for (int modifier : new int[] { 0, 64, 32 }) {
                ItemStack stack = new ItemStack(item, 1, DRINKABLE | potion | modifier);
                List<PotionEffect> effects = getEffects(stack);
                if (effects.isEmpty() || known.contains(effects)) continue;
                known.add(effects);
                stacks.add(stack);
            }
        }
        for (PotionType type : values()) stacks.add(type.writeTo(new ItemStack(item, 1, DRINKABLE)));
        return stacks;
    }

    public static boolean isSplash(ItemStack stack) {
        return stack.getItem() == Items.potionitem && ItemPotion.isSplash(stack.getItemDamage());
    }
}
