package com.marrybye.retromcrenewed.bridges.mods.client.structurelib;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

import org.apache.logging.log4j.LogManager;

import com.marrybye.retromcrenewed.api.emi.EmiApi;
import com.marrybye.retromcrenewed.api.emi.stack.EmiStack;
import com.marrybye.retromcrenewed.api.info.Multiblock;
import com.marrybye.retromcrenewed.api.info.Multiblocks;
import com.marrybye.retromcrenewed.bridges.IBridge;
import com.marrybye.retromcrenewed.common.compat.OtherMod;
import com.marrybye.retromcrenewed.common.compat.Reading;
import com.marrybye.retromcrenewed.modules.emisupport.client.EmiSupportConfig;

/**
 * The structures of all mods that use StructureLib, like GregTech. Their machines can build themselves, so each does it
 * once in an empty world, in its smallest form.
 */
public final class BuiltStructures implements IBridge {

    private static final String LIBRARY = "com.gtnewhorizon.structurelib.alignment.";
    private static final String CONTAINER = LIBRARY + "constructable.IMultiblockInfoContainer";
    private static final String DESCRIBED = "gregtech.api.interfaces.ISecondaryDescribable";
    /** Somewhere in the middle, because some are higher than others and many go below their machine. */
    private static final int Y = 120;

    private final Class<?> constructable = Reading.find(LIBRARY + "constructable.IConstructable");
    private final Class<?> provider = Reading.find(LIBRARY + "constructable.IConstructableProvider");
    private final Class<?> aligned = Reading.find(LIBRARY + "IAlignmentProvider");
    private final Map<List<Object>, Boolean> machines = new HashMap<>();
    private final Map<List<Object>, Multiblock.State> plain = new HashMap<>();
    private List<Multiblock> structures;

    @Override
    public void connect() {
        if (EmiSupportConfig.modPages) Multiblocks.add(this::getStructures);
    }

    private Collection<Multiblock> getStructures() {
        if (this.structures != null) return this.structures;
        // GregTech does not tell anybody about machines in worlds that it knows as such.
        if (OtherMod.GREGTECH.isLoaded())
            Reading.callStatic("gregtech.api.GregTechAPI", "addDummyWorld", BuildWorld.class);
        this.structures = new ArrayList<>();
        ItemStack trigger = new ItemStack(
            (Item) Item.itemRegistry.getObject("structurelib:item.structurelib.constructableTrigger"));
        for (EmiStack stack : EmiApi.getIndexStacks()) {
            ItemStack machine = stack.getItemStack();
            if (machine == null || !(machine.getItem() instanceof ItemBlock item)) continue;
            try {
                Multiblock built = this.build(machine, item, trigger);
                if (built != null) this.structures.add(built);
            } catch (RuntimeException | LinkageError e) {
                LogManager.getLogger("RetroMC Renewed")
                    .warn("{} cannot build itself for EMI", machine, e);
            }
        }
        LogManager.getLogger("RetroMC Renewed")
            .info(
                "{} structures of StructureLib have {} blocks",
                this.structures.size(),
                this.structures.stream()
                    .mapToInt(
                        built -> built.getCells()
                            .size())
                    .sum());
        this.machines.clear();
        this.plain.clear();
        return this.structures;
    }

