package com.marrybye.retromcrenewed.modules.nature.item;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.item.ItemBlockVariants;
import com.marrybye.retromcrenewed.modules.nature.NatureBlocks;
import com.marrybye.retromcrenewed.modules.nature.block.BlockCandle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Candles; up to four of one colour stand together. */
public class ItemCandle extends ItemBlockVariants {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemCandle(Block block) {
        super(block);
    }

    /** The distance to the block that gets another candle: 0 for the clicked one, 1 for the one before it, or -1. */
    private static int findPlace(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
        if (player.isSneaking()) return -1;
        BlockCandle candle = (BlockCandle) NatureBlocks.candle;
        if (candle.canAdd(world, x, y, z, stack.getItemDamage())) return 0;
        return candle.canAdd(
            world,
            x + Facing.offsetsXForSide[side],
            y + Facing.offsetsYForSide[side],
            z + Facing.offsetsZForSide[side],
            stack.getItemDamage()) ? 1 : -1;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        int place = findPlace(world, x, y, z, side, player, stack);
        if (place < 0) return super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
        x += Facing.offsetsXForSide[side] * place;
        y += Facing.offsetsYForSide[side] * place;
        z += Facing.offsetsZForSide[side] * place;
        if (!player.canPlayerEdit(x, y, z, side, stack)) return false;
        ((BlockCandle) NatureBlocks.candle).add(world, x, y, z);
        Block.SoundType sound = NatureBlocks.candle.stepSound;
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            sound.func_150496_b(),
            (sound.getVolume() + 1) / 2,
            sound.getPitch() * 0.8F);
        stack.stackSize--;
        return true;
    }

    /** Whether the client asks the server at all. */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean func_150936_a(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
        return findPlace(world, x, y, z, side, player, stack) >= 0
            || super.func_150936_a(world, x, y, z, side, player, stack);
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int meta) {
        if (!super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, 0)) return false;
        BlockCandle.setColor(world, x, y, z, stack.getItemDamage());
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[BlockCandle.COLORS];
        for (int color = 0; color < this.icons.length; color++)
            this.icons[color] = register.registerIcon(RetroMCRenewed.MODID + ":" + BlockCandle.getCandleName(color));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.icons[damage >= 0 && damage < this.icons.length ? damage : 0];
    }
}
