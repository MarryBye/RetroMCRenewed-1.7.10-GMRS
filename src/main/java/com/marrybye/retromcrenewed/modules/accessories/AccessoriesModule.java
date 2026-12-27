package com.marrybye.retromcrenewed.modules.accessories;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.slots.HeldSlots;
import com.marrybye.retromcrenewed.common.slots.StorageSpec;
import com.marrybye.retromcrenewed.common.slots.StorageTrinkets;
import com.marrybye.retromcrenewed.core.Module;
import com.marrybye.retromcrenewed.modules.accessories.baubles.Baubles;
import com.marrybye.retromcrenewed.modules.accessories.item.ItemSatchel;
import com.marrybye.retromcrenewed.modules.accessories.network.AccessoriesNetwork;
import com.marrybye.retromcrenewed.modules.materials.MaterialItems;
import com.marrybye.retromcrenewed.modules.nature.item.ItemSpyglass;
import com.marrybye.retromcrenewed.modules.potions.Arrows;
import com.marrybye.retromcrenewed.modules.workstations.recipe.SmithingRecipes;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Armour that is only looked at, and things that are worn beside it, in the inventory of the game. */
public class AccessoriesModule extends Module {

    private static AccessoriesModule instance;

    public AccessoriesModule() {
        super("accessories");
        instance = this;
    }

    public static AccessoriesModule get() {
        return instance;
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        AccessoriesConfig.FILE.load(event.getModConfigurationDirectory());
        AccessoryItems.init();
        SmithingRecipes.add(new SatchelUpgrade());
        CarriedLight.init();
        AccessoriesNetwork.init();
        HeldSlots.init();
        registerStorageTrinkets();
        Baubles.init();
        Arrows.setStore(new Quiver());
        ItemSpyglass.setWorn(
            player -> PlayerAccessories.get(player)
                .isScoping());
        AccessoriesEvents events = new AccessoriesEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance()
            .bus()
            .register(events);
    }

    private static void registerStorageTrinkets() {
        StorageTrinkets.register(
            StorageSpec.builder("quiver")
                .labelKey("item.retromcrenewed.quiver.name")
                .defaultIcon(() -> new ItemStack(Items.arrow))
                .useDefaultIconWhenEquipped(true)
                .matcher(stack -> stack.getItem() == AccessoryItems.quiver)
                .itemFilter(Arrows::isArrow)
                .specificFilter(Arrows::isArrow)
                .stowPriority(100)
                .slotLimit(Quiver.MAX_SLOTS)
                .itemLimit(Quiver.CAPACITY)
                .columns(6)
                .progressiveSlots(true)
                .autoPickup(false, false)
                .build());
        StorageTrinkets.register(
            StorageSpec.builder("bundle")
                .labelKey("item.retromcrenewed.bundle.name")
                .defaultIcon(() -> new ItemStack(AccessoryItems.bundle, 1, 0))
                .matcher(stack -> stack.getItem() == AccessoryItems.bundle)
                .stowPriority(20)
                .slotLimit(3)
                .columns(3)
                .autoPickup(true, true)
                .build());
        StorageTrinkets.register(
            StorageSpec.builder("satchel")
                .labelKey("item.retromcrenewed.satchel.name")
                .defaultIcon(() -> new ItemStack(AccessoryItems.satchel, 1, 0))
                .matcher(stack -> stack.getItem() == AccessoryItems.satchel)
                .stowPriority(10)
                .slotLimit(stack -> ItemSatchel.getSlotCount(ItemSatchel.getTier(stack)))
                .columns(9)
                .autoPickup(true, true)
                .build());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        GameRegistry
            .addRecipe(new ShapedOreRecipe(AccessoryItems.belt, "LLL", "LIL", 'L', Items.leather, 'I', "ingotIron"));
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                AccessoryItems.quiver,
                "SLL",
                "SAL",
                "SLL",
                'S',
                Items.string,
                'L',
                Items.leather,
                'A',
                Items.arrow));
        GameRegistry
            .addShapedRecipe(new ItemStack(AccessoryItems.bundle), "-", "#", '-', Items.string, '#', Items.leather);
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                AccessoryItems.satchel,
                "SLS",
                "LCL",
                "LIL",
                'S',
                Items.string,
                'L',
                Items.leather,
                'C',
                Blocks.chest,
                'I',
                "ingotIron"));
        for (ChestTier tier : ChestTier.values()) {
            // As for chests, but of leather.
            Object corner = tier == ChestTier.NETHERITE ? ChestTier.DIAMOND.material : tier.material;
            Object middle = tier == ChestTier.NETHERITE ? MaterialItems.netheriteUpgrade : Items.leather;
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    new ItemStack(AccessoryItems.satchelTemplate, 1, tier.ordinal()),
                    "#L#",
                    "LXL",
                    "#L#",
                    '#',
                    corner,
                    'L',
                    Items.leather,
                    'X',
                    middle));
        }
        GameRegistry.addRecipe(new RecipeDyeBundle());
        RecipeSorter.register(
            "retromcrenewed:dye_bundle",
            RecipeDyeBundle.class,
            RecipeSorter.Category.SHAPELESS,
            "after:minecraft:shapeless");
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        AccessoryItems.findBaubles();
    }

    /** The player with this entity id in the world of this client. */
    public EntityPlayer findPlayer(int id) {
        return null;
    }

    /** Whether this is the player at this computer. */
    public boolean isUser(EntityPlayer player) {
        return false;
    }
}
