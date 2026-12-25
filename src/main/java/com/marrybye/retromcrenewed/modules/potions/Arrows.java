package com.marrybye.retromcrenewed.modules.potions;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.potions.item.ItemTippedArrow;

/**
 * Tipped and spectral arrows. They fly as the arrow of 1.7.10, which remembers the item, so that everything that knows
 * arrows knows them too.
 */
public final class Arrows {

    /** Colours in the data of the arrow; others are those of a potion. */
    public static final int NORMAL = -1;
    public static final int SPECTRAL = -2;

    private static final int GLOWING_TICKS = 200;

    /** Implemented by the arrow. */
    public interface Special {

        ItemStack potions$getItem();

        void potions$setItem(ItemStack stack);

        int potions$getColor();
    }

    /** Another place where a player keeps arrows: the quiver. */
    public interface Store {

        /** A copy of the next arrow, or null. */
        ItemStack find(EntityPlayer player);

        /** Takes one of these away. */
        void consume(EntityPlayer player, ItemStack arrow);
    }

    private static Store store;

    private Arrows() {}

    public static void setStore(Store arrows) {
        store = arrows;
    }

    public static boolean isSpecial(ItemStack stack) {
        return stack != null
            && (stack.getItem() == PotionItems.tippedArrow || stack.getItem() == PotionItems.spectralArrow);
    }

    public static boolean isArrow(ItemStack stack) {
        return stack != null && (stack.getItem() == Items.arrow || isSpecial(stack));
    }

    public static ItemStack getItem(EntityArrow arrow) {
        ItemStack stack = ((Special) arrow).potions$getItem();
        return stack == null ? new ItemStack(Items.arrow) : stack.copy();
    }

    /** Which arrow it is; a normal one is null or the item of vanilla. */
    public static void setItem(EntityArrow arrow, ItemStack stack) {
        ItemStack one = isSpecial(stack) ? stack.copy() : null;
        if (one != null) one.stackSize = 1;
        ((Special) arrow).potions$setItem(one);
    }

    public static int getColor(ItemStack stack) {
        if (stack == null) return NORMAL;
        return stack.getItem() == PotionItems.spectralArrow ? SPECTRAL
            : PotionNames.getColor(PotionType.getEffects(stack));
    }

    public static void hit(ItemStack stack, EntityLivingBase target, EntityLivingBase shooter) {
        if (stack == null) return;
        if (stack.getItem() == PotionItems.spectralArrow) {
            target.addPotionEffect(new PotionEffect(ModernEffects.glowing.id, GLOWING_TICKS, 0));
            return;
        }
        List<PotionEffect> effects = PotionType.getEffects(stack, ItemTippedArrow.DURATION);
        for (PotionEffect effect : effects) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            if (potion.isInstant()) potion.affectEntity(shooter, target, effect.getAmplifier(), 1);
            else target.addPotionEffect(effect);
        }
    }

    public static boolean isInHands(EntityPlayer player) {
        return isArrow(Offhand.getItem(player)) || isArrow(player.getHeldItem());
    }

    /**
     * The arrow that a player would shoot: one in the hands first, then that of the quiver and the
     * first one in the inventory.
     */
    public static ItemStack find(EntityPlayer player) {
        if (isArrow(Offhand.getItem(player))) return Offhand.getItem(player);
        if (isArrow(player.getHeldItem())) return player.getHeldItem();
        ItemStack stored = store == null ? null : store.find(player);
        if (stored != null) return stored;
        for (ItemStack stack : player.inventory.mainInventory) {
            if (isArrow(stack)) return stack;
        }
        return null;
    }

    /** Takes one away from what {@link #find} returned. */
    public static void consume(EntityPlayer player, ItemStack arrow) {
        if (arrow == null) return;
        if (Offhand.getItem(player) == arrow) {
            if (--arrow.stackSize <= 0) Offhand.setItem(player, null);
            return;
        }
        ItemStack[] slots = player.inventory.mainInventory;
        for (int slot = 0; slot < slots.length; ++slot) {
            if (slots[slot] != arrow) continue;
            if (--arrow.stackSize <= 0) slots[slot] = null;
            return;
        }
        if (store != null) store.consume(player, arrow);
    }
}
