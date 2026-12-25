package com.marrybye.retromcrenewed.modules.end;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.end.tile.TileEntityShulkerBox;

import cpw.mods.fml.common.network.IGuiHandler;

public class EndGuis implements IGuiHandler {

    public static final int SHULKER_BOX = 9;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box
            ? new ContainerShulkerBox(player.inventory, box)
            : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityShulkerBox box ? EndModule.get()
            .createShulkerBoxScreen(player.inventory, box) : null;
    }
}
