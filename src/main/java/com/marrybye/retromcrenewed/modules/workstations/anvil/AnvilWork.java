package com.marrybye.retromcrenewed.modules.workstations.anvil;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.apache.commons.lang3.StringUtils;

import com.marrybye.retromcrenewed.api.repair.RepairLevel;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationsConfig;

/**
 * What the anvil makes of two things and what that costs. Unlike in 26.4 the price is only that of the work: it does
 * not grow with every use of the anvil, and nothing is too expensive.
 */
public final class AnvilWork {

    /** Why nothing comes out, or what is left out. */
    public enum Problem {
        NONE,
        /** The kit is of a lesser material. */
        WEAK_KIT,
        NO_KIT_WORKS,
        NOT_DAMAGED,
        /** Materials do not repair anything any more. */
        NEEDS_KIT,
        /** Nothing would change. */
        USELESS,
        /** Some of the enchantments do not fit. */
        CONFLICT
    }

    private static final int RENAMING = 1;
    /** Share of the durability that is added when two damaged things are joined, as always. */
    private static final int BONUS_PERCENT = 12;

    /** Null if there is none. */
    public ItemStack output;
    public int cost;
    public Problem problem = Problem.NONE;
    /** Durability that the kit gives, and the most that it could. */
    public int points;
    public int mostPoints;
    /** How many of the second thing are used up, 0 for all. */
    public int used;
    /** The kit that is needed at least, for the message. */
    public RepairLevel level;

    /**
     * @param name        what the player has written, may be null
     * @param chosen      points of the kit that are to be used, 0 for all that are useful
     * @param isUnlimited whether enchantments go on everything, as in creative mode
     */
    public static AnvilWork plan(ItemStack left, ItemStack right, String name, int chosen, boolean isUnlimited) {
        AnvilWork work = new AnvilWork();
        if (left == null) return work;
        work.output = left.copy();
        int price = 0;
        if (right != null) {
            RepairKit kit = ItemRepairKit.getKit(right);
            price = kit != null ? work.repair(left, right, kit, chosen) : work.combine(left, right, isUnlimited);
            // A new name alone must not use up the other thing.
            if (price <= 0) {
                work.output = null;
                return work;
            }
        }
        if (work.rename(left, name)) price += RENAMING;
        if (price <= 0) work.output = null;
        else work.cost = Math.max(1, Math.round(price * WorkstationsConfig.anvilCost / 100.0F));
        return work;
    }

    private boolean rename(ItemStack left, String name) {
        if (StringUtils.isBlank(name)) {
            if (!left.hasDisplayName()) return false;
            this.output.func_135074_t();
            return true;
        }
        if (name.equals(left.getDisplayName())) return false;
        this.output.setStackDisplayName(name);
        return true;
    }

    private int fail(Problem problem) {
        this.problem = problem;
        return 0;
    }

    private int repair(ItemStack left, ItemStack right, RepairKit kit, int chosen) {
        this.level = RepairLevels.of(left);
        if (this.level == null) return fail(Problem.NO_KIT_WORKS);
        if (!kit.repairs(this.level)) return fail(Problem.WEAK_KIT);
        int damage = left.getItemDamageForDisplay();
        if (damage <= 0) return fail(Problem.NOT_DAMAGED);
        this.mostPoints = Math.min(damage, ItemRepairKit.getPoints(right));
        this.points = chosen <= 0 ? this.mostPoints : Math.min(chosen, this.mostPoints);
        this.output.setItemDamage(damage - this.points);
        return getRepairPrice(left, this.level, this.points);
    }

    /** All of its durability costs as much as the material is worth, and a level for every four of its enchantments. */
    private static int getRepairPrice(ItemStack stack, RepairLevel level, int points) {
        float worth = RepairKit.of(level).worth;
        for (Map.Entry<Integer, Integer> enchantment : getEnchantments(stack).entrySet())
            worth += getPrice(enchantment.getKey()) * enchantment.getValue() / 4.0F;
        return Math.max(1, Math.round(worth * points / stack.getMaxDamage()));
    }

