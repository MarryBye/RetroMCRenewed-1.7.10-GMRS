package com.marrybye.retromcrenewed.modules.trees;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Keeps the items that blocks drop, however they do it. Many mods never tell them in getDrops, but throw them into the
 * world by themselves.
 */
public class DropCollector {

    private World world;
    private List<ItemStack> drops;

    /** What appears in this world meanwhile, in as few stacks as possible. */
    List<ItemStack> collect(World world, Runnable breaking) {
        List<ItemStack> collected = new ArrayList<>();
        this.world = world;
        this.drops = collected;
        try {
            breaking.run();
        } finally {
            this.drops = null;
            this.world = null;
        }
        return collected;
    }

    /** The client of a single player game has a world of its own and a thread of its own. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onSpawn(EntityJoinWorldEvent event) {
        if (this.take(event.world, event.entity)) event.setCanceled(true);
    }

    boolean take(World world, Entity entity) {
        List<ItemStack> collected = this.drops;
        if (collected == null || world != this.world || !(entity instanceof EntityItem item)) return false;
        add(collected, item.getEntityItem());
        return true;
    }

    static void add(List<ItemStack> drops, ItemStack drop) {
        for (ItemStack stack : drops) {
            if (!stack.isItemEqual(drop) || !ItemStack.areItemStackTagsEqual(stack, drop)) continue;
            int moved = Math.min(drop.stackSize, stack.getMaxStackSize() - stack.stackSize);
            if (moved <= 0) continue;
            stack.stackSize += moved;
            drop.stackSize -= moved;
            if (drop.stackSize == 0) return;
        }
        drops.add(drop);
    }
}
