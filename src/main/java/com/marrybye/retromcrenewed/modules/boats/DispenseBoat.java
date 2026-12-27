package com.marrybye.retromcrenewed.modules.boats;

import net.minecraft.block.BlockDispenser;
import net.minecraft.block.material.Material;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.registry.BoatWoods;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityModernBoat;

/** BoatDispenseItemBehavior of 26.4. */
final class DispenseBoat extends BehaviorDefaultDispenseItem {

    private static final double DISTANCE = 0.5625D + EntityModernBoat.WIDTH / 2;

    @Override
    public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
        EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
        World world = source.getWorld();
        int x = source.getXInt() + facing.getFrontOffsetX();
        int y = source.getYInt() + facing.getFrontOffsetY();
        int z = source.getZInt() + facing.getFrontOffsetZ();
        double height;
        if (world.getBlock(x, y, z)
            .getMaterial() == Material.water) height = 1;
        else if (world.isAirBlock(x, y, z) && world.getBlock(x, y - 1, z)
            .getMaterial() == Material.water) height = 0;
        else return super.dispenseStack(source, stack);
        EntityModernBoat boat = stack.getItem() instanceof ItemModernBoat item
            ? EntityModernBoat.create(world, item.getWood(stack), item.hasChest(stack))
            : EntityModernBoat.create(world, BoatWoods.oak(), false);
        ChestTier.place(stack, boat);
        float yaw = (float) Math.toDegrees(Math.atan2(-facing.getFrontOffsetX(), facing.getFrontOffsetZ()));
        boat.setLocationAndAngles(
            source.getX() + facing.getFrontOffsetX() * DISTANCE,
            source.getY() - 0.5D + facing.getFrontOffsetY() * 1.125D + height,
            source.getZ() + facing.getFrontOffsetZ() * DISTANCE,
            yaw,
            0);
        world.spawnEntityInWorld(boat);
        stack.splitStack(1);
        return stack;
    }
}
