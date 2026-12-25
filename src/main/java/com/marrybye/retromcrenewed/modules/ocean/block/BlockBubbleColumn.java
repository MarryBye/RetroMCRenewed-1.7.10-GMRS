package com.marrybye.retromcrenewed.modules.ocean.block;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.ocean.OceanBlocks;
import com.marrybye.retromcrenewed.modules.ocean.OceanConfig;
import com.marrybye.retromcrenewed.modules.ocean.client.particle.BubbleColumnParticles;
import com.marrybye.retromcrenewed.modules.waterlogging.FluidlogManager;
import com.marrybye.retromcrenewed.modules.waterlogging.IBubbleColumnInteractable;
import com.marrybye.retromcrenewed.modules.waterlogging.IWaterCellBlock;
import com.marrybye.retromcrenewed.modules.waterlogging.WaterHelper;

import cpw.mods.fml.common.registry.GameData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Direct port of Minecraft 26.4 {@code BubbleColumnBlock}.
 *
 * <ul>
 * <li>Metadata {@link #UP} (0): {@code DRAG_DOWN = false} — created above Soul Sand, pushes entities/items/boats up and
 * replenishes air.</li>
 * <li>Metadata {@link #DOWN} (1): {@code DRAG_DOWN = true} — created above any Magma block (ours or modded, e.g. Et
 * Futurum Requiem), pulls entities/items/boats down and replenishes air.</li>
 * </ul>
 */
public class BlockBubbleColumn extends Block implements IWaterCellBlock {

    public static final int UP = 0;
    public static final int DOWN = 1;
    private static final int CHECK_PERIOD = 5;

    private static final Map<Block, Boolean> MAGMA_CACHE = new ConcurrentHashMap<>();
    private static final Map<Block, Boolean> SOUL_SAND_CACHE = new ConcurrentHashMap<>();
    private static volatile Block cachedPreferredMagma;
    private static volatile boolean preferredMagmaResolved;

    @SideOnly(Side.CLIENT)
    private IIcon icon;

    public BlockBubbleColumn() {
        super(Material.water);
        setHardness(0.0F);
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        setLightOpacity(0);
        setTickRandomly(false);
    }

    @Override
    public boolean isRealWater() {
        return true;
    }

    public static boolean isEnabled() {
        return OceanConfig.bubbleColumns;
    }

    /** Keeps the columns in step with the blocks around them. */
    public static void onBlockChanged(World world, int x, int y, int z, Block previous, Block block, int meta) {
        if (!isEnabled() || block == OceanBlocks.bubbleColumn) return;
        if (isBubbleUpSource(block) || isBubbleDownSource(block)
            || isBubbleUpSource(previous)
            || isBubbleDownSource(previous)) {
            updateColumn(world, x, y + 1, z);
        } else if (WaterHelper.isLiquid(block) && meta == 0 && y > 0) {
            Block below = world.getBlock(x, y - 1, z);
            if (below == OceanBlocks.bubbleColumn || isBubbleUpSource(below) || isBubbleDownSource(below)) {
                updateColumn(world, x, y, z);
            }
        } else if (previous == OceanBlocks.bubbleColumn) {
            // Column was interrupted (e.g. solid block placed inside it); update the cells above it.
            updateColumn(world, x, y + 1, z);
        }
    }

    /** Matches vanilla Soul Sand and any modded soul-sand variant. */
    public static boolean isBubbleUpSource(Block block) {
        if (block == null || block == Blocks.air) return false;
        if (block == Blocks.soul_sand) return true;
        Boolean cached = SOUL_SAND_CACHE.get(block);
        if (cached != null) return cached;
        boolean match = matchesRegistryPath(block, "soul_sand");
        SOUL_SAND_CACHE.put(block, match);
        return match;
    }

    /** Matches this mod's magma block as well as magma blocks from other mods (e.g. Et Futurum Requiem). */
    public static boolean isBubbleDownSource(Block block) {
        if (block == null || block == Blocks.air) return false;
        if (OceanBlocks.magmaBlock != null && block == OceanBlocks.magmaBlock) return true;
        if (block instanceof BlockMagma) return true;
        Boolean cached = MAGMA_CACHE.get(block);
        if (cached != null) return cached;
        boolean match = matchesRegistryPath(block, "magma") || matchesRegistryPath(block, "magma_block");
        MAGMA_CACHE.put(block, match);
        return match;
    }

    private static boolean matchesRegistryPath(Block block, String path) {
        String reg = GameData.getBlockRegistry()
            .getNameForObject(block);
        if (reg == null) return false;
        int colon = reg.indexOf(':');
        String blockPath = colon >= 0 ? reg.substring(colon + 1) : reg;
        return blockPath.equalsIgnoreCase(path);
    }

    /**
     * Returns this mod's magma block if enabled, or falls back to any installed modded magma block (such as Et
     * Futurum Requiem's magma) so ocean magma generation still works when our magma block is disabled.
     */
    public static Block getPreferredMagmaBlock() {
        if (OceanBlocks.magmaBlock != null) return OceanBlocks.magmaBlock;
        if (preferredMagmaResolved) return cachedPreferredMagma;
        preferredMagmaResolved = true;
        for (Object obj : Block.blockRegistry) {
            if (obj instanceof Block b && isBubbleDownSource(b) && b.isOpaqueCube()) {
                cachedPreferredMagma = b;
                return b;
            }
        }
        return null;
    }

    public static boolean canOccupy(World world, int x, int y, int z) {
        if (y <= 0 || y >= 255) return false;
        Block b = world.getBlock(x, y, z);
        if (b == OceanBlocks.bubbleColumn) return true;
        return WaterHelper.isLiquid(b) && world.getBlockMetadata(x, y, z) == 0;
    }

    /** Exact port of Minecraft 26.4 {@code BubbleColumnBlock.updateColumn}. */
    public static void updateColumn(World world, int x, int y, int z) {
        if (world.isRemote || y <= 0 || y >= 255) return;
        if (!canOccupy(world, x, y, z)) return;

        Block below = world.getBlock(x, y - 1, z);
        Block targetBlock;
        int targetMeta;
        if (!isEnabled()) {
            targetBlock = Blocks.water;
            targetMeta = 0;
        } else if (below == OceanBlocks.bubbleColumn) {
            targetBlock = OceanBlocks.bubbleColumn;
            targetMeta = world.getBlockMetadata(x, y - 1, z) & 1;
        } else if (isBubbleUpSource(below)) {
            targetBlock = OceanBlocks.bubbleColumn;
            targetMeta = UP;
        } else if (isBubbleDownSource(below)) {
            targetBlock = OceanBlocks.bubbleColumn;
            targetMeta = DOWN;
        } else {
            targetBlock = Blocks.water;
            targetMeta = 0;
        }

        int cy = y;
        while (cy < 255 && canOccupy(world, x, cy, z)) {
            Block cur = world.getBlock(x, cy, z);
            int curMeta = world.getBlockMetadata(x, cy, z);
            if (targetBlock == Blocks.water && cur != OceanBlocks.bubbleColumn) {
                // Already normal water (static or flowing) — never overwrite Blocks.flowing_water back to
                // Blocks.water, or scheduled vanilla liquid flow ticks get cancelled before refilling air holes.
                cy++;
                continue;
            }
            if (cur == targetBlock && curMeta == targetMeta) {
                cy++;
                continue;
            }
            if (!world.setBlock(x, cy, z, targetBlock, targetMeta, 2)) {
                return;
            }
            cy++;
        }
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return OceanRenderTypes.bubbleColumn;
    }

    @Override
    public int getRenderBlockPass() {
        return 1;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public boolean canCollideCheck(int meta, boolean hitIfLiquid) {
        // Exact 26.4 BubbleColumnBlock.getShape() = Shapes.empty(): cannot be targeted or broken by hand,
        // while an empty bucket (hitIfLiquid == true) can still scoop water just like vanilla water.
        return hitIfLiquid;
    }

    @Override
    public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public net.minecraft.item.Item getItemDropped(int meta, Random random, int fortune) {
        return null;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        if (!world.isRemote) {
            world.scheduleBlockUpdate(x, y, z, this, CHECK_PERIOD);
        }
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbour) {
        if (!world.isRemote) {
            world.scheduleBlockUpdate(x, y, z, this, CHECK_PERIOD);
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        updateColumn(world, x, y, z);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!isEnabled()) return;
        // 1.7.10 invokes this from Entity#doBlockCollisions for every block intersecting the entity bounding box,
        // independent of collision shape. Driving the bubble physics here (after movement, like 26.4 entityInside)
        // covers the player, items, boats and mobs even when they are stationary in a column.
        if (!(entity instanceof IBubbleColumnInteractable interactable)) return;
        boolean dragDown = (world.getBlockMetadata(x, y, z) & 1) == DOWN;
        Block above = world.getBlock(x, y + 1, z);
        boolean nothingAbove = above.getCollisionBoundingBoxFromPool(world, x, y + 1, z) == null
            && above.getMaterial() != Material.water
            && FluidlogManager.getWaterLevel(world, x, y + 1, z) < 0;
        if (nothingAbove) {
            interactable.onEnterBubbleColumnWithAirAbove(dragDown);
            if (world.isRemote && world.rand.nextInt(3) == 0) {
                world.spawnParticle(
                    "splash",
                    x + world.rand.nextDouble(),
                    y + 1.0D,
                    z + world.rand.nextDouble(),
                    0.0D,
                    0.0D,
                    0.0D);
            }
        } else {
            interactable.onEnterBubbleColumn(dragDown);
        }
    }

    @Override
    public int getLightOpacity(IBlockAccess world, int x, int y, int z) {
        return 1;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        icon = register.registerIcon("minecraft:water_still");
    }

    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return icon;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (!isEnabled()) return;
        boolean up = (world.getBlockMetadata(x, y, z) & 1) == UP;
        BubbleColumnParticles.spawn(world, x, y, z, up, random);
        if (random.nextInt(200) == 0) {
            world.playSound(
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                up ? "retromcrenewed:block.bubble_column.upwards_ambient"
                    : "retromcrenewed:block.bubble_column.whirlpool_ambient",
                0.2F + random.nextFloat() * 0.2F,
                0.9F + random.nextFloat() * 0.15F,
                false);
        }
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        Block block = world.getBlock(x, y, z);
        if (block == this || block.getMaterial() == Material.water) return false;
        return super.shouldSideBeRendered(world, x, y, z, side);
    }
}
