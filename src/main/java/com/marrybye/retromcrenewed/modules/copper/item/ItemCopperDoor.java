package com.marrybye.retromcrenewed.modules.copper.item;

import java.util.stream.IntStream;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.ItemVariants;
import com.marrybye.retromcrenewed.modules.copper.CopperFamily;
import com.marrybye.retromcrenewed.modules.copper.block.BlockCopperDoor;

/** Places the copper doors; the damage is the state. Their metadata has no room for it, so they are eight blocks. */
public class ItemCopperDoor extends ItemVariants {

    private final Block[] doors;

    public ItemCopperDoor(Block[] doors) {
        super(
            "item_copper_doors",
            CreativeTabs.tabRedstone,
            IntStream.range(0, CopperFamily.STATES)
                .mapToObj(state -> CopperFamily.getName(BlockCopperDoor.KIND, state))
                .toArray(String[]::new));
        this.doors = doors;
        for (int state = 0; state < doors.length; state++) this.add(this.getName(state), "item_" + this.getName(state));
    }

    @Override
    protected String getTexture(String name) {
        return name.replace("waxed_", "");
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (side != 1) return false;
        ++y;
        Block door = this.doors[stack.getItemDamage() & this.doors.length - 1];
        if (!player.canPlayerEdit(x, y, z, side, stack) || !player.canPlayerEdit(x, y + 1, z, side, stack)
            || !door.canPlaceBlockAt(world, x, y, z)) return false;
        int direction = MathHelper.floor_double((player.rotationYaw + 180) * 4 / 360 - 0.5D) & 3;
        ItemDoor.placeDoorBlock(world, x, y, z, direction, door);
        world.playSoundEffect(
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            door.stepSound.func_150496_b(),
            (door.stepSound.getVolume() + 1) / 2,
            door.stepSound.getPitch() * 0.8F);
        --stack.stackSize;
        return true;
    }
}
