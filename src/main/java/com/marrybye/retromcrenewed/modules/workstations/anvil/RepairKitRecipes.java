package com.marrybye.retromcrenewed.modules.workstations.anvil;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import com.marrybye.retromcrenewed.common.item.ModernItems;

import cpw.mods.fml.common.registry.GameRegistry;

/** Four pieces of the material around string, on leather. The first kits get by without leather. */
public final class RepairKitRecipes {

    private RepairKitRecipes() {}

    public static void init() {
        add(RepairKit.WOODEN, "plankWood", "stickWood");
        add(RepairKit.STONE, "cobblestone", "stickWood");
        add(RepairKit.IRON, "ingotIron", Items.leather);
        add(RepairKit.GOLDEN, "ingotGold", Items.leather);
        add(RepairKit.DIAMOND, "gemDiamond", Items.leather);
        ItemStack netherite = ModernItems.find("netherite_ingot", 1);
        if (netherite != null) GameRegistry.addRecipe(new DiamondKitUpgrade(netherite));
    }

    private static void add(RepairKit kit, Object material, Object base) {
        GameRegistry
            .addRecipe(new ShapedOreRecipe(get(kit), "MSM", "MBM", 'M', material, 'S', Items.string, 'B', base));
    }

    static ItemStack get(RepairKit kit) {
        return ModernItems.find(kit.getItemName(), 1);
    }

    /** Only from a whole kit, or a nearly empty one would become new. */
    private static final class DiamondKitUpgrade extends ShapelessOreRecipe {

        DiamondKitUpgrade(ItemStack netherite) {
            super(get(RepairKit.NETHERITE), get(RepairKit.DIAMOND), netherite);
        }

        @Override
        public boolean matches(net.minecraft.inventory.InventoryCrafting grid, net.minecraft.world.World world) {
            if (!super.matches(grid, world)) return false;
            for (int i = 0; i < grid.getSizeInventory(); i++) {
                ItemStack stack = grid.getStackInSlot(i);
                RepairKit kit = ItemRepairKit.getKit(stack);
                if (kit != null && ItemRepairKit.getPoints(stack) < kit.points) return false;
            }
            return true;
        }
    }
}
