package com.marrybye.retromcrenewed.modules.workstations;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Bootstrap;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.ObjectIntIdentityMap;
import net.minecraft.util.RegistryNamespaced;

import org.junit.BeforeClass;
import org.junit.Test;

import com.marrybye.retromcrenewed.api.repair.RepairLevel;
import com.marrybye.retromcrenewed.api.repair.RepairableItems;
import com.marrybye.retromcrenewed.modules.workstations.anvil.AnvilWork;
import com.marrybye.retromcrenewed.modules.workstations.anvil.AnvilWork.Problem;
import com.marrybye.retromcrenewed.modules.workstations.anvil.ItemRepairKit;
import com.marrybye.retromcrenewed.modules.workstations.anvil.RepairKit;

import cpw.mods.fml.common.registry.GameData;
import sun.misc.Unsafe;

/** Repairs with kits, joining and prices of the anvil. */
public class AnvilWorkTest {

    private static Item sword;
    private static Item gem;
    private static Item iron;
    private static Item battery;
    private static ItemRepairKit kits;

    @BeforeClass
    public static void createItems() throws ReflectiveOperationException {
        // The items of the game need a running mod loader; without them its fields are empty.
        for (Field field : Bootstrap.class.getDeclaredFields()) if (field.getType() == boolean.class) {
            field.setAccessible(true);
            field.setBoolean(null, true);
        }
        sword = new ItemSword(ToolMaterial.IRON) {

            @Override
            public boolean getIsRepairable(ItemStack stack, ItemStack material) {
                return material.getItem() == iron;
            }
        };
        gem = new Item().setMaxDamage(1561);
        iron = new Item();
        battery = new Item() {

            @Override
            public boolean getIsRepairable(ItemStack stack, ItemStack material) {
                return material.getItem() == gem;
            }
        }.setMaxDamage(100)
            .setNoRepair();
        RepairableItems.set(sword, RepairLevel.IRON);
        RepairableItems.set(gem, RepairLevel.DIAMOND);
        RepairableItems.set(battery, null);
        // Its constructor registers it, which needs the mod loader.
        Field unsafe = Unsafe.class.getDeclaredField("theUnsafe");
        unsafe.setAccessible(true);
        Unsafe creator = (Unsafe) unsafe.get(null);
        kits = (ItemRepairKit) creator.allocateInstance(ItemRepairKit.class);
        creator.putObject(
            kits,
            creator.objectFieldOffset(Item.class.getField("delegate")),
            GameData.getItemRegistry()
                .getDelegate(kits, Item.class));
        Field numbers = RegistryNamespaced.class.getDeclaredField("underlyingIntegerMap");
        numbers.setAccessible(true);
        ObjectIntIdentityMap map = (ObjectIntIdentityMap) numbers.get(Item.itemRegistry);
        int id = 30100;
        for (Item item : new Item[] { sword, gem, iron, battery, kits }) map.func_148746_a(item, id++);
    }

    private static ItemStack kit(RepairKit kit) {
        return new ItemStack(kits, 1, kit.ordinal());
    }

    private static AnvilWork plan(ItemStack left, ItemStack right, int points) {
        return AnvilWork.plan(left, right, null, points, false);
    }

    @Test
    public void levelsAndKitsAreInTheSameOrder() {
        assertEquals(RepairLevel.values().length, RepairKit.values().length);
        for (RepairLevel level : RepairLevel.values()) assertTrue(
            RepairKit.of(level)
                .repairs(level));
        assertFalse(RepairKit.STONE.repairs(RepairLevel.IRON));
        assertTrue(RepairKit.NETHERITE.repairs(RepairLevel.WOOD));
        assertFalse(RepairKit.NETHERITE.repairs(null));
    }

    @Test
    public void weakKitsDoNotRepairIron() {
        for (RepairKit kit : new RepairKit[] { RepairKit.WOODEN, RepairKit.STONE }) {
            AnvilWork work = plan(new ItemStack(sword, 1, 100), kit(kit), 0);
            assertNull(work.output);
            assertEquals(Problem.WEAK_KIT, work.problem);
            assertEquals(RepairLevel.IRON, work.level);
        }
        assertNotNull(plan(new ItemStack(sword, 1, 100), kit(RepairKit.IRON), 0).output);
    }

    @Test
    public void thePlayerChoosesHowMuch() {
        ItemStack worn = new ItemStack(sword, 1, 200);
        assertEquals(0, plan(worn, kit(RepairKit.IRON), 0).output.getItemDamage());
        AnvilWork part = plan(worn, kit(RepairKit.IRON), 50);
        assertEquals(150, part.output.getItemDamage());
        assertEquals(50, part.points);
        assertEquals(200, part.mostPoints);
        assertEquals(199, plan(worn, kit(RepairKit.IRON), 1).output.getItemDamage());
        assertEquals("no more than useful", 200, plan(worn, kit(RepairKit.IRON), 100000).points);
        assertEquals("the item itself stays", 200, worn.getItemDamage());
    }

