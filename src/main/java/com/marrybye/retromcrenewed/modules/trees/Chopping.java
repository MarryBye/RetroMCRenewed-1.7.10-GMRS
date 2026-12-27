package com.marrybye.retromcrenewed.modules.trees;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.world.BlockEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Breaking a log of a tree takes a piece of the trunk instead. */
public class Chopping {

    private static final int BREAK_EFFECT = 2001;
    /** Every block of a tree with its own sound would be far too loud. */
    private static final int MOST_EFFECTS = 24;
    private static final float EXHAUSTION = 0.025F;

    private final DropCollector collector;

    Chopping(DropCollector collector) {
        this.collector = collector;
    }

    /** After the mods that protect land. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onBreak(BlockEvent.BreakEvent event) {
        EntityPlayer player = event.getPlayer();
        World world = event.world;
        if (!TreesConfig.chopTrees || world.isRemote
            || player == null
            || player instanceof FakePlayer
            || player.capabilities.isCreativeMode
            || player.isSneaking()
            || !event.block.isWood(world, event.x, event.y, event.z)) return;
        ItemStack tool = player.getCurrentEquippedItem();
        if (TreesConfig.onlyAxes && (tool == null || !tool.getItem()
            .getToolClasses(tool)
            .contains("axe"))) return;
        Tree tree = Tree.find(world, event.x, event.y, event.z);
        if (tree == null) return;

        event.setCanceled(true);
        world.playAuxSFXAtEntity(
            player,
            BREAK_EFFECT,
            event.x,
            event.y,
            event.z,
            Block.getIdFromBlock(tree.getKind()) + (event.blockMetadata << 12));
        this.wearOut(player, tool, event);
        boolean isDone = tree.countChops() + 1 >= Tree.getRequiredChops(tree.logs.size(), TreesConfig.chopGrowth);
        if (isDone || !chop(world, tree)) fell(world, tree, player);
    }

    private void wearOut(EntityPlayer player, ItemStack tool, BlockEvent.BreakEvent event) {
        player.addExhaustion(EXHAUSTION);
        if (tool == null) return;
        tool.func_150999_a(event.world, event.block, event.x, event.y, event.z, player);
        if (tool.stackSize == 0) player.destroyCurrentEquippedItem();
    }

    /** One blow for the nearest log that is not too thin. False if there is none. */
    private static boolean chop(World world, Tree tree) {
        for (ChunkCoordinates log : tree.logs) {
            TileEntityChoppedLog tile = BlockChoppedLog.getTile(world, log.posX, log.posY, log.posZ);
            if (tile == null) {
                int meta = world.getBlockMetadata(log.posX, log.posY, log.posZ);
                world.setBlock(log.posX, log.posY, log.posZ, TreesModule.choppedLog, meta, 2);
                tile = BlockChoppedLog.getTile(world, log.posX, log.posY, log.posZ);
                tile.setLog(tree.getKind());
                world.markBlockForUpdate(log.posX, log.posY, log.posZ);
                return true;
            }
            if (tile.getChops() < TileEntityChoppedLog.MAX_CHOPS) {
                tile.chop();
                return true;
            }
        }
        return false;
    }

    private void fell(World world, Tree tree, EntityPlayer player) {
        List<ItemStack> drops = new ArrayList<>();
        int wood = Tree.getWood(tree.logs.size(), TreesConfig.logShare);
        while (wood > 0) {
            ItemStack stack = new ItemStack(tree.getKind(), 1, tree.getKindMeta());
            stack.stackSize = Math.min(wood, stack.getMaxStackSize());
            wood -= stack.stackSize;
            drops.add(stack);
        }
        drops.addAll(this.collector.collect(world, () -> tree.leaves.forEach(leaf -> dropLeaf(world, leaf))));
        EntityFallingTree falling = TreesConfig.fallingTrees ? new EntityFallingTree(world, tree, player, drops) : null;
        if (falling == null) showBreaking(world, tree);
        for (ChunkCoordinates leaf : tree.leaves) world.setBlock(leaf.posX, leaf.posY, leaf.posZ, Blocks.air, 0, 3);
        for (ChunkCoordinates log : tree.logs) world.setBlock(log.posX, log.posY, log.posZ, Blocks.air, 0, 3);
        if (falling == null) {
            // Where the player stands, not up in the crown.
            ChunkCoordinates foot = tree.logs.get(0);
            for (ItemStack stack : drops) drop(world, foot, stack);
            return;
        }
        world.spawnEntityInWorld(falling);
        world.playSoundAtEntity(falling, "mob.zombie.woodbreak", 1, 0.6F);
    }

    /** As if it decayed: leaves of Thaumcraft only have saplings while they are marked for it. */
    private static void dropLeaf(World world, ChunkCoordinates at) {
        Block block = world.getBlock(at.posX, at.posY, at.posZ);
        block.beginLeavesDecay(world, at.posX, at.posY, at.posZ);
        int meta = world.getBlockMetadata(at.posX, at.posY, at.posZ);
        block.dropBlockAsItem(world, at.posX, at.posY, at.posZ, meta, 0);
    }

    private static void showBreaking(World world, Tree tree) {
        List<ChunkCoordinates> parts = new ArrayList<>(tree.logs);
        parts.addAll(tree.leaves);
        int step = Math.max(1, (parts.size() + MOST_EFFECTS - 1) / MOST_EFFECTS);
        for (int i = 0; i < parts.size(); i += step) {
            ChunkCoordinates at = parts.get(i);
            Block block = world.getBlock(at.posX, at.posY, at.posZ);
            if (block == TreesModule.choppedLog) block = tree.getKind();
            int meta = world.getBlockMetadata(at.posX, at.posY, at.posZ);
            world.playAuxSFX(BREAK_EFFECT, at.posX, at.posY, at.posZ, Block.getIdFromBlock(block) + (meta << 12));
        }
    }

    private static void drop(World world, ChunkCoordinates at, ItemStack stack) {
        EntityItem item = new EntityItem(world, at.posX + 0.5D, at.posY + 0.5D, at.posZ + 0.5D, stack);
        item.delayBeforeCanPickup = 10;
        world.spawnEntityInWorld(item);
    }
}
