package com.marrybye.retromcrenewed.modules.workstations.anvil;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.api.repair.RepairLevel;
import com.marrybye.retromcrenewed.api.repair.RepairableItems;
import com.marrybye.retromcrenewed.common.item.Materials;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationsConfig;
import com.marrybye.retromcrenewed.modules.workstations.WorkstationsModule;

import cpw.mods.fml.common.registry.GameData;

/** Finds the least kit for a thing, also for those of mods that know nothing of kits. */
public final class RepairLevels {

    private static final Map<String, RepairLevel> BY_MATERIAL = new HashMap<>();
    static {
        put(RepairLevel.WOOD, "plankWood", "logWood", "stickWood", "itemLeather", "materialLeather");
        put(RepairLevel.STONE, "cobblestone", "stone", "ingotCopper", "ingotTin");
        put(RepairLevel.IRON, "ingotIron", "ingotBronze", "ingotSilver", "ingotLead");
        put(RepairLevel.GOLD, "ingotGold", "ingotElectrum");
        put(RepairLevel.DIAMOND, "gemDiamond", "ingotSteel", "gemRuby", "gemSapphire", "gemPeridot");
        put(RepairLevel.NETHERITE, "ingotNetherite");
    }

    /** Things of ours and of the game that have no material. */
    private static final Map<String, RepairLevel> BY_NAME = new HashMap<>();
    static {
        BY_NAME.put("shield", RepairLevel.IRON);
        BY_NAME.put("crossbow", RepairLevel.IRON);
        BY_NAME.put("turtle_helmet", RepairLevel.IRON);
        BY_NAME.put("wolf_armor", RepairLevel.IRON);
        BY_NAME.put("trident", RepairLevel.DIAMOND);
        BY_NAME.put("elytra", RepairLevel.DIAMOND);
    }

    /** What was found, null included. The level of an item never changes while the game runs. */
    private static final Map<Item, RepairLevel> FOUND = new IdentityHashMap<>();
    private static boolean optionsRead;

    private RepairLevels() {}

    private static void put(RepairLevel level, String... names) {
        for (String name : names) BY_MATERIAL.put(name, level);
    }

    /** Null if no kit repairs it. */
    public static RepairLevel of(ItemStack stack) {
        if (stack == null || !stack.isItemStackDamageable()) return null;
        if (!optionsRead) readOptions();
        Item item = stack.getItem();
        if (RepairableItems.isSet(item)) return RepairableItems.get(item);
        return FOUND.computeIfAbsent(item, RepairLevels::find);
    }

    private static void readOptions() {
        optionsRead = true;
        for (String line : WorkstationsConfig.repairLevels) {
            String[] parts = line.split("=");
            Item item = parts.length == 2 ? GameData.getItemRegistry()
                .getObject(parts[0].trim()) : null;
            if (item == null) {
                if (!line.trim()
                    .isEmpty()) WorkstationsModule.LOG.warn("No such item for a repair kit: {}", line);
                continue;
            }
            String name = parts[1].trim()
                .toUpperCase(Locale.ROOT);
            try {
                RepairableItems.set(item, name.equals("NONE") ? null : RepairLevel.valueOf(name));
            } catch (IllegalArgumentException e) {
                WorkstationsModule.LOG.warn("No such repair kit: {}", line);
            }
        }
    }

    private static RepairLevel find(Item item) {
        for (Map.Entry<String, RepairLevel> named : BY_NAME.entrySet())
            if (ModernItems.is(new ItemStack(item), named.getKey())) return named.getValue();
        // Its damage means something else, like the charge of an electric tool.
        if (!item.isRepairable()) return null;
        ToolMaterial tool = Materials.ofTool(item);
        if (tool != null) return ofTool(tool);
        if (item instanceof ItemArmor armor) return ofArmor(armor.getArmorMaterial());
        if (item instanceof ItemBow || item instanceof ItemFishingRod || item == Items.carrot_on_a_stick)
            return RepairLevel.WOOD;
        if (item == Items.shears || item == Items.flint_and_steel) return RepairLevel.IRON;
        RepairLevel known = byRepair(item);
        return known != null ? known : byDurability(item.getMaxDamage());
    }

    /** What the anvil of the game takes for it. */
    private static RepairLevel byRepair(Item item) {
        ItemStack stack = new ItemStack(item);
        ItemStack[] materials = { new ItemStack(Items.leather), new ItemStack(Blocks.planks),
            new ItemStack(Blocks.cobblestone), new ItemStack(Items.iron_ingot), new ItemStack(Items.gold_ingot),
            new ItemStack(Items.diamond), ModernItems.find("netherite_ingot", 1) };
        for (ItemStack material : materials)
            if (material != null && item.getIsRepairable(stack, material)) return ofMaterial(material);
        return null;
    }

    static RepairLevel ofTool(ToolMaterial material) {
        if (material == ToolMaterial.GOLD) return RepairLevel.GOLD;
        RepairLevel known = ofMaterial(material.getRepairItemStack());
        if (known != null) return known;
        return RepairLevel.values()[switch (material.getHarvestLevel()) {
            case 0 -> 0;
            case 1 -> 1;
            case 2 -> 2;
            case 3 -> 4;
            default -> material.getHarvestLevel() < 0 ? 0 : 5;
        }];
    }

    static RepairLevel ofArmor(ArmorMaterial material) {
        if (material == ArmorMaterial.GOLD) return RepairLevel.GOLD;
        RepairLevel known = ofMaterial(
            material.func_151685_b() == null ? null : new ItemStack(material.func_151685_b()));
        if (known != null) return known;
        // Armour of other mods is mostly made of the same as their tools, which tell more.
        for (ToolMaterial tool : ToolMaterial.values()) if (tool.name()
            .equals(material.name()) && tool != ToolMaterial.IRON) return ofTool(tool);
        // The helmet has eleven times the factor of the material: 5 for leather, 15 for iron, 33 for diamond.
        int factor = material.getDurability(0) / 11;
        return factor <= 5 ? RepairLevel.WOOD
            : factor < 12 ? RepairLevel.STONE
                : factor < 26 ? RepairLevel.IRON : factor <= 33 ? RepairLevel.DIAMOND : RepairLevel.NETHERITE;
    }

    /** Null if the material is not one that everybody knows. */
    private static RepairLevel ofMaterial(ItemStack material) {
        if (material == null || material.getItem() == null) return null;
        if (material.getItem() == Items.leather) return RepairLevel.WOOD;
        for (int id : net.minecraftforge.oredict.OreDictionary.getOreIDs(material)) {
            RepairLevel level = BY_MATERIAL.get(net.minecraftforge.oredict.OreDictionary.getOreName(id));
            if (level != null) return level;
        }
        return null;
    }

    static RepairLevel byDurability(int durability) {
        return durability <= 100 ? RepairLevel.WOOD
            : durability <= 200 ? RepairLevel.STONE
                : durability <= 700 ? RepairLevel.IRON
                    : durability <= 1800 ? RepairLevel.DIAMOND : RepairLevel.NETHERITE;
    }
}
