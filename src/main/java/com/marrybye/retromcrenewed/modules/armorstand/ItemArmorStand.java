package com.marrybye.retromcrenewed.modules.armorstand;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.item.ItemSimple;

/** ArmorStandItem of 26.4. */
public class ItemArmorStand extends ItemSimple {

    ItemArmorStand() {
        super("armor_stand", CreativeTabs.tabDecorations);
        setMaxStackSize(16);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (side == 0) return false;
        if (!world.getBlock(x, y, z)
            .isReplaceable(world, x, y, z)) {
            x += Facing.offsetsXForSide[side];
            y += Facing.offsetsYForSide[side];
            z += Facing.offsetsZForSide[side];
        }
        if (!player.canPlayerEdit(x, y, z, side, stack)) return false;
        float half = EntityArmorStand.WIDTH / 2;
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
            x + 0.5D - half,
            y,
            z + 0.5D - half,
            x + 0.5D + half,
            y + EntityArmorStand.HEIGHT,
            z + 0.5D + half);
        if (!world.func_147461_a(box)
            .isEmpty()
            || !world.getEntitiesWithinAABBExcludingEntity(null, box)
                .isEmpty())
            return false;
        if (!world.isRemote) {
            float turned = MathHelper.wrapAngleTo180_float(player.rotationYaw - 180);
            place(world, x, y, z, MathHelper.floor_float((turned + 22.5F) / 45) * 45, stack);
        }
        --stack.stackSize;
        return true;
    }

    static void place(World world, int x, int y, int z, float yaw, ItemStack stack) {
        EntityArmorStand stand = new EntityArmorStand(world);
        stand.setLocationAndAngles(x + 0.5D, y, z + 0.5D, yaw, 0);
        // As in Bedrock Edition, so that it can hold weapons; in 26.4 only commands give it arms.
        stand.setArms(true);
        // Like spawn eggs: the item can carry the data of the entity.
        if (stack.hasTagCompound() && stack.getTagCompound()
            .hasKey("EntityTag", 10)) {
            NBTTagCompound tag = new NBTTagCompound();
            stand.writeToNBT(tag);
            NBTTagCompound given = stack.getTagCompound()
                .getCompoundTag("EntityTag");
            for (Object key : given.func_150296_c()) tag.setTag((String) key, given.getTag((String) key));
            stand.readFromNBT(tag);
            stand.setLocationAndAngles(x + 0.5D, y, z + 0.5D, yaw, 0);
        }
        if (stack.hasDisplayName()) stand.setCustomName(stack.getDisplayName());
        world.spawnEntityInWorld(stand);
        world.playSoundAtEntity(stand, "retromcrenewed:entity.armor_stand.place", 0.75F, 0.8F);
    }
}
