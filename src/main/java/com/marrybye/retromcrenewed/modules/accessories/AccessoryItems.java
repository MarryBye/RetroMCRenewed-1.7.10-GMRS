package com.marrybye.retromcrenewed.modules.accessories;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.item.FireproofItems;
import com.marrybye.retromcrenewed.modules.accessories.baubles.Baubles;
import com.marrybye.retromcrenewed.modules.accessories.item.ItemBelt;
import com.marrybye.retromcrenewed.modules.accessories.item.ItemBundle;
import com.marrybye.retromcrenewed.modules.accessories.item.ItemQuiver;
import com.marrybye.retromcrenewed.modules.accessories.item.ItemSatchel;
import com.marrybye.retromcrenewed.modules.accessories.item.ItemSatchelTemplate;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;
import com.marrybye.retromcrenewed.modules.building.block.BlockLantern;
import com.marrybye.retromcrenewed.modules.nature.NatureItems;

import cpw.mods.fml.common.registry.GameRegistry;

/** Which items can be worn. */
public final class AccessoryItems {

    /** Metadata values that are asked for their type. */
    private static final int MAX_META = 32;

    public static Item belt;
    public static Item quiver;
    public static Item bundle;
    public static Item satchel;
    public static Item satchelTemplate;

    /** An item for each type of Baubles that has any. */
    private static final Map<String, ItemStack> BAUBLES = new HashMap<>();

    private AccessoryItems() {}

    static void init() {
        belt = register(new ItemBelt(), "belt");
        quiver = register(new ItemQuiver(), "quiver");
        bundle = register(new ItemBundle(), "bundle");
        satchel = register(new ItemSatchel(), "satchel");
        satchelTemplate = register(new ItemSatchelTemplate(), "satchel_smithing_template")
            .setCreativeTab(CreativeTabs.tabMaterials);
        FireproofItems.add(stack -> isSatchel(stack) && ItemSatchel.getTier(stack) == ChestTier.NETHERITE);
    }

    private static Item register(Item item, String name) {
        item.setUnlocalizedName("retromcrenewed." + name)
            .setTextureName("retromcrenewed:" + name);
        GameRegistry.registerItem(item, name);
        return item;
    }

    /** After all mods have registered their items. */
    static void findBaubles() {
        for (Object entry : Item.itemRegistry) {
            Item item = (Item) entry;
            for (int meta = 0; meta < (item.getHasSubtypes() ? MAX_META : 1); meta++) {
                ItemStack stack = new ItemStack(item, 1, meta);
                String[] types;
                try {
                    types = Baubles.getTypes(stack);
                } catch (RuntimeException e) {
                    // The item does not have so many variants.
                    break;
                }
                if (types == null) break;
                for (String type : types) BAUBLES.putIfAbsent(type, stack);
            }
        }
    }

    public static boolean hasBaubles(String type) {
        return BAUBLES.containsKey(type) || "universal".equals(type) && !BAUBLES.isEmpty();
    }

    /** What an empty slot of ours shows. */
    public static ItemStack getExample(String type) {
        return switch (type) {
            case "spyglass" -> new ItemStack(NatureItems.spyglass);
            case "quiver" -> new ItemStack(quiver);
            case "clock" -> new ItemStack(Items.clock);
            case "belt" -> new ItemStack(belt);
            case "left_bundle", "right_bundle" -> new ItemStack(bundle);
            case "satchel" -> new ItemStack(satchel);
            case "lantern" -> ModernBlocks.getStack("lantern", 1);
            default -> null;
        };
    }

    public static ItemStack getBauble(String type) {
        return BAUBLES.get(type);
    }

    public static boolean isSpyglass(ItemStack stack) {
        return stack.getItem() == NatureItems.spyglass;
    }

    public static boolean isQuiver(ItemStack stack) {
        return stack.getItem() == quiver;
    }

    public static boolean isClock(ItemStack stack) {
        return stack.getItem() == Items.clock;
    }

    public static boolean isBelt(ItemStack stack) {
        return stack.getItem() == belt;
    }

    public static boolean isBundle(ItemStack stack) {
        return stack.getItem() == bundle;
    }

    public static boolean isSatchel(ItemStack stack) {
        return stack.getItem() == satchel;
    }

    public static boolean isLantern(ItemStack stack) {
        return Block.getBlockFromItem(stack.getItem()) instanceof BlockLantern;
    }
}
