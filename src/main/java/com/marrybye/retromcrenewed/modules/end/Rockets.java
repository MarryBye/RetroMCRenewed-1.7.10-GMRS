package com.marrybye.retromcrenewed.modules.end;

import java.util.List;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.marrybye.retromcrenewed.common.entity.IModernRocket;
import com.marrybye.retromcrenewed.common.entity.Offhand;
import com.marrybye.retromcrenewed.modules.movement.Gliding;

/** What firework rockets do since 1.9: they push gliding players and hurt what is around them. */
public final class Rockets {

    private static final int ITEM_DATA = 8;
    private static final double RADIUS = 5;
    /** The hand is to the side of the look. */
    private static final float HAND_ANGLE = 80;

    private Rockets() {}

    static void init() {
        if (EndConfig.modernFireworks)
            BlockDispenser.dispenseBehaviorRegistry.putObject(Items.fireworks, new BehaviorDefaultDispenseItem() {

                @Override
                protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
                    EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
                    IPosition position = BlockDispenser.func_149939_a(source);
                    EntityFireworkRocket rocket = new EntityFireworkRocket(
                        source.getWorld(),
                        position.getX(),
                        position.getY(),
                        position.getZ(),
                        stack.splitStack(1));
                    ((IModernRocket) rocket).rocket$shoot(
                        facing.getFrontOffsetX(),
                        facing.getFrontOffsetY(),
                        facing.getFrontOffsetZ(),
                        0.5F,
                        1);
                    source.getWorld()
                        .spawnEntityInWorld(rocket);
                    return stack;
                }

                @Override
                protected void playDispenseSound(IBlockSource source) {
                    source.getWorld()
                        .playAuxSFX(1004, source.getXInt(), source.getYInt(), source.getZInt(), 0);
                }
            });
    }

    public static void setFlight(ItemStack rocket, byte flight) {
        if (!rocket.hasTagCompound()) rocket.setTagCompound(new NBTTagCompound());
        NBTTagCompound fireworks = rocket.getTagCompound()
            .getCompoundTag("Fireworks");
        fireworks.setByte("Flight", flight);
        rocket.getTagCompound()
            .setTag("Fireworks", fireworks);
    }

    /** Uses up a rocket to push a gliding player. */
    public static ItemStack boost(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return stack;
        EntityFireworkRocket rocket = new EntityFireworkRocket(world, player.posX, player.posY, player.posZ, stack);
        ((IModernRocket) rocket).rocket$attachTo(player);
        world.spawnEntityInWorld(rocket);
        if (!player.capabilities.isCreativeMode) stack.stackSize--;
        return stack;
    }

    /** One tick of an attached rocket. */
    public static void follow(EntityFireworkRocket rocket, EntityLivingBase target) {
        double x = target.posX;
        double z = target.posZ;
        if (target instanceof EntityPlayer player && Gliding.isGliding(player)) {
            Vec3 look = target.getLookVec();
            target.motionX += look.xCoord * 0.1D + (look.xCoord * 1.5D - target.motionX) * 0.5D;
            target.motionY += look.yCoord * 0.1D + (look.yCoord * 1.5D - target.motionY) * 0.5D;
            target.motionZ += look.zCoord * 0.1D + (look.zCoord * 1.5D - target.motionZ) * 0.5D;
            ItemStack offhand = Offhand.getItem(player);
            ItemStack held = Offhand.getMainItem(player);
            boolean left = offhand != null && offhand.getItem() == Items.fireworks
                && (held == null || held.getItem() != Items.fireworks);
            double angle = Math.toRadians(target.rotationYaw + (left ? -HAND_ANGLE : HAND_ANGLE));
            x -= Math.sin(angle) * 0.5D;
            z += Math.cos(angle) * 0.5D;
        }
        rocket.setPosition(x, target.boundingBox.minY, z);
        rocket.motionX = target.motionX;
        rocket.motionY = target.motionY;
        rocket.motionZ = target.motionZ;
    }

    private static int countStars(EntityFireworkRocket rocket) {
        ItemStack stack = rocket.getDataWatcher()
            .getWatchableObjectItemStack(ITEM_DATA);
        return stack == null || !stack.hasTagCompound() ? 0
            : stack.getTagCompound()
                .getCompoundTag("Fireworks")
                .getTagList("Explosions", 10)
                .tagCount();
    }

    /** Whether the rocket goes off in this tick: at a mob, or with a star at a block. */
    @SuppressWarnings("unchecked")
    public static boolean isHitting(EntityFireworkRocket rocket, Entity owner) {
        if (!EndConfig.modernFireworks) return false;
        Vec3 from = Vec3.createVectorHelper(rocket.posX, rocket.posY, rocket.posZ);
        Vec3 to = from.addVector(rocket.motionX, rocket.motionY, rocket.motionZ);
        // The trace changes its first vector.
        if (countStars(rocket) > 0
            && rocket.worldObj.func_147447_a(from.addVector(0, 0, 0), to, false, true, false) != null) return true;
        AxisAlignedBB path = rocket.boundingBox.addCoord(rocket.motionX, rocket.motionY, rocket.motionZ)
            .expand(1, 1, 1);
        for (Entity entity : (List<Entity>) rocket.worldObj.getEntitiesWithinAABBExcludingEntity(rocket, path)) {
            if (entity == owner || !entity.canBeCollidedWith()) continue;
            AxisAlignedBB box = entity.boundingBox.expand(0.3D, 0.3D, 0.3D);
            if (box.isVecInside(from) || box.calculateIntercept(from, to) != null) return true;
        }
        return false;
    }

    /** The damage of the stars. */
    @SuppressWarnings("unchecked")
    public static void hurt(EntityFireworkRocket rocket, EntityLivingBase owner) {
        int stars = countStars(rocket);
        if (stars == 0 || !EndConfig.modernFireworks) return;
        float damage = 5 + stars * 2;
        DamageSource source = new EntityDamageSourceIndirect("fireworks", rocket, owner).setExplosion();
        boolean attached = ((IModernRocket) rocket).rocket$isAttached();
        if (attached && owner != null) owner.attackEntityFrom(source, damage);
        Vec3 center = Vec3.createVectorHelper(rocket.posX, rocket.posY, rocket.posZ);
        for (EntityLivingBase target : (List<EntityLivingBase>) rocket.worldObj
            .getEntitiesWithinAABB(EntityLivingBase.class, rocket.boundingBox.expand(RADIUS, RADIUS, RADIUS))) {
            double distance = rocket.getDistance(target.posX, target.boundingBox.minY, target.posZ);
            if (attached && target == owner || distance > RADIUS || !canSee(rocket.worldObj, center, target)) continue;
            target.attackEntityFrom(source, damage * (float) Math.sqrt((RADIUS - distance) / RADIUS));
        }
    }

    private static boolean canSee(World world, Vec3 center, EntityLivingBase target) {
        for (int step = 0; step < 2; step++) {
            Vec3 to = Vec3
                .createVectorHelper(target.posX, target.boundingBox.minY + target.height * 0.5D * step, target.posZ);
            if (world.func_147447_a(center.addVector(0, 0, 0), to, false, true, false) == null) return true;
        }
        return false;
    }
}
