package com.marrybye.retromcrenewed.modules.nether.item;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.modules.nether.NetherBlocks;
import com.marrybye.retromcrenewed.modules.nether.NetherModule;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A compass of 26.4 with a LodestoneTracker. It is an item of its own, because all compasses of 1.7.10 share one
 * picture. The names of the data are those that 1.16 used.
 */
public class ItemLodestoneCompass extends Item {

    private static final int FRAMES = 32;
    private static final String DIMENSION = "LodestoneDimension";
    private static final String TRACKED = "LodestoneTracked";

    @SideOnly(Side.CLIENT)
    private IIcon[] frames;

    public ItemLodestoneCompass() {
        this.setUnlocalizedName(RetroMCRenewed.MODID + ".lodestone_compass");
    }

    public static ItemStack create(ItemStack from, World world, int x, int y, int z) {
        ItemStack compass = new ItemStack(NetherBlocks.lodestoneCompass);
        NBTTagCompound tag = from.hasTagCompound() ? (NBTTagCompound) from.getTagCompound()
            .copy() : new NBTTagCompound();
        tag.setIntArray("LodestonePos", new int[] { x, y, z });
        tag.setInteger(DIMENSION, world.provider.dimensionId);
        tag.setBoolean(TRACKED, true);
        compass.setTagCompound(tag);
        return compass;
    }

    /** x, y and z in this dimension, or null. */
    private static int[] getTarget(ItemStack stack, World world) {
        if (!stack.hasTagCompound() || stack.getTagCompound()
            .getInteger(DIMENSION) != world.provider.dimensionId) return null;
        int[] target = stack.getTagCompound()
            .getIntArray("LodestonePos");
        return target.length == 3 ? target : null;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity holder, int slot, boolean held) {
        int[] target = world.isRemote ? null : getTarget(stack, world);
        if (target == null || !stack.getTagCompound()
            .getBoolean(TRACKED) || !world.blockExists(target[0], target[1], target[2])) return;
        if (world.getBlock(target[0], target[1], target[2]) != NetherBlocks.lodestone) stack.getTagCompound()
            .removeTag("LodestonePos");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack, int pass) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.frames = new IIcon[FRAMES];
        for (int i = 0; i < FRAMES; ++i) {
            this.frames[i] = register.registerIcon(RetroMCRenewed.MODID + ":compass_" + (i < 10 ? "0" : "") + i);
        }
        this.itemIcon = this.frames[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        Entity player = NetherModule.get()
            .getViewer();
        if (player == null) return this.itemIcon;
        int[] target = getTarget(stack, player.worldObj);
        // The first model of the file is the 16th picture.
        int frame = FRAMES / 2 + (int) Math.floor(getAngle(player, target) * FRAMES + 0.5D);
        return this.frames[Math.floorMod(frame, FRAMES)];
    }

    @SideOnly(Side.CLIENT)
    private static double getAngle(Entity player, int[] target) {
        if (target == null) return NetherModule.get()
            .getSpin();
        double angle = Math.atan2(target[2] + 0.5D - player.posZ, target[0] + 0.5D - player.posX) / (Math.PI * 2);
        return 0.5D - (player.rotationYaw / 360 - 0.25D - angle);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return this.getIconIndex(stack);
    }
}