    private int combine(ItemStack left, ItemStack right, boolean isUnlimited) {
        boolean isBook = right.getItem() == Items.enchanted_book;
        if (!isBook && (left.getItem() != right.getItem() || !left.isItemStackDamageable())) {
            boolean isMaterial = left.isItemStackDamageable() && left.getItem()
                .getIsRepairable(left, right);
            if (!isMaterial) return fail(Problem.USELESS);
            this.level = RepairLevels.of(left);
            return this.level == null ? mend(left, right) : fail(Problem.NEEDS_KIT);
        }
        if (isBook && !left.getItem()
            .isBookEnchantable(left, right)) return fail(Problem.USELESS);

        int price = 0;
        RepairLevel material = RepairLevels.of(left);
        if (!isBook) price += join(left, right, material);
        Map<Integer, Integer> enchantments = getEnchantments(left);
        int added = 0;
        for (Map.Entry<Integer, Integer> entry : getEnchantments(right).entrySet())
            added += enchant(left, enchantments, entry.getKey(), entry.getValue(), isUnlimited);
        if (added > 0) {
            // The better the thing, the more careful the work.
            price += added * left.stackSize + (material == null ? 0 : RepairKit.of(material).worth / 2);
            EnchantmentHelper.setEnchantments(enchantments, this.output);
        }
        return price > 0 ? price : fail(this.problem == Problem.CONFLICT ? Problem.CONFLICT : Problem.USELESS);
    }

    /** Things of other mods that no kit repairs keep the way of the game: a quarter for each piece of the material. */
    private int mend(ItemStack left, ItemStack right) {
        int most = left.getMaxDamage();
        int damage = left.getItemDamageForDisplay();
        int quarter = Math.max(1, most / 4);
        this.used = Math.min(right.stackSize, (damage + quarter - 1) / quarter);
        if (this.used <= 0) return fail(Problem.NOT_DAMAGED);
        this.output.setItemDamage(Math.max(0, damage - this.used * quarter));
        return this.used;
    }

    /** Two of the same become one, with what is left of both and a bit more. */
    private int join(ItemStack left, ItemStack right, RepairLevel material) {
        int most = left.getMaxDamage();
        int whole = most - left.getItemDamageForDisplay()
            + right.getMaxDamage()
            - right.getItemDamageForDisplay()
            + most * BONUS_PERCENT / 100;
        int damage = Math.max(0, most - whole);
        int gain = left.getItemDamageForDisplay() - damage;
        if (gain <= 0) return 0;
        this.output.setItemDamage(damage);
        int worth = material == null ? 1 : RepairKit.of(material).worth;
        return Math.max(1, Math.round((float) worth * gain / most));
    }

    /** Puts it into the map if it fits. Returns what that costs. */
    private int enchant(ItemStack stack, Map<Integer, Integer> enchantments, int id, int level, boolean isUnlimited) {
        Enchantment enchantment = id >= 0 && id < Enchantment.enchantmentsList.length ? Enchantment.enchantmentsList[id]
            : null;
        if (enchantment == null) return 0;
        boolean fits = isUnlimited || stack.getItem() == Items.enchanted_book || enchantment.canApply(stack);
        for (int other : enchantments.keySet()) {
            Enchantment present = Enchantment.enchantmentsList[other];
            if (other != id && present != null
                && !(enchantment.canApplyTogether(present) && present.canApplyTogether(enchantment))) fits = false;
        }
        if (!fits) {
            this.problem = Problem.CONFLICT;
            return 0;
        }
        int old = enchantments.getOrDefault(id, 0);
        int result = old == level ? Math.min(level + 1, Math.max(level, enchantment.getMaxLevel()))
            : Math.max(old, level);
        if (result == old) return 0;
        enchantments.put(id, result);
        return getPrice(id) * result;
    }

    /** The price of a level by how rare the enchantment is, as in the game. */
    static int getPrice(int id) {
        Enchantment enchantment = id >= 0 && id < Enchantment.enchantmentsList.length ? Enchantment.enchantmentsList[id]
            : null;
        if (enchantment == null) return 0;
        int weight = enchantment.getWeight();
        return weight <= 1 ? 8 : weight <= 2 ? 4 : weight <= 5 ? 2 : 1;
    }

    @SuppressWarnings("unchecked")
    private static Map<Integer, Integer> getEnchantments(ItemStack stack) {
        return new LinkedHashMap<Integer, Integer>(EnchantmentHelper.getEnchantments(stack));
    }
}
