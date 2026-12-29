package com.marrybye.retromcrenewed.modules.workstations;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.workstations.block.BlockFurnaceMachine;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityBarrel;
import com.marrybye.retromcrenewed.modules.workstations.block.TileEntityMachineFurnace;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerBarrel;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerCartographyTable;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerEnchantingTable;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerFletchingTable;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerGrindstone;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerLoom;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerMachineFurnace;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerPocketStonecutter;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerPocketWorkbench;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerSmithingTable;
import com.marrybye.retromcrenewed.modules.workstations.container.ContainerStonecutter;

import cpw.mods.fml.common.network.IGuiHandler;

public class WorkstationGuis implements IGuiHandler {

    public static final int GUI_GRINDSTONE = 1;
    public static final int GUI_BLAST_FURNACE = 2;
    public static final int GUI_SMOKER = 3;
    public static final int GUI_BARREL = 4;
    public static final int GUI_STONECUTTER = 5;
    public static final int GUI_CARTOGRAPHY_TABLE = 6;
    public static final int GUI_LOOM = 7;
    public static final int GUI_SMITHING_TABLE = 8;
    /** The numbers between belong to other modules, see {@code ModGuis}. */
    public static final int GUI_FLETCHING_TABLE = 12;
    public static final int GUI_ENCHANTING_TABLE = 13;
    /** One for each {@link PocketStation}. */
    public static final int GUI_POCKET = 14;
    static final int GUI_LAST_POCKET = GUI_POCKET + 2;

    public static Container createPocket(int id, EntityPlayer player, int x, int y, int z) {
        PocketStation station = PocketStation.ofGui(id);
        return station == PocketStation.CRAFTING_TABLE ? new ContainerPocketWorkbench(player)
            : new ContainerPocketStonecutter(player, station, x, y, z);
    }

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id >= GUI_POCKET) return createPocket(id, player, x, y, z);
        if (id == GUI_GRINDSTONE) {
            if (WorkstationBlocks.grindstone == null || world.getBlock(x, y, z) != WorkstationBlocks.grindstone) {
                return null;
            }
            return new ContainerGrindstone(player.inventory, world, x, y, z);
        }
        if (id == GUI_BLAST_FURNACE || id == GUI_SMOKER) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityMachineFurnace) {
                TileEntityMachineFurnace furnace = (TileEntityMachineFurnace) tile;
                boolean expectedBlast = id == GUI_BLAST_FURNACE;
                if ((furnace.getKind() == BlockFurnaceMachine.FurnaceKind.BLAST_FURNACE) == expectedBlast) {
                    return new ContainerMachineFurnace(player.inventory, furnace);
                }
            }
            return null;
        }
        if (id == GUI_BARREL) {
            TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityBarrel) {
                return new ContainerBarrel(player.inventory, (TileEntityBarrel) tile, x, y, z);
            }
            return null;
        }
        if (id == GUI_STONECUTTER) {
            if (WorkstationBlocks.stonecutter == null || world.getBlock(x, y, z) != WorkstationBlocks.stonecutter) {
                return null;
            }
            return new ContainerStonecutter(player.inventory, world, x, y, z);
        }
        if (id == GUI_CARTOGRAPHY_TABLE) {
            if (WorkstationBlocks.cartographyTable == null
                || world.getBlock(x, y, z) != WorkstationBlocks.cartographyTable) {
                return null;
            }
            return new ContainerCartographyTable(player.inventory, world, x, y, z);
        }
        if (id == GUI_LOOM) {
            if (WorkstationBlocks.loom == null || world.getBlock(x, y, z) != WorkstationBlocks.loom) {
                return null;
            }
            return new ContainerLoom(player.inventory, world, x, y, z);
        }
        if (id == GUI_SMITHING_TABLE) {
            if (WorkstationBlocks.smithingTable == null || world.getBlock(x, y, z) != WorkstationBlocks.smithingTable) {
                return null;
            }
            return new ContainerSmithingTable(player.inventory, world, x, y, z);
        }
        if (id == GUI_ENCHANTING_TABLE) return new ContainerEnchantingTable(player.inventory, world, x, y, z);
        if (id == GUI_FLETCHING_TABLE) {
            return world.getBlock(x, y, z) == WorkstationBlocks.fletchingTable
                ? new ContainerFletchingTable(player.inventory, world, x, y, z)
                : null;
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return WorkstationsModule.get()
            .createClientGui(id, player, world, x, y, z);
    }
}
