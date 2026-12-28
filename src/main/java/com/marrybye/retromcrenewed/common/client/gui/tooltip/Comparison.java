package com.marrybye.retromcrenewed.common.client.gui.tooltip;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.ISpecialArmor;

import com.google.common.collect.Multimap;

/** What the player wears or holds in the place of an item, and by how much the item is better. */
final class Comparison {

    private static final DecimalFormat NUMBER = new DecimalFormat(
        "+#.##;-#.##",
        DecimalFormatSymbols.getInstance(Locale.ROOT));
    private static final int FIRST_ARMOR = 5;
    private static final int LAST_ARMOR = 8;
    /** Of accessories that are worn several times, like rings. */
    private static final int MOST = 2;

    private Comparison() {}

    /**
     * The slots of the inventory for one worn thing each say themselves what belongs into them, those of other mods as
     * well.
     */
    @SuppressWarnings("unchecked")
    static List<ItemStack> find(EntityPlayer player, ItemStack stack) {
        List<Slot> slots = player.inventoryContainer.inventorySlots;
        for (int i = FIRST_ARMOR; i <= LAST_ARMOR && i < slots.size(); i++) if (slots.get(i)
            .isItemValid(stack))
            return getOther(
                slots.get(i)
                    .getStack(),
                stack);
        List<ItemStack> worn = new ArrayList<>();
        for (Slot slot : slots) {
            if (slot.inventory == player.inventory || slot.getSlotStackLimit() != 1 || !slot.isItemValid(stack))
                continue;
            if (slot.getStack() == stack) return Collections.emptyList();
            if (slot.getHasStack() && worn.size() < MOST) worn.add(slot.getStack());
        }
        if (!worn.isEmpty()) return worn;
        ItemStack held = player.getHeldItem();
        return held != null && isWeapon(stack) && isWeapon(held) ? getOther(held, stack) : Collections.emptyList();
    }

    private static List<ItemStack> getOther(ItemStack worn, ItemStack stack) {
        return worn == null || worn == stack ? Collections.emptyList() : Collections.singletonList(worn);
    }

    private static boolean isWeapon(ItemStack stack) {
        return stack.getAttributeModifiers()
            .containsKey(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName());
    }

    static List<String> describe(EntityPlayer player, ItemStack stack, ItemStack worn) {
        Map<String, Double> differences = subtract(getValues(player, stack), getValues(player, worn));
        List<String> lines = new ArrayList<>();
        differences.forEach((name, value) -> lines.add(format(name, value)));
        return lines;
    }

    /** Only what differs, in the order of the first item. */
    static Map<String, Double> subtract(Map<String, Double> values, Map<String, Double> others) {
        Map<String, Double> differences = new LinkedHashMap<>(values);
        others.forEach((name, value) -> differences.merge(name, -value, Double::sum));
        differences.values()
            .removeIf(value -> Math.abs(value) < 0.005);
        return differences;
    }

    static String format(String name, double difference) {
        return (difference > 0 ? EnumChatFormatting.GREEN : EnumChatFormatting.RED) + NUMBER.format(difference)
            + (name.endsWith("%") ? "% " + name.substring(0, name.length() - 1) : " " + name);
    }

    /** By their names. Those that end with a percent sign are percentages. */
    private static Map<String, Double> getValues(EntityPlayer player, ItemStack stack) {
        Map<String, Double> values = new LinkedHashMap<>();
        int armor = getArmor(player, stack);
        if (armor > 0) values.put(StatCollector.translateToLocal("retromcrenewed.tooltip.armor"), (double) armor);
        Multimap<String, AttributeModifier> attributes = stack.getAttributeModifiers();
        for (Map.Entry<String, Collection<AttributeModifier>> entry : attributes.asMap()
            .entrySet()) {
            String name = StatCollector.translateToLocal("attribute.name." + entry.getKey());
            for (AttributeModifier modifier : entry.getValue()) {
                boolean isPart = modifier.getOperation() != 0;
                values.merge(isPart ? name + "%" : name, modifier.getAmount() * (isPart ? 100 : 1), Double::sum);
            }
        }
        if (stack.isItemStackDamageable()) values.put(
            StatCollector.translateToLocal("retromcrenewed.tooltip.durability"),
            (double) stack.getMaxDamage() - stack.getItemDamage());
        return values;
    }

    /** As the bar of the game counts it. */
    private static int getArmor(EntityPlayer player, ItemStack stack) {
        for (int type = 0; type < 4; type++) {
            if (!stack.getItem()
                .isValidArmor(stack, type, player)) continue;
            if (stack.getItem() instanceof ISpecialArmor special)
                return special.getArmorDisplay(player, stack, 3 - type);
            return stack.getItem() instanceof ItemArmor armor ? armor.damageReduceAmount : 0;
        }
        return 0;
    }
}
