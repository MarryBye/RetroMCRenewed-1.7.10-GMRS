package com.marrybye.retromcrenewed.modules.armorstand;

import net.minecraft.block.BlockDispenser;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.marrybye.retromcrenewed.common.registry.ModEntityRegistry;
import com.marrybye.retromcrenewed.core.Module;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** The armour stand with poses, arms and all the data of 26.4. */
public class ArmorStandModule extends Module {

    public static Item armorStand;

    public ArmorStandModule() {
        super("armorstand");
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        armorStand = new ItemArmorStand();
        GameRegistry.registerItem(armorStand, "armor_stand");
        ModEntityRegistry.register(EntityArmorStand.class, "armor_stand", 160, 3, true);
        BlockDispenser.dispenseBehaviorRegistry.putObject(armorStand, new DispenseArmorStand());
        GameRegistry.addRecipe(
            new ItemStack(armorStand),
            "///",
            " / ",
            "/_/",
            '/',
            Items.stick,
            '_',
            // Its texture is that of the smooth stone slab.
            new ItemStack(Blocks.stone_slab, 1, 0));
    }
}
