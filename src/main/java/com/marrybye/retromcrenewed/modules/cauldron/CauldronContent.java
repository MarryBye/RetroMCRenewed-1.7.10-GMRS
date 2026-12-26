package com.marrybye.retromcrenewed.modules.cauldron;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.block.Cauldrons;

/** What the content of a cauldron does by itself, from {@code LayeredCauldronBlock} and {@code LavaCauldronBlock}. */
public final class CauldronContent {

    private static final float LAVA_HEIGHT = 0.9375F;
    private static final float RAIN_CHANCE = 0.05F;
    private static final float SNOW_CHANCE = 0.1F;
    private static final float SNOW_TEMPERATURE = 0.15F;

    private CauldronContent() {}

    public static void touch(World world, int x, int y, int z, Entity entity) {
        int meta = world.getBlockMetadata(x, y, z);
        int level = Cauldrons.getLevel(meta);
        if (world.isRemote || level == 0) return;
        int content = Cauldrons.getContent(meta);
        float height = content == Cauldrons.LAVA ? LAVA_HEIGHT : (6 + 3 * level) / 16.0F;
        if (entity.boundingBox.minY > y + height) return;
        if (content == Cauldrons.LAVA) {
            if (entity.isImmuneToFire()) return;
            entity.attackEntityFrom(DamageSource.lava, 4.0F);
            entity.setFire(15);
        } else if (entity.isBurning()) {
            entity.extinguish();
            lower(world, x, y, z, content, level);
        }
    }

    private static void lower(World world, int x, int y, int z, int content, int level) {
        if (content == Cauldrons.POTION) {
            if (world.getTileEntity(x, y, z) instanceof TileEntityCauldron tile && tile.getPotion() != null)
                setPotion(world, x, y, z, tile.getPotion(), TileEntityCauldron.takeBottle(tile.getPortions()));
        } else {
            // Powder snow melts.
            Cauldrons.set(world, x, y, z, Cauldrons.WATER, level - 1);
        }
    }

    static void setPotion(World world, int x, int y, int z, ItemStack potion, int portions) {
        Cauldrons.set(world, x, y, z, Cauldrons.POTION, TileEntityCauldron.toLevel(portions));
        if (world.getTileEntity(x, y, z) instanceof TileEntityCauldron tile) tile.set(potion, portions);
    }

    /** One tick of rain or snow on the highest block of a column. */
    public static void precipitate(World world, int x, int y, int z) {
        boolean snow = world.getBiomeGenForCoords(x, z)
            .getFloatTemperature(x, y + 1, z) < SNOW_TEMPERATURE;
        if (world.rand.nextFloat() >= (snow ? SNOW_CHANCE : RAIN_CHANCE)) return;
        int content = snow ? Cauldrons.POWDER_SNOW : Cauldrons.WATER;
        int meta = world.getBlockMetadata(x, y, z);
        if (Cauldrons.canAdd(meta, content)) Cauldrons.set(world, x, y, z, content, Cauldrons.getLevel(meta) + 1);
    }

    static boolean isUnderWater(World world, int x, int y, int z) {
        return world.getBlock(x, y + 1, z)
            .getMaterial() == Material.water;
    }
}
