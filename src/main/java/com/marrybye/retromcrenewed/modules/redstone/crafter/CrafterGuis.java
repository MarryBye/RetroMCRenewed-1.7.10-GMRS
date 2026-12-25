package com.marrybye.retromcrenewed.modules.redstone.crafter;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.modules.redstone.RedstoneModule;

import cpw.mods.fml.common.network.IGuiHandler;

public class CrafterGuis implements IGuiHandler {

    private final RedstoneModule module;

    public CrafterGuis(RedstoneModule module) {
        this.module = module;
    }

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityCrafter crafter
            ? new ContainerCrafter(player.inventory, crafter)
            : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileEntityCrafter crafter
            ? this.module.createCrafterScreen(player.inventory, crafter)
            : null;
    }
}
