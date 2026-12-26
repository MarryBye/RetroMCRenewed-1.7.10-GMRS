package com.marrybye.retromcrenewed.modules.potions;

import net.minecraft.block.BlockDispenser;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.oredict.RecipeSorter;

import com.marrybye.retromcrenewed.common.item.ItemSimple;
import com.marrybye.retromcrenewed.modules.potions.entity.EntityLingeringPotion;
import com.marrybye.retromcrenewed.modules.potions.item.ItemLingeringPotion;
import com.marrybye.retromcrenewed.modules.potions.item.ItemTippedArrow;

import cpw.mods.fml.common.registry.GameRegistry;

public final class PotionItems {

    public static Item dragonBreath;
    public static Item lingeringPotion;
    public static Item tippedArrow;
    public static Item spectralArrow;

    private static final class Ingredient extends ItemSimple {

        Ingredient(String name) {
            super(name, CreativeTabs.tabBrewing);
        }

        /** Only so that the brewing stand takes it. */
        @Override
        public String getPotionEffect(ItemStack stack) {
            return "";
        }
    }

    private PotionItems() {}

    static void init() {
        dragonBreath = new Ingredient("dragon_breath");
        dragonBreath.setContainerItem(Items.glass_bottle);
        GameRegistry.registerItem(dragonBreath, "dragon_breath");
        lingeringPotion = new ItemLingeringPotion();
        GameRegistry.registerItem(lingeringPotion, "lingering_potion");
        tippedArrow = new ItemTippedArrow();
        GameRegistry.registerItem(tippedArrow, "tipped_arrow");
        spectralArrow = new ItemSimple("spectral_arrow", CreativeTabs.tabCombat);
        GameRegistry.registerItem(spectralArrow, "spectral_arrow");
        dispense(tippedArrow);
        dispense(spectralArrow);
        BlockDispenser.dispenseBehaviorRegistry.putObject(lingeringPotion, new Thrower());
    }

    static void addRecipes() {
        GameRegistry.addRecipe(
            new ItemStack(spectralArrow, 2),
            " # ",
            "#X#",
            " # ",
            '#',
            Items.glowstone_dust,
            'X',
            Items.arrow);
        GameRegistry.addRecipe(new RecipeTippedArrow());
        RecipeSorter.register(
            "retromcrenewed:tipped_arrow",
            RecipeTippedArrow.class,
            RecipeSorter.Category.SHAPED,
            "after:minecraft:shaped");
    }

    /** Arrows with the effects of a potion of any kind. */
    public static ItemStack dipArrows(ItemStack potion, int count) {
        ItemStack arrows = new ItemStack(tippedArrow, count, potion.getItemDamage() & ~16384 | 8192);
        if (potion.hasTagCompound()) arrows.setTagCompound(
            (NBTTagCompound) potion.getTagCompound()
                .copy());
        return arrows;
    }

    /** Like vanilla arrows. The behaviour does not tell its projectile what the item was, so it remembers it. */
    private static void dispense(Item arrow) {
        BlockDispenser.dispenseBehaviorRegistry.putObject(arrow, new BehaviorProjectileDispense() {

            private ItemStack current;

            @Override
            public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
                this.current = stack.copy();
                return super.dispenseStack(source, stack);
            }

            @Override
            protected IProjectile getProjectileEntity(World world, IPosition position) {
                EntityArrow entity = new EntityArrow(world, position.getX(), position.getY(), position.getZ());
                entity.canBePickedUp = 1;
                Arrows.setItem(entity, this.current);
                return entity;
            }
        });
    }

    /** With the speed and the spread of the splash potion. */
    private static final class Thrower extends BehaviorProjectileDispense {

        private ItemStack current;

        @Override
        public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
            this.current = stack.copy();
            return super.dispenseStack(source, stack);
        }

        @Override
        protected IProjectile getProjectileEntity(World world, IPosition position) {
            return new EntityLingeringPotion(world, position.getX(), position.getY(), position.getZ(), this.current);
        }

        @Override
        protected float func_82498_a() {
            return super.func_82498_a() * 0.5F;
        }

        @Override
        protected float func_82500_b() {
            return super.func_82500_b() * 1.25F;
        }
    }
}
