package com.marrybye.retromcrenewed.common.shape.item;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.marrybye.retromcrenewed.common.shape.Shape;
import com.marrybye.retromcrenewed.common.shape.ShapeBlocks;
import com.marrybye.retromcrenewed.common.shape.ShapeMaterial;
import com.marrybye.retromcrenewed.common.shape.TileEntityShapeSign;
import com.marrybye.retromcrenewed.common.shape.block.BlockShapeHangingSign;

/** HangingSignItem of 26.4: hangs a sign under a block or between walls, wherever the player looks first. */
public class ItemShapeHangingSign extends ItemShapePart {

    public ItemShapeHangingSign() {
        super(Shape.HANGING_SIGN, CreativeTabs.tabDecorations);
        this.setMaxStackSize(16);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        boolean replaces = world.getBlock(x, y, z)
            .isReplaceable(world, x, y, z);
        if (!replaces) {
            x += Facing.offsetsXForSide[side];
            y += Facing.offsetsYForSide[side];
            z += Facing.offsetsZForSide[side];
        }
        if (!player.canPlayerEdit(x, y, z, side, stack) || !world.getBlock(x, y, z)
            .isReplaceable(world, x, y, z)) return false;
        List<ForgeDirection> looks = getLooks(player);
        ForgeDirection clicked = ForgeDirection.getOrientation(side);
        List<ForgeDirection> order = new ArrayList<>(looks);
        if (!replaces) {
            order.remove(clicked.getOpposite());
            order.add(0, clicked.getOpposite());
        }
        for (ForgeDirection look : order) {
            if (look == ForgeDirection.DOWN) continue;
            if (look == ForgeDirection.UP) {
                if (!BlockShapeHangingSign.canHangAt(world, x, y, z)) continue;
                this.hang(stack, player, world, x, y, z);
                return true;
            }
            // WallHangingSignBlock.getStateForPlacement
            for (ForgeDirection facing : order) {
                int rotation = getRotation(facing.getOpposite());
                if (facing.offsetY != 0 || facing == clicked
                    || facing == clicked.getOpposite()
                    || !BlockShapeHangingSign.canAttachAt(world, x, y, z, rotation)) continue;
                place(stack, player, world, x, y, z, rotation, TileEntityShapeSign.WALL);
                return true;
            }
        }
        return false;
    }

    /** CeilingHangingSignBlock.getStateForPlacement */
    private void hang(ItemStack stack, EntityPlayer player, World world, int x, int y, int z) {
        int quarter = (MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3) * 4 + 8 & 15;
        boolean middle = player.isSneaking() || !world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN)
            && !BlockShapeHangingSign.isBelowSign(world, x, y, z, quarter);
        int turned = MathHelper.floor_double((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5D) & 15;
        place(
            stack,
            player,
            world,
            x,
            y,
            z,
            middle ? turned : quarter,
            middle ? TileEntityShapeSign.CEILING_MIDDLE : TileEntityShapeSign.CEILING);
    }

    private static void place(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int rotation,
        int attachment) {
        if (world.isRemote) return;
        ShapeMaterial material = getMaterial(stack);
        // The neighbours are told when it is known how the sign is attached.
        if (!ShapeBlocks.place(world, x, y, z, material, Shape.HANGING_SIGN, rotation, 2)) return;
        if (world.getTileEntity(x, y, z) instanceof TileEntityShapeSign sign) {
            sign.setAttachment(attachment);
            world.notifyBlocksOfNeighborChange(x, y, z, sign.getBlockType());
            player.func_146100_a(sign);
        }
        playPlaceSound(world, x, y, z);
        --stack.stackSize;
    }

    /** RotationSegment.convertToSegment */
    private static int getRotation(ForgeDirection facing) {
        return switch (facing) {
            case WEST -> 4;
            case NORTH -> 8;
            case EAST -> 12;
            default -> 0;
        };
    }

    /** Direction.orderedByNearest */
    private static List<ForgeDirection> getLooks(EntityPlayer player) {
        float yaw = (float) Math.toRadians(player.rotationYaw);
        float pitch = (float) Math.toRadians(player.rotationPitch);
        Vec3 look = Vec3.createVectorHelper(
            -MathHelper.sin(yaw) * MathHelper.cos(pitch),
            -MathHelper.sin(pitch),
            MathHelper.cos(yaw) * MathHelper.cos(pitch));
        List<ForgeDirection> result = new ArrayList<>();
        for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) result.add(direction);
        result.sort((a, b) -> Double.compare(along(look, b), along(look, a)));
        return result;
    }

    private static double along(Vec3 look, ForgeDirection direction) {
        return look.xCoord * direction.offsetX + look.yCoord * direction.offsetY + look.zCoord * direction.offsetZ;
    }
}
