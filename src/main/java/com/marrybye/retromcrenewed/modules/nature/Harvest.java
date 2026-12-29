package com.marrybye.retromcrenewed.modules.nature;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockStem;
import net.minecraft.block.IGrowable;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.world.BlockEvent;

/**
 * A click on a grown plant takes what it gives and plants it again. Everything that grows on farmland, soul sand or the
 * wood of jungles counts, also of other mods; blocks that do something themselves when they are clicked come first.
 */
public final class Harvest {

    private static final int BREAK_EFFECT = 2001;
    private static final int COCOA_SIDE = 3;
    private static final int WART_AGE = 3;
    private static final int CROP_AGE = 7;
    private static final float EXHAUSTION = 0.025F;

    private Harvest() {}

    /** Most crops of mods do not tell their type, but they stand on farmland. */
    private static boolean isCrop(World world, int x, int y, int z, Block block) {
        if (block instanceof BlockCrops || block instanceof BlockCocoa) return true;
        if (!(block instanceof IPlantable plant)) return false;
        EnumPlantType type = plant.getPlantType(world, x, y, z);
        return type == EnumPlantType.Crop || type == EnumPlantType.Nether
            || block instanceof IGrowable && world.getBlock(x, y - 1, z) instanceof BlockFarmland;
    }

    private static boolean isGrown(World world, int x, int y, int z, Block block, int meta) {
        if (block instanceof BlockStem || block.hasTileEntity(meta)) return false;
        if (!isCrop(world, x, y, z, block)) return false;
        if (block instanceof IGrowable crop) return !crop.func_149851_a(world, x, y, z, world.isRemote);
        return meta >= (block instanceof BlockNetherWart ? WART_AGE : CROP_AGE);
    }

    public static boolean canHarvest(World world, int x, int y, int z, EntityPlayer player) {
        return NatureConfig.harvestByClick
            && isGrown(world, x, y, z, world.getBlock(x, y, z), world.getBlockMetadata(x, y, z))
            && player.isCurrentToolAdventureModeExempt(x, y, z);
    }

    /** @return whether there was something to harvest, on both sides alike */
    public static boolean harvest(World world, int x, int y, int z, EntityPlayer player) {
        if (!canHarvest(world, x, y, z, player)) return false;
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        if (!(player instanceof EntityPlayerMP user)) return true;
        BlockEvent.BreakEvent event = ForgeHooks
            .onBlockBreakEvent(world, user.theItemInWorldManager.getGameType(), user, x, y, z);
        if (event.isCanceled()) return true;
        int fortune = EnchantmentHelper.getFortuneModifier(player);
        ArrayList<ItemStack> drops = block.getDrops(world, x, y, z, meta, fortune);
        int young = takeSeed(world, x, y, z, block, meta, drops);
        float chance = ForgeEventFactory
            .fireBlockHarvesting(drops, world, block, x, y, z, meta, fortune, 1, false, player);
        world.setBlockMetadataWithNotify(x, y, z, young, 3);
        world.playAuxSFX(BREAK_EFFECT, x, y, z, Block.getIdFromBlock(block) + (meta << 12));
        for (ItemStack drop : drops) if (world.rand.nextFloat() <= chance) drop(world, x, y, z, drop);
        player.addExhaustion(EXHAUSTION);
        return true;
    }

    /**
     * Takes the seed away from the drops. A plant that gave none is planted again all the same.
     *
     * @return the metadata of the young plant
     */
    private static int takeSeed(World world, int x, int y, int z, Block block, int meta, List<ItemStack> drops) {
        for (ItemStack drop : drops) {
            if (!(drop.getItem() instanceof IPlantable seed) || seed.getPlant(world, x, y, z) != block) continue;
            take(drops, drop);
            return seed.getPlantMetadata(world, x, y, z);
        }
        Item seed = block instanceof BlockCocoa ? Items.dye : block.getItemDropped(0, world.rand, 0);
        for (ItemStack drop : drops) {
            if (drop.getItem() != seed) continue;
            take(drops, drop);
            break;
        }
        return block instanceof BlockCocoa ? meta & COCOA_SIDE : 0;
    }

    private static void take(List<ItemStack> drops, ItemStack drop) {
        if (--drop.stackSize <= 0) drops.remove(drop);
    }

    private static void drop(World world, int x, int y, int z, ItemStack stack) {
        EntityItem item = new EntityItem(world, x + 0.5D, y + 0.3D, z + 0.5D, stack);
        item.delayBeforeCanPickup = 10;
        world.spawnEntityInWorld(item);
    }
}
