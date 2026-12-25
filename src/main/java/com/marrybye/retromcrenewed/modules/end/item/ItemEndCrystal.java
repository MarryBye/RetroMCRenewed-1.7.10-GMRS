package com.marrybye.retromcrenewed.modules.end.item;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.ItemSimple;
import com.marrybye.retromcrenewed.modules.end.dragon.DragonFight;
import com.marrybye.retromcrenewed.modules.end.dragon.IModernCrystal;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** EndCrystalItem of 26.4. */
public class ItemEndCrystal extends ItemSimple {

    public ItemEndCrystal() {
        super("end_crystal", CreativeTabs.tabCombat);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        Block block = world.getBlock(x, y, z);
        if (block != Blocks.obsidian && block != Blocks.bedrock || !world.isAirBlock(x, y + 1, z)
            || !player.canPlayerEdit(x, y + 1, z, side, stack)) return false;
        AxisAlignedBB room = AxisAlignedBB.getBoundingBox(x, y + 1, z, x + 1, y + 3, z + 1);
        if (!world.getEntitiesWithinAABBExcludingEntity(null, room)
            .isEmpty()) return false;
        if (world.isRemote) return true;
        EntityEnderCrystal crystal = new EntityEnderCrystal(world);
        crystal.setPosition(x + 0.5D, y + 1, z + 0.5D);
        ((IModernCrystal) crystal).setShowsBottom(false);
        world.spawnEntityInWorld(crystal);
        DragonFight fight = DragonFight.get(world);
        if (fight != null) fight.tryRespawn();
        stack.stackSize--;
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack, int pass) {
        return true;
    }
}
