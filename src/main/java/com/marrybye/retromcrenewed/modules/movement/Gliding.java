package com.marrybye.retromcrenewed.modules.movement;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import com.marrybye.retromcrenewed.common.entity.IPlayerResizeable;

/** Flying with an elytra: the parts of LivingEntity and Player of 26.4 for it. */
public final class Gliding {

    private static final int CHEST = 2;
    private static final int DAMAGE_INTERVAL = 20;
    private static final double GRAVITY = 0.08D;
    private static final double SLOW_GRAVITY = 0.01D;
    private static final DamageSource FLY_INTO_WALL = new DamageSource("flyIntoWall").setDamageBypassesArmor();

    /** Effects of another module that change the flight. */
    private static Potion levitation;
    private static Potion slowFalling;

    private Gliding() {}

    /** Only while the game starts. */
    public static void setEffects(Potion levitation, Potion slowFalling) {
        Gliding.levitation = levitation;
        Gliding.slowFalling = slowFalling;
    }

    public static boolean isGliding(EntityPlayer player) {
        return ((IPlayerResizeable) player).isGliding();
    }

    private static boolean canGlide(EntityPlayer player) {
        ItemStack worn = player.inventory.armorItemInSlot(CHEST);
        return !player.onGround && !player.isRiding()
            && !player.capabilities.isFlying
            && !isActive(player, levitation)
            && worn != null
            && worn.getItem() instanceof IGliderItem glider
            && glider.canGlide(worn);
    }

    private static boolean isActive(EntityPlayer player, Potion effect) {
        return effect != null && player.isPotionActive(effect);
    }

    /** Whether the player glides from now on. */
    public static boolean start(EntityPlayer player) {
        if (isGliding(player) || !canGlide(player) || player.isInWater() || player.handleLavaMovement()) return false;
        ((IPlayerResizeable) player).setGliding(true);
        return true;
    }

    /** On the server for every tick of a gliding player. */
    public static void tick(EntityPlayer player, int ticks) {
        if (player.motionY > -0.5D && player.fallDistance > 1) player.fallDistance = 1;
        if (!canGlide(player)) {
            ((IPlayerResizeable) player).setGliding(false);
        } else if (ticks % DAMAGE_INTERVAL == 0) {
            player.inventory.armorItemInSlot(CHEST)
                .damageItem(1, player);
        }
    }

    /** Moves the player for one tick. */
    public static void travel(EntityPlayer player) {
        double speed = getHorizontalSpeed(player);
        accelerate(player, speed);
        player.moveEntity(player.motionX, player.motionY, player.motionZ);
        if (player.worldObj.isRemote || !player.isCollidedHorizontally) return;
        float damage = (float) ((speed - getHorizontalSpeed(player)) * 10 - 3);
        if (damage <= 0) return;
        player.playSound((int) damage > 4 ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small", 1, 1);
        player.attackEntityFrom(FLY_INTO_WALL, damage);
    }

    private static double getHorizontalSpeed(EntityPlayer player) {
        return Math.sqrt(player.motionX * player.motionX + player.motionZ * player.motionZ);
    }

    private static void accelerate(EntityPlayer player, double speed) {
        Vec3 look = player.getLookVec();
        float pitch = player.rotationPitch * (float) Math.PI / 180;
        double lookLength = Math.sqrt(look.xCoord * look.xCoord + look.zCoord * look.zCoord);
        double lift = Math.cos(pitch) * Math.cos(pitch);
        double gravity = player.motionY <= 0 && isActive(player, slowFalling) ? SLOW_GRAVITY : GRAVITY;
        player.motionY += gravity * (-1 + lift * 0.75D);
        if (lookLength > 0) {
            double x = look.xCoord / lookLength;
            double z = look.zCoord / lookLength;
            if (player.motionY < 0) {
                double push = player.motionY * -0.1D * lift;
                player.motionX += x * push;
                player.motionY += push;
                player.motionZ += z * push;
            }
            if (pitch < 0) {
                double climb = speed * -MathHelper.sin(pitch) * 0.04D;
                player.motionX -= x * climb;
                player.motionY += climb * 3.2D;
                player.motionZ -= z * climb;
            }
            player.motionX += (x * speed - player.motionX) * 0.1D;
            player.motionZ += (z * speed - player.motionZ) * 0.1D;
        }
        player.motionX *= 0.99F;
        player.motionY *= 0.98F;
        player.motionZ *= 0.99F;
    }
}
