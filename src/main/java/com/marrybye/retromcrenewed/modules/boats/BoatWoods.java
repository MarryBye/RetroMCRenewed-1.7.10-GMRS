package com.marrybye.retromcrenewed.modules.boats;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.BlockDispenser;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.registry.GameRegistry;

/** The kinds of wood that boats are made of. Modules with new wood add theirs before the recipes are made. */
public final class BoatWoods {

    public static final class Wood {

        public final String name;
        /** A flat one, as of bamboo. */
        public final boolean raft;
        public final Item boat;
        public final Item chestBoat;
        private final ItemStack planks;

        private Wood(String name, boolean raft, ItemStack planks) {
            String suffix = raft ? "_raft" : "_boat";
            this.name = name;
            this.raft = raft;
            this.planks = planks;
            // The oak boat is the boat of 1.7.10.
            this.boat = name.equals("oak") ? Items.boat : register(name + suffix, false);
            this.chestBoat = register(name + "_chest" + suffix, true);
        }

        private Item register(String item, boolean chest) {
            ItemModernBoat boat = new ItemModernBoat(item, this, chest);
            GameRegistry.registerItem(boat, item);
            BlockDispenser.dispenseBehaviorRegistry.putObject(boat, new DispenseBoat(this, chest));
            return boat;
        }
    }

    private static final List<Wood> WOODS = new ArrayList<>();
    private static final String[] VANILLA = { "oak", "spruce", "birch", "jungle", "acacia", "dark_oak" };

    private BoatWoods() {}

    static void init() {
        for (int meta = 0; meta < VANILLA.length; ++meta) {
            add(VANILLA[meta], false, new ItemStack(Blocks.planks, 1, meta));
        }
    }

    public static void add(String name, boolean raft, ItemStack planks) {
        WOODS.add(new Wood(name, raft, planks));
    }

    /** Oak for a name from a mod that is gone. */
    public static Wood get(String name) {
        for (Wood wood : WOODS) {
            if (wood.name.equals(name)) return wood;
        }
        return oak();
    }

    public static Wood oak() {
        return WOODS.get(0);
    }

    /** Planks of other mods still make the oak boat, by the recipe of 1.7.10. */
    static void addRecipes() {
        for (Wood wood : WOODS) {
            GameRegistry.addRecipe(new ItemStack(wood.boat), "# #", "###", '#', wood.planks);
            GameRegistry.addShapelessRecipe(new ItemStack(wood.chestBoat), wood.boat, Blocks.chest);
        }
    }
}
