package com.marrybye.retromcrenewed.common.mount;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;

import cpw.mods.fml.common.network.IGuiHandler;

/** The screen of every {@link IChestMount}. The place in the world is the number of the animal. */
public abstract class MountGuis implements IGuiHandler {

    public static final int GUI = 11;

    public static void open(EntityPlayer player, Entity mount) {
        if (!mount.worldObj.isRemote)
            player.openGui(RetroMCRenewed.instance, GUI, mount.worldObj, mount.getEntityId(), 0, 0);
    }

    private static ContainerMount createContainer(EntityPlayer player, World world, int id) {
        return world.getEntityByID(id) instanceof EntityLivingBase mount && mount instanceof IChestMount
            ? new ContainerMount(player.inventory, mount)
            : null;
    }

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return createContainer(player, world, x);
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        ContainerMount container = createContainer(player, world, x);
        return container == null ? null : this.createScreen(player, container);
    }

    /** Only on the client. */
    protected abstract Object createScreen(EntityPlayer player, ContainerMount container);
}
