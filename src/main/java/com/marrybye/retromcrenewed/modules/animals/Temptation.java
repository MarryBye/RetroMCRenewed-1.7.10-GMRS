package com.marrybye.retromcrenewed.modules.animals;

import java.util.function.Predicate;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.MathHelper;

import com.marrybye.retromcrenewed.common.entity.GameModes;
import com.marrybye.retromcrenewed.common.entity.Offhand;

/** How TemptGoal of 26.4 finds its player and walks to them; for our own animals and for those of 1.7.10. */
public final class Temptation {

    private static final double RANGE = 10;
    /** The 100 ticks of 26.4. Goals of 1.7.10 are only asked every third tick. */
    public static final int REST = 34;

    private int x;
    private int y;
    private int z;
    private PathEntity path;

    /** The nearest player with this food in either hand, not just the nearest one. */
    public static EntityPlayer findPlayer(EntityCreature mob, Predicate<ItemStack> food) {
        EntityPlayer nearest = null;
        double distance = RANGE * RANGE;
        for (Object entry : mob.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) entry;
            double other = mob.getDistanceSqToEntity(player);
            if (other >= distance || !player.isEntityAlive() || GameModes.isSpectator(player)) continue;
            if (!food.test(player.getHeldItem()) && !food.test(Offhand.getItem(player))) continue;
            nearest = player;
            distance = other;
        }
        return nearest;
    }

    /**
     * Keeps the path for as long as the player stands in the same block. 1.7.10 made a new one in every tick, and each
     * began in the middle of the block below the animal, so that it turned back again and again.
     */
    public void follow(EntityCreature mob, EntityPlayer player, double speed) {
        PathNavigate navigator = mob.getNavigator();
        int playerX = MathHelper.floor_double(player.posX);
        int playerY = MathHelper.floor_double(player.boundingBox.minY);
        int playerZ = MathHelper.floor_double(player.posZ);
        boolean isSamePlace = playerX == this.x && playerY == this.y && playerZ == this.z;
        if (isSamePlace && !navigator.noPath() && navigator.getPath() == this.path) return;
        PathEntity next = navigator.getPathToEntityLiving(player);
        if (next == null || !navigator.setPath(next, speed)) return;
        this.path = navigator.getPath();
        this.x = playerX;
        this.y = playerY;
        this.z = playerZ;
        if (this.path.getCurrentPathIndex() == 0 && this.path.getCurrentPathLength() > 1)
            this.path.setCurrentPathIndex(1);
    }
}
