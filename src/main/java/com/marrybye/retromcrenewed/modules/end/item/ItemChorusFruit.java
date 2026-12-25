package com.marrybye.retromcrenewed.modules.end.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

import com.marrybye.retromcrenewed.RetroMCRenewed;

/** Teleports whoever eats it, TeleportRandomlyConsumeEffect of 26.4. */
public class ItemChorusFruit extends ItemFood {

    private static final int TRIES = 16;
    private static final double DIAMETER = 16;
    private static final int COOLDOWN = 20;
    private static final int PARTICLES = 128;
    private static final String EATEN = "RMC_ChorusEaten";

    public ItemChorusFruit() {
        super(4, 0.3F, false);
        this.setAlwaysEdible();
        this.setTextureName(RetroMCRenewed.MODID + ":chorus_fruit");
        this.setUnlocalizedName(RetroMCRenewed.MODID + ".chorus_fruit");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        long passed = world.getTotalWorldTime() - player.getEntityData()
            .getLong(EATEN);
        return passed >= 0 && passed < COOLDOWN ? stack : super.onItemRightClick(stack, world, player);
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        player.getEntityData()
            .setLong(EATEN, world.getTotalWorldTime());
        if (world instanceof WorldServer server) teleport(server, player);
    }

    private static void teleport(WorldServer world, EntityLivingBase entity) {
        int height = world.provider.getActualHeight();
        for (int i = 0; i < TRIES; i++) {
            double x = entity.posX + (world.rand.nextDouble() - 0.5D) * DIAMETER;
            double y = MathHelper
                .clamp_double(entity.posY + (world.rand.nextDouble() - 0.5D) * DIAMETER, 0, height - 1);
            double z = entity.posZ + (world.rand.nextDouble() - 0.5D) * DIAMETER;
            if (entity.isRiding()) entity.mountEntity(null);
            if (teleport(world, entity, x, y, z)) return;
        }
    }

    /** LivingEntity.randomTeleport: to the next ground below the place, if there is room. */
    private static boolean teleport(WorldServer world, EntityLivingBase entity, double x, double y, double z) {
        int blockX = MathHelper.floor_double(x);
        int blockZ = MathHelper.floor_double(z);
        int below = MathHelper.floor_double(y) - 1;
        if (!world.blockExists(blockX, below, blockZ)) return false;
        while (below > 0 && !world.getBlock(blockX, below, blockZ)
            .getMaterial()
            .blocksMovement()) {
            below--;
            y--;
        }
        if (below <= 0) return false;
        double oldX = entity.posX;
        double oldY = entity.boundingBox.minY;
        double oldZ = entity.posZ;
        var box = entity.boundingBox.getOffsetBoundingBox(x - oldX, y - oldY, z - oldZ);
        if (!world.getCollidingBoundingBoxes(entity, box)
            .isEmpty() || world.isAnyLiquid(box)) return false;
        EnderTeleportEvent event = new EnderTeleportEvent(entity, x, y, z, 0);
        if (MinecraftForge.EVENT_BUS.post(event)) return false;
        if (entity instanceof EntityPlayerMP player) {
            player.setPositionAndUpdate(event.targetX, event.targetY, event.targetZ);
        } else entity.setPosition(event.targetX, event.targetY, event.targetZ);
        entity.fallDistance = 0;
        world.playSoundAtEntity(entity, RetroMCRenewed.MODID + ":item.chorus_fruit.teleport", 1, 1);
        for (int i = 0; i < PARTICLES; i++) {
            double way = world.rand.nextDouble();
            world.func_147487_a(
                "portal",
                oldX + (event.targetX - oldX) * way + (world.rand.nextDouble() - 0.5D) * entity.width * 2,
                oldY + (event.targetY - oldY) * way + world.rand.nextDouble() * entity.height,
                oldZ + (event.targetZ - oldZ) * way + (world.rand.nextDouble() - 0.5D) * entity.width * 2,
                1,
                0,
                0,
                0,
                0.1D);
        }
        return true;
    }
}
