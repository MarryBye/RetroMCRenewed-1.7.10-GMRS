package com.marrybye.retromcrenewed.modules.building;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.UseHoeEvent;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.block.BlockPillar;
import com.marrybye.retromcrenewed.common.block.IGrowingTip;
import com.marrybye.retromcrenewed.common.block.ModernBlocks;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.modules.building.block.BlockWoodPillar;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** What axes, shovels and hoes turn blocks into, the data in {@code block_transformer} of 26.4, and ShearsItem. */
public class ModernToolHandler {

    public static final String TILL = RetroMCRenewed.MODID + ":item.hoe.till";
    private static final String STRIP = RetroMCRenewed.MODID + ":item.axe.strip";
    private static final String FLATTEN = RetroMCRenewed.MODID + ":item.shovel.flatten";
    private static final String CROP = RetroMCRenewed.MODID + ":block.growing_plant.crop";

    private static final int AXIS = 12;
    private static final int COARSE_DIRT = 1;
    private static final int PODZOL = 2;

    private static final Map<Block, Block> STRIPPED = new HashMap<>();
    private static final Map<Block, Map<Integer, ShapeMaterial>> FOREIGN = new HashMap<>();
    private static final Set<Block> EARTH = new HashSet<>();

    static {
        EARTH.add(Blocks.grass);
        EARTH.add(Blocks.dirt);
        EARTH.add(Blocks.mycelium);
    }

    /** A log of its own block, and what an axe makes of it. The bits of the axis are the same. */
    public static void addStripped(Block log, Block stripped) {
        STRIPPED.put(log, stripped);
    }

    /** A log of another mod. The metadata is its kind, without the axis. */
    public static void addStripped(Block log, int meta, ShapeMaterial wood) {
        FOREIGN.computeIfAbsent(log, key -> new HashMap<>())
            .put(meta, wood);
    }

    /** A block that a shovel turns into a path. */
    public static void addEarth(Block block) {
        EARTH.add(block);
    }

    public static Set<Block> getEarth() {
        return Collections.unmodifiableSet(EARTH);
    }

    /** What an axe makes of a log as an item, also of those of other mods. Null if it does nothing. */
    public static ItemStack getStrippedStack(Block log, int meta) {
        ShapeMaterial foreign = FOREIGN.getOrDefault(log, Collections.emptyMap())
            .get(meta);
        if (foreign != null) return foreign.getStack(Shape.STRIPPED_LOG, 1);
        ModernBlocks.Variant stripped = getStripped(log, meta);
        return stripped == null ? null : stripped.toStack(1);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onInteract(PlayerInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getHeldItem();
        if (event.isCanceled() || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
            || held == null
            || !player.canPlayerEdit(event.x, event.y, event.z, event.face, held)) {
            return;
        }
        World world = event.world;
        if (held.getItem() instanceof ItemShears) {
            this.cutTip(event, held);
            return;
        }
        Block block = world.getBlock(event.x, event.y, event.z);
        ModernBlocks.Variant result = null;
        ShapeMaterial foreign = null;
        Item tool = held.getItem();
        if (tool instanceof ItemAxe) {
            int meta = world.getBlockMetadata(event.x, event.y, event.z);
            result = getStripped(block, meta);
            foreign = FOREIGN.getOrDefault(block, Collections.emptyMap())
                .get(meta & ~AXIS);
            if (foreign != null) {
                // Those with bark on all sides have no axis.
                int axis = (meta & AXIS) == AXIS ? 0 : meta & AXIS;
                result = new ModernBlocks.Variant(ShapeBlocks.getBlock(foreign.kind, Shape.STRIPPED_LOG), axis);
            }
        } else if (tool instanceof ItemSpade && event.face != 0
            && EARTH.contains(block)
            && world.isAirBlock(event.x, event.y + 1, event.z)
            && ModernBlocks.isOwn("dirt_path")) {
                result = ModernBlocks.find("dirt_path");
            }
        if (result == null || Offhand.wantsShield(player)) {
            return;
        }
        if (world.isRemote) {
            player.swingItem();
            return;
        }
        world.setBlock(event.x, event.y, event.z, result.block, result.meta, 3);
        if (foreign != null) ShapeBlocks.setMaterial(world, event.x, event.y, event.z, foreign);
        playSound(world, event.x, event.y, event.z, tool instanceof ItemAxe ? STRIP : FLATTEN);
        held.damageItem(1, player);
        event.setCanceled(true);
    }

    private void cutTip(PlayerInteractEvent event, ItemStack shears) {
        World world = event.world;
        if (!(world.getBlock(event.x, event.y, event.z) instanceof IGrowingTip plant)) return;
        if (world.isRemote || !plant.cutTip(world, event.x, event.y, event.z)) return;
        event.entityPlayer.swingItem();
        playSound(world, event.x, event.y, event.z, CROP);
        shears.damageItem(1, event.entityPlayer);
        event.setCanceled(true);
    }

    /** What 1.7.10 does not till: paths. Coarse dirt becomes dirt first, and podzol stays. */
    @SubscribeEvent
    public void onHoe(UseHoeEvent event) {
        if (Offhand.wantsShield(event.entityPlayer)) {
            event.setCanceled(true);
            return;
        }
        World world = event.world;
        Block block = world.getBlock(event.x, event.y, event.z);
        int meta = world.getBlockMetadata(event.x, event.y, event.z);
        boolean path = ModernBlocks.isOwn("dirt_path") && block == ModernBlocks.findBlock("dirt_path");
        boolean coarse = BuildingConfig.modernHoes && block == Blocks.dirt && meta == COARSE_DIRT;
        if (BuildingConfig.modernHoes && block == Blocks.dirt && meta == PODZOL) event.setCanceled(true);
        if (!path && !coarse || !world.isAirBlock(event.x, event.y + 1, event.z)) return;
        event.setResult(Event.Result.ALLOW);
        if (world.isRemote) return;
        world.setBlock(event.x, event.y, event.z, path ? Blocks.farmland : Blocks.dirt);
        playSound(world, event.x, event.y, event.z, TILL);
    }

    private static void playSound(World world, int x, int y, int z, String sound) {
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, sound, 1, 1);
    }

    /** The block without its bark, or null for one that has none. */
    public static ModernBlocks.Variant getStripped(Block block, int meta) {
        if (STRIPPED.containsKey(block)) return new ModernBlocks.Variant(STRIPPED.get(block), meta);
        if (block instanceof BlockPillar pillar) {
            int stripped = pillar.getStripped(meta);
            return stripped < 0 ? null : new ModernBlocks.Variant(block, stripped);
        }
        String kind;
        int wood;
        int axis = meta & AXIS;
        if (block == Blocks.log || block == Blocks.log2) {
            wood = (meta & 3) + (block == Blocks.log ? 0 : BuildingBlocks.FIRST_LOGS);
            // Logs of 1.7.10 with bark on all sides.
            kind = axis == AXIS ? "_wood" : "_log";
            axis = axis == AXIS ? 0 : axis;
        } else if (block instanceof BlockWoodPillar && ((BlockWoodPillar) block).hasBark()) {
            wood = ((BlockWoodPillar) block).getWood(meta);
            kind = "_wood";
        } else {
            return null;
        }
        String name = wood < ModernBlocks.WOODS.length ? "stripped_" + ModernBlocks.WOODS[wood] + kind : "";
        return ModernBlocks.isOwn(name) ? ModernBlocks.find(name)
            .withBits(axis) : null;
    }
}
