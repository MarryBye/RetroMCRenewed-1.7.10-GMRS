package com.marrybye.retromcrenewed.modules.materials.item;

import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;

import com.marrybye.retromcrenewed.common.item.OreNames;

/** The tools of 1.7.10, repaired with every ingot of their metal, also of other mods. */
public final class MaterialTools {

    private MaterialTools() {}

    public static final class Sword extends ItemSword {

        private final String ingot;

        public Sword(ToolMaterial material, String ingot) {
            super(material);
            this.ingot = ingot;
        }

        @Override
        public boolean getIsRepairable(ItemStack tool, ItemStack material) {
            return OreNames.is(material, this.ingot);
        }
    }

    public static final class Shovel extends ItemSpade {

        private final String ingot;

        public Shovel(ToolMaterial material, String ingot) {
            super(material);
            this.ingot = ingot;
        }

        @Override
        public boolean getIsRepairable(ItemStack tool, ItemStack material) {
            return OreNames.is(material, this.ingot);
        }
    }

    public static final class Pickaxe extends ItemPickaxe {

        private final String ingot;

        public Pickaxe(ToolMaterial material, String ingot) {
            super(material);
            this.ingot = ingot;
        }

        @Override
        public boolean getIsRepairable(ItemStack tool, ItemStack material) {
            return OreNames.is(material, this.ingot);
        }
    }

    public static final class Axe extends ItemAxe {

        private final String ingot;

        public Axe(ToolMaterial material, String ingot) {
            super(material);
            this.ingot = ingot;
        }

        @Override
        public boolean getIsRepairable(ItemStack tool, ItemStack material) {
            return OreNames.is(material, this.ingot);
        }
    }

    public static final class Hoe extends ItemHoe {

        private final String ingot;

        public Hoe(ToolMaterial material, String ingot) {
            super(material);
            this.ingot = ingot;
        }

        @Override
        public boolean getIsRepairable(ItemStack tool, ItemStack material) {
            return OreNames.is(material, this.ingot);
        }
    }
}
