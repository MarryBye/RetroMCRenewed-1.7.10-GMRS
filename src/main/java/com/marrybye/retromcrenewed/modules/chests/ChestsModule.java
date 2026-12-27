package com.marrybye.retromcrenewed.modules.chests;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.item.FireproofItems;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.common.item.ModernItems;
import com.marrybye.retromcrenewed.common.recipe.SmithingRecipes;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.chests.block.BlockMetalChest;
import com.marrybye.retromcrenewed.modules.chests.block.TileEntityMetalChest;
import com.marrybye.retromcrenewed.modules.chests.item.ItemChestTemplate;
import com.marrybye.retromcrenewed.modules.copper.CopperBlocks;
import com.marrybye.retromcrenewed.modules.end.block.BlockShulkerBox;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Chests that become larger at the smithing table: of copper, gold, iron, diamond and netherite. */
public class ChestsModule extends Module {

    public static Block chest;
    public static Item template;

    public ChestsModule() {
        super("chests");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        chest = GameRegistry.registerBlock(new BlockMetalChest(), ItemBlockVariants.class, "metal_chest");
        GameRegistry.registerTileEntity(TileEntityMetalChest.class, RetroMCRenewed.MODID + ":metal_chest");
        template = new ItemChestTemplate().setUnlocalizedName("retromcrenewed.chest_smithing_template")
            .setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(template, "chest_smithing_template");
        FireproofItems.add(
            stack -> BlockShulkerBox.isBox(stack) ? BlockShulkerBox.getTier(stack) == ChestTier.NETHERITE
                : stack.getItem() == Item.getItemFromBlock(chest)
                    && stack.getItemDamage() == ChestTier.NETHERITE.ordinal());
        for (ChestTier tier : ChestTier.values()) tier.setChest(
            tier == ChestTier.COPPER ? CopperBlocks.chest.getStack(0, 1) : new ItemStack(chest, 1, tier.ordinal()));
        ChestTier.setChests(ChestUpgrade::getSlots);
        SmithingRecipes.add(new ChestUpgrade());
        MinecraftForge.EVENT_BUS.register(new VehicleUpgrade());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        for (ChestTier tier : ChestTier.values()) {
            // Netherite is dear enough with the ingot that the smithing table takes.
            Object corner = tier == ChestTier.NETHERITE ? ChestTier.DIAMOND.material : tier.material;
            Object middle = tier == ChestTier.NETHERITE ? ModernItems.getItem("netherite_upgrade_smithing_template")
                : "plankWood";
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(template, 1, tier.ordinal()),
                    "#P#",
                    "PXP",
                    "#P#",
                    '#',
                    corner,
                    'P',
                    "plankWood",
                    'X',
                    middle));
        }
    }
}
