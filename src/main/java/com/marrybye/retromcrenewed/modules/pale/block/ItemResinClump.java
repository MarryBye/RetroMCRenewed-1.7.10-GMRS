package com.marrybye.retromcrenewed.modules.pale.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Goes on the side that was clicked, also where there is resin on other sides already. */
public class ItemResinClump extends ItemBlock {

    public ItemResinClump(Block block) {
        super(block);
    }

    private static ForgeDirection getTarget(World world, int x, int y, int z, int side) {
        Block block = world.getBlock(x, y, z);
        return block.isReplaceable(world, x, y, z) && block.getMaterial() != Material.air ? ForgeDirection.UNKNOWN
            : ForgeDirection.getOrientation(side);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        ForgeDirection to = getTarget(world, x, y, z, side);
        x += to.offsetX;
        y += to.offsetY;
        z += to.offsetZ;
        ForgeDirection face = ForgeDirection.getOrientation(side)
            .getOpposite();
        if (stack.stackSize == 0 || y > 255 || !player.canPlayerEdit(x, y, z, side, stack)) return false;
        BlockResinClump resin = (BlockResinClump) this.field_150939_a;
        if (!resin.addFace(world, x, y, z, face)) return false;
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, resin.stepSound.func_150496_b(), 1, 0.8F);
        stack.stackSize--;
        return true;
    }

    /** Whether the client sends the click to the server at all. */
    @Override
    public boolean func_150936_a(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
        ForgeDirection to = getTarget(world, x, y, z, side);
        return BlockPaleCarpet.isSupport(
            world,
            x + to.offsetX,
            y + to.offsetY,
            z + to.offsetZ,
            ForgeDirection.getOrientation(side)
                .getOpposite());
    }
}
