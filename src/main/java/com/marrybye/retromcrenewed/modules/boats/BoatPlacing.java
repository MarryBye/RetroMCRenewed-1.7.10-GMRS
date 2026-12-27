package com.marrybye.retromcrenewed.modules.boats;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.inventory.ChestTier;
import com.marrybye.retromcrenewed.common.registry.BoatWoods;
import com.marrybye.retromcrenewed.modules.boats.entity.EntityModernBoat;

/** BoatItem of 26.4. */
public final class BoatPlacing {

    private static final double RANGE = 5;

    private BoatPlacing() {}

    public static ItemStack use(ItemStack stack, World world, EntityPlayer player, BoatWoods.Wood wood, boolean chest) {
        double eyes = player.posY
            + (world.isRemote ? player.getEyeHeight() - player.getDefaultEyeHeight() : player.getEyeHeight());
        Vec3 from = Vec3.createVectorHelper(player.posX, eyes, player.posZ);
        Vec3 view = player.getLook(1);
        Vec3 to = from.addVector(view.xCoord * RANGE, view.yCoord * RANGE, view.zCoord * RANGE);
        // The ray changes the vectors it gets.
        MovingObjectPosition hit = world
            .rayTraceBlocks(Vec3.createVectorHelper(from.xCoord, from.yCoord, from.zCoord), to, true);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return stack;
        for (Object object : world.getEntitiesWithinAABBExcludingEntity(
            player,
            player.boundingBox.addCoord(view.xCoord * RANGE, view.yCoord * RANGE, view.zCoord * RANGE)
                .expand(1, 1, 1))) {
            Entity entity = (Entity) object;
            double border = entity.getCollisionBorderSize();
            if (entity.canBeCollidedWith() && entity.boundingBox.expand(border, border, border)
                .isVecInside(from)) return stack;
        }
        EntityModernBoat boat = EntityModernBoat.create(world, wood, chest);
        ChestTier.place(stack, boat);
        boat.setLocationAndAngles(hit.hitVec.xCoord, hit.hitVec.yCoord, hit.hitVec.zCoord, player.rotationYaw, 0);
        if (!world.getCollidingBoundingBoxes(boat, boat.boundingBox)
            .isEmpty()) return stack;
        if (!world.isRemote) world.spawnEntityInWorld(boat);
        if (!player.capabilities.isCreativeMode) --stack.stackSize;
        return stack;
    }
}