    @Test
    public void kitsLoseOnlyWhatWasUsed() {
        ItemStack kit = kit(RepairKit.IRON);
        assertEquals(750, ItemRepairKit.getPoints(kit));
        ItemStack used = ItemRepairKit.use(kit, 700);
        assertEquals(50, ItemRepairKit.getPoints(used));
        assertEquals("not more than the kit has", 50, plan(new ItemStack(sword, 1, 200), used, 0).points);
        assertNull(ItemRepairKit.use(used, 50));
        assertEquals(750, ItemRepairKit.getPoints(kit));
    }

    @Test
    public void nothingToRepair() {
        assertEquals(Problem.NOT_DAMAGED, plan(new ItemStack(sword), kit(RepairKit.IRON), 0).problem);
        assertEquals(Problem.NO_KIT_WORKS, plan(new ItemStack(battery, 1, 50), kit(RepairKit.NETHERITE), 0).problem);
        assertNull(
            "a name does not use up the kit",
            AnvilWork.plan(new ItemStack(sword), kit(RepairKit.IRON), "Name", 0, false).output);
    }

    /** Things of mods that no kit repairs must not become impossible to repair. */
    @Test
    public void withoutAKitTheMaterialRepairs() {
        AnvilWork work = plan(new ItemStack(battery, 1, 60), new ItemStack(gem, 9), 0);
        assertEquals(3, work.used);
        assertEquals(0, work.output.getItemDamage());
        assertEquals(Problem.NEEDS_KIT, plan(new ItemStack(sword, 1, 60), new ItemStack(iron, 9), 0).problem);
    }

    @Test
    public void dearThingsCostMore() {
        int most = 1561;
        int gemPrice = plan(new ItemStack(gem, 1, most - 1), kit(RepairKit.DIAMOND), 0).cost;
        int swordPrice = plan(new ItemStack(sword, 1, sword.getMaxDamage() - 1), kit(RepairKit.DIAMOND), 0).cost;
        assertTrue(gemPrice > swordPrice);
        assertTrue(plan(new ItemStack(gem, 1, most - 1), kit(RepairKit.DIAMOND), most / 4).cost < gemPrice);
        ItemStack enchanted = new ItemStack(gem, 1, most - 1);
        enchant(enchanted, Enchantment.sharpness, 5);
        enchant(enchanted, Enchantment.unbreaking, 3);
        assertTrue(plan(enchanted, kit(RepairKit.DIAMOND), 0).cost > gemPrice);
    }

    @Test
    public void joiningAddsDurabilityAndEnchantments() {
        ItemStack left = new ItemStack(sword, 1, 200);
        ItemStack right = new ItemStack(sword, 1, 200);
        enchant(left, Enchantment.sharpness, 3);
        enchant(right, Enchantment.sharpness, 3);
        AnvilWork work = plan(left, right, 0);
        assertEquals(sword.getMaxDamage() - 50 - 50 - 30, work.output.getItemDamage());
        assertEquals(4, EnchantmentHelper.getEnchantmentLevel(Enchantment.sharpness.effectId, work.output));
        assertTrue(work.cost > 0);
    }

    @Test
    public void enchantmentsThatDoNotFitAreLeftOut() {
        ItemStack left = new ItemStack(sword);
        ItemStack right = new ItemStack(sword);
        enchant(left, Enchantment.sharpness, 3);
        enchant(right, Enchantment.smite, 3);
        AnvilWork work = plan(left, right, 0);
        assertNull(work.output);
        assertEquals(Problem.CONFLICT, work.problem);
        assertEquals(Problem.USELESS, plan(new ItemStack(sword), new ItemStack(sword), 0).problem);
    }

    /** No limit, and the same work costs the same however often it was done. */
    @Test
    public void thePriceDoesNotGrow() {
        ItemStack stack = new ItemStack(gem, 1, 1000);
        int first = plan(stack, kit(RepairKit.DIAMOND), 0).cost;
        for (int i = 0; i < 50; i++) {
            ItemStack repaired = plan(stack, kit(RepairKit.DIAMOND), 0).output;
            assertEquals(0, repaired.getRepairCost());
            repaired.setItemDamage(1000);
            stack = repaired;
        }
        assertEquals(first, plan(stack, kit(RepairKit.DIAMOND), 0).cost);
        // Old items carry the penalty of the game.
        stack.setRepairCost(500);
        assertEquals(first, plan(stack, kit(RepairKit.DIAMOND), 0).cost);
    }

    @Test
    public void namesCostOneLevel() {
        AnvilWork work = AnvilWork.plan(new ItemStack(sword), null, "Excalibur", 0, false);
        assertEquals(1, work.cost);
        assertEquals("Excalibur", work.output.getDisplayName());
        ItemStack named = work.output;
        assertNull(AnvilWork.plan(named, null, "Excalibur", 0, false).output);
        AnvilWork unnamed = AnvilWork.plan(named, null, "", 0, false);
        assertFalse(unnamed.output.hasDisplayName());
    }

    private static void enchant(ItemStack stack, Enchantment enchantment, int level) {
        @SuppressWarnings("unchecked")
        Map<Integer, Integer> all = new HashMap<Integer, Integer>(EnchantmentHelper.getEnchantments(stack));
        all.put(enchantment.effectId, level);
        EnchantmentHelper.setEnchantments(all, stack);
    }
}
