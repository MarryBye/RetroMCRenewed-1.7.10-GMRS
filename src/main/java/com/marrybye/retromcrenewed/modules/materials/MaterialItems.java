package com.marrybye.retromcrenewed.modules.materials;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.marrybye.retromcrenewed.common.item.FireproofItems;
import com.marrybye.retromcrenewed.common.item.ItemSimple;
import com.marrybye.retromcrenewed.common.item.ItemSmithingTemplate;
import com.marrybye.retromcrenewed.common.item.Materials;
import com.marrybye.retromcrenewed.modules.materials.item.ItemMaterialArmor;
import com.marrybye.retromcrenewed.modules.materials.item.ItemModernDye;
import com.marrybye.retromcrenewed.modules.materials.item.MaterialTools;

import cpw.mods.fml.common.registry.GameRegistry;

public final class MaterialItems {

    private static final String COPPER_INGOT = "ingotCopper";
    private static final String NETHERITE_INGOT = "ingotNetherite";

    public static Item ironNugget;
    public static Item copperIngot;
    public static Item copperNugget;
    public static Item netheriteScrap;
    public static Item netheriteIngot;
    public static Item netheriteUpgrade;
    public static Item copperHorseArmor;
    public static Item netheriteHorseArmor;
    public static Set copper;
    public static Set netherite;

    /** What is made of one metal; armour from the helmet to the boots. */
    public static final class Set {

        public final Item sword;
        public final Item shovel;
        public final Item pickaxe;
        public final Item axe;
        public final Item hoe;
        public final Item[] armor = new Item[4];

        private Set(String name, ToolMaterial tools, ArmorMaterial armorMaterial, float knockbackResistance,
            String ingot) {
            this.sword = register(name + "_sword", new MaterialTools.Sword(tools, ingot), CreativeTabs.tabCombat);
            this.shovel = register(name + "_shovel", new MaterialTools.Shovel(tools, ingot), CreativeTabs.tabTools);
            this.pickaxe = register(name + "_pickaxe", new MaterialTools.Pickaxe(tools, ingot), CreativeTabs.tabTools);
            this.axe = register(name + "_axe", new MaterialTools.Axe(tools, ingot), CreativeTabs.tabTools);
            this.hoe = register(name + "_hoe", new MaterialTools.Hoe(tools, ingot), CreativeTabs.tabTools);
            String[] pieces = { "helmet", "chestplate", "leggings", "boots" };
            for (int type = 0; type < pieces.length; ++type) {
                this.armor[type] = register(
                    name + "_" + pieces[type],
                    new ItemMaterialArmor(armorMaterial, type, name, ingot, knockbackResistance),
                    CreativeTabs.tabCombat);
            }
        }

        public Item[] all() {
            return new Item[] { this.sword, this.shovel, this.pickaxe, this.axe, this.hoe, this.armor[0], this.armor[1],
                this.armor[2], this.armor[3] };
        }
    }

    private MaterialItems() {}

    static void init() {
        ironNugget = material("iron_nugget", "nuggetIron");
        copperIngot = material("copper_ingot", COPPER_INGOT);
        copperNugget = material("copper_nugget", "nuggetCopper");
        netheriteScrap = material("netherite_scrap", "scrapNetherite");
        netheriteIngot = material("netherite_ingot", NETHERITE_INGOT);
        netheriteUpgrade = register(
            "netherite_upgrade_smithing_template",
            new ItemSmithingTemplate(
                "netherite_upgrade",
                new String[] { "helmet", "sword", "chestplate", "pickaxe", "leggings", "axe", "boots", "hoe", "shovel",
                    "spear" },
                new String[] { "ingot" }),
            CreativeTabs.tabMaterials);
        copper = new Set("copper", Materials.COPPER_TOOLS, Materials.COPPER_ARMOR, 0, COPPER_INGOT);
        netherite = new Set("netherite", Materials.NETHERITE_TOOLS, Materials.NETHERITE_ARMOR, 0.1F, NETHERITE_INGOT);
        copperHorseArmor = register("copper_horse_armor", new Item().setMaxStackSize(1), CreativeTabs.tabMisc);
        netheriteHorseArmor = register("netherite_horse_armor", new Item().setMaxStackSize(1), CreativeTabs.tabMisc);
        FireproofItems.add(netheriteScrap, netheriteIngot, netheriteHorseArmor);
        FireproofItems.add(netherite.all());
        new ItemModernDye();
    }

    private static Item material(String name, String ore) {
        Item item = new ItemSimple(name, CreativeTabs.tabMaterials);
        GameRegistry.registerItem(item, name);
        OreDictionary.registerOre(ore, new ItemStack(item));
        return item;
    }

    private static Item register(String name, Item item, CreativeTabs tab) {
        item.setUnlocalizedName("retromcrenewed." + name)
            .setTextureName("retromcrenewed:" + name)
            .setCreativeTab(tab);
        GameRegistry.registerItem(item, name);
        return item;
    }
}