    private Multiblock build(ItemStack machine, ItemBlock item, ItemStack trigger) {
        BuildWorld world = new BuildWorld();
        int meta = item.getMetadata(machine.getItemDamage());
        if (!this.canBuild(world, item.field_150939_a, meta) || !this.isMachineThatBuilds(machine)) return null;
        try {
            item.placeBlockAt(
                machine.copy(),
                null,
                world,
                0,
                Y,
                0,
                ForgeDirection.UP.ordinal(),
                0.5F,
                0.5F,
                0.5F,
                meta);
        } catch (RuntimeException e) {
            // Some ask at last what the player prefers. The machine is there already.
            if (world.getTileEntity(0, Y, 0) == null) throw e;
        }
        TileEntity tile = world.getTileEntity(0, Y, 0);
        if (tile == null) return null;
        if (this.aligned.isInstance(tile)) {
            Object alignment = Reading.call(tile, "getAlignment");
            if (alignment != null) Reading.call(alignment, "toolSetDirection", ForgeDirection.NORTH);
        }
        Supplier<String[]> description;
        Object builder = this.provider.isInstance(tile) ? Reading.call(tile, "getConstructable")
            : this.constructable.isInstance(tile) ? tile : null;
        if (builder != null) {
            Reading.call(builder, "construct", trigger.copy(), false);
            Object kind = getKind(machine);
            // GregTech says there where each hatch belongs.
            description = kind != null && Reading.find(DESCRIBED)
                .isInstance(kind) ? () -> Reading.call(kind, "getSecondaryDescription")
                    : () -> Reading.call(builder, "getStructureDescription", trigger.copy());
        } else {
            if (!Reading.<Boolean>callStatic(CONTAINER, "contains", tile.getClass())) return null;
            Object container = Reading.callStatic(CONTAINER, "get", tile.getClass());
            Object facing = Reading.getStatic(LIBRARY + "enumerable.ExtendedFacing", "DEFAULT");
            Reading.call(container, "construct", trigger.copy(), false, tile, facing);
            description = () -> Reading.call(container, "getDescription", trigger.copy());
        }
        // Nothing was added to the machine.
        if (world.places.size() < 2) return null;
        Multiblock structure = Multiblock.of(
            Item.itemRegistry.getNameForObject(item)
                .replace(':', '.') + "." + machine.getItemDamage(),
            machine);
        String[] text = description.get();
        if (text != null && text.length > 0) structure.note(() -> String.join("\n", description.get()));
        world.places.forEach((at, place) -> this.put(structure, world, at, place));
        return structure;
    }

    /**
     * The tile entity of GregTech is the same for all its things. Its pipes and cables must not be placed for a try:
     * the
     * server would tick them.
     */
    private boolean isMachineThatBuilds(ItemStack machine) {
        return !isOfGregTech(machine) || this.constructable.isInstance(getKind(machine));
    }

    private static boolean isOfGregTech(ItemStack machine) {
        return OtherMod.GREGTECH.isLoaded()
            && "gregtech:gt.blockmachines".equals(Item.itemRegistry.getNameForObject(machine.getItem()));
    }

    private static Object getKind(ItemStack machine) {
        if (!isOfGregTech(machine)) return null;
        Object[] kinds = Reading.getStatic("gregtech.api.GregTechAPI", "METATILEENTITIES");
        int damage = machine.getItemDamage();
        return damage < 0 || damage >= kinds.length ? null : kinds[damage];
    }

    /** Creating the tile entity is much cheaper than placing the block, and most have none that builds anything. */
    private boolean canBuild(BuildWorld world, Block block, int meta) {
        return this.machines.computeIfAbsent(Arrays.asList(block, meta), kind -> {
            TileEntity tile = block.hasTileEntity(meta) ? block.createTileEntity(world, meta) : null;
            return tile != null && (this.provider.isInstance(tile) || this.constructable.isInstance(tile)
                || Reading.<Boolean>callStatic(CONTAINER, "contains", tile.getClass()));
        });
    }

    private void put(Multiblock structure, BuildWorld world, ChunkCoordinates at, BuildWorld.Place place) {
        if (place.tile == null) {
            Multiblock.State state = this.plain.computeIfAbsent(
                Arrays.asList(place.block, place.meta),
                kind -> new Multiblock.State(place.block, place.meta, pick(world, at, place)));
            structure.put(at.posX, at.posY, at.posZ, state);
            return;
        }
        NBTTagCompound data = new NBTTagCompound();
        place.tile.writeToNBT(data);
        structure.put(
            at.posX,
            at.posY,
            at.posZ,
            Collections.singletonList(new Multiblock.State(place.block, place.meta, pick(world, at, place))),
            tile -> tile.readFromNBT(data));
    }

    /** The item that places this block; null leaves it to the block. */
    private static ItemStack pick(BuildWorld world, ChunkCoordinates at, BuildWorld.Place place) {
        MovingObjectPosition target = new MovingObjectPosition(
            at.posX,
            at.posY,
            at.posZ,
            ForgeDirection.UP.ordinal(),
            Vec3.createVectorHelper(at.posX, at.posY, at.posZ));
        try {
            ItemStack stack = place.block.getPickBlock(target, world, at.posX, at.posY, at.posZ, null);
            return stack == null || stack.getItem() == null ? null : stack;
        } catch (RuntimeException e) {
            return null;
        }
    }
}
