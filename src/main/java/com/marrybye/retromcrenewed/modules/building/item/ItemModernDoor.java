package com.marrybye.retromcrenewed.modules.building.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.RetroMCRenewed;
import com.marrybye.retromcrenewed.common.registry.ModTabs;

/** Places a door. {@link ItemDoor} only knows the doors of 1.7.10. */
public class ItemModernDoor extends Item {

    private final Block door;

    public ItemModernDoor(String wood, Block door) {
        this.door = door;
        this.setUnlocalizedName(RetroMCRenewed.MODID + "." + wood + "_door");
        this.setTextureName(RetroMCRenewed.MODID + ":" + wood + "_door");
        this.setCreativeTab(ModTabs.VILLAGE);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (side != 1) {
            return false;
        }
        ++y;
        if (!player.canPlayerEdit(x, y, z, side, stack) || !player.canPlayerEdit(x, y + 1, z, side, stack)
            || !this.door.canPlaceBlockAt(world, x, y, z)) {
            return false;
        }
        int direction = MathHelper.floor_double((player.rotationYaw + 180.0F) * 4.0F / 360.0F - 0.5D) & 3;
        ItemDoor.placeDoorBlock(world, x, y, z, direction, this.door);
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            this.door.stepSound.func_150496_b(),
            (this.door.stepSound.getVolume() + 1.0F) / 2.0F,
            this.door.stepSound.getPitch() * 0.8F);
        --stack.stackSize;
        return true;
    }
}
