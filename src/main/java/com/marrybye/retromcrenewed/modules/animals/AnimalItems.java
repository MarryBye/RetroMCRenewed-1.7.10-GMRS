package com.marrybye.retromcrenewed.modules.animals;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.ModernSound;
import com.marrybye.retromcrenewed.common.item.ItemSimple;
import com.marrybye.retromcrenewed.modules.animals.block.BlockBeehive;
import com.marrybye.retromcrenewed.modules.animals.block.BlockHoney;
import com.marrybye.retromcrenewed.modules.animals.block.TileEntityBeehive;
import com.marrybye.retromcrenewed.modules.animals.item.ItemHoneyBottle;
import com.marrybye.retromcrenewed.modules.animals.item.ItemSaddlebags;
import com.marrybye.retromcrenewed.modules.animals.item.ItemWolfArmor;
import com.marrybye.retromcrenewed.modules.building.ModernBlocks;

import cpw.mods.fml.common.registry.GameRegistry;

/** Food and materials of animals, and the blocks of bees. */
public final class AnimalItems {

    public static Item rabbit;
    public static Item cookedRabbit;
    public static Item rabbitStew;
    public static Item rabbitFoot;
    public static Item rabbitHide;
    public static Item mutton;
    public static Item cookedMutton;
    public static Item honeycomb;
    public static Item honeyBottle;
    /** For horses and camels; the damage is the colour. */
    public static Item saddlebags;
    public static Item armadilloScute;
    public static Item wolfArmor;
    public static Block beeNest;
    public static Block beehive;
    public static Block honeyBlock;
    public static Block honeycombBlock;

    private AnimalItems() {}

    static void init() {
        rabbit = food("rabbit", new ItemFood(3, 0.3F, true));
        cookedRabbit = food("cooked_rabbit", new ItemFood(5, 0.6F, true));
        rabbitStew = food("rabbit_stew", new Stew());
        mutton = food("mutton", new ItemFood(2, 0.3F, true));
        cookedMutton = food("cooked_mutton", new ItemFood(6, 0.8F, true));
        rabbitFoot = register("rabbit_foot", new Foot());
        rabbitHide = register("rabbit_hide", new ItemSimple("rabbit_hide", CreativeTabs.tabMaterials));
        honeycomb = register("honeycomb", new ItemSimple("honeycomb", CreativeTabs.tabMaterials));
        honeyBottle = register("honey_bottle", new ItemHoneyBottle());
        saddlebags = register("saddlebags", new ItemSaddlebags());
        armadilloScute = register("armadillo_scute", new ItemSimple("armadillo_scute", CreativeTabs.tabMaterials));
        wolfArmor = register("wolf_armor", new ItemWolfArmor());
        beeNest = register("bee_nest", new BlockBeehive("bee_nest", true));
        beehive = register("beehive", new BlockBeehive("beehive", false));
        GameRegistry.registerTileEntity(TileEntityBeehive.class, "RMC_Beehive");
        honeyBlock = register("honey_block", new BlockHoney());
        honeycombBlock = register("honeycomb_block", new Comb());
    }

    static void addDispensing() {
        dispense(Items.shears, true);
        dispense(Items.glass_bottle, false);
    }

    private static Item food(String name, Item food) {
        food.setTextureName("retromcrenewed:" + name)
            .setUnlocalizedName("retromcrenewed." + name);
        return register(name, food);
    }

    private static Item register(String name, Item item) {
        GameRegistry.registerItem(item, name);
        return item;
    }

    private static Block register(String name, Block block) {
        ModernBlocks.register(name, block);
        return block;
    }

    /** Dispensers harvest the hive in front of them and otherwise do what they did before. */
    private static void dispense(Item item, boolean shears) {
        IBehaviorDispenseItem before = (IBehaviorDispenseItem) BlockDispenser.dispenseBehaviorRegistry.getObject(item);
        BlockDispenser.dispenseBehaviorRegistry.putObject(item, new BehaviorDefaultDispenseItem() {

            private boolean harvests;

            @Override
            protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
                EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
                this.harvests = BlockBeehive.harvest(
                    source.getWorld(),
                    source.getXInt() + facing.getFrontOffsetX(),
                    source.getYInt() + facing.getFrontOffsetY(),
                    source.getZInt() + facing.getFrontOffsetZ(),
                    shears);
                if (!this.harvests) return before.dispense(source, stack);
                if (shears) {
                    if (stack.attemptDamageItem(1, source.getWorld().rand)) stack.stackSize = 0;
                    return stack;
                }
                ItemStack bottle = new ItemStack(honeyBottle);
                if (--stack.stackSize <= 0) return bottle;
                if (((TileEntityDispenser) source.getBlockTileEntity()).func_146019_a(bottle) < 0)
                    super.dispenseStack(source, bottle);
                return stack;
            }

            /** The one from before has already made its own. */
            @Override
            protected void playDispenseSound(IBlockSource source) {
                if (this.harvests) super.playDispenseSound(source);
            }

            @Override
            protected void spawnDispenseParticles(IBlockSource source, EnumFacing facing) {
                if (this.harvests) super.spawnDispenseParticles(source, facing);
            }
        });
    }

    /** The bowl comes back. */
    private static final class Stew extends ItemFood {

        private Stew() {
            super(10, 0.6F, false);
            this.setMaxStackSize(1);
        }

        @Override
        public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
            super.onEaten(stack, world, player);
            return new ItemStack(Items.bowl);
        }
    }

    private static final class Foot extends ItemSimple {

        private Foot() {
            super("rabbit_foot", CreativeTabs.tabBrewing);
        }

        /** Only so that the brewing stand takes it. */
        @Override
        public String getPotionEffect(ItemStack stack) {
            return "";
        }
    }

    private static final class Comb extends Block {

        private Comb() {
            super(Material.clay);
            this.setHardness(0.6F);
            this.setStepSound(new ModernSound("coral_block"));
            this.setBlockName("retromcrenewed.honeycomb_block");
            this.setBlockTextureName("retromcrenewed:honeycomb_block");
            this.setCreativeTab(CreativeTabs.tabDecorations);
        }
    }
}
