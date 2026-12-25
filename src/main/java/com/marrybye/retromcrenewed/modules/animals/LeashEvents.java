package com.marrybye.retromcrenewed.modules.animals;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import com.marrybye.retromcrenewed.common.leash.ILeashed;
import com.marrybye.retromcrenewed.common.leash.Leashes;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Clicks with leashes, as in Entity.interact and LeashFenceKnotEntity.interact of 26.4. */
public final class LeashEvents {

    @SubscribeEvent
    public void onInteract(EntityInteractEvent event) {
        if (!Leashes.isEnabled() || event.isCanceled()) return;
        EntityPlayer player = event.entityPlayer;
        boolean isDone = event.target instanceof EntityLeashKnot ? useKnot(player, event.target)
            : use(player, event.target);
        if (!isDone) return;
        event.setCanceled(true);
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && held.stackSize <= 0) player.destroyCurrentEquippedItem();
    }

    private static boolean use(EntityPlayer player, Entity target) {
        World world = target.worldObj;
        if (!Leashes.canBeLeashed(target) && Leashes.getHolder(target) == null || !target.isEntityAlive()) return false;
        if (player.isSneaking() && !(target instanceof EntityLivingBase living && living.isChild())) {
            List<Entity> held = Leashes.findLeashedTo(player, target);
            held.removeIf(entity -> !Leashes.canAttach(entity, target));
            if (!held.isEmpty()) {
                if (!world.isRemote) {
                    Leashes.moveAll(held, target);
                    target.playSound(Leashes.TIED, 1, 1);
                }
                return true;
            }
        }
        if (cut(player, target)) return true;
        Entity holder = Leashes.getHolder(target);
        if (holder == player) {
            if (!world.isRemote) {
                Leashes.detach(target, !player.capabilities.isCreativeMode);
                target.playSound(Leashes.UNTIED, 1, 1);
            }
            return true;
        }
        ItemStack stack = player.getCurrentEquippedItem();
        if (stack == null || stack.getItem() != Items.lead
            || holder instanceof EntityPlayer
            || !Leashes.canAttach(target, player)) return false;
        if (world.isRemote) return true;
        if (holder != null) Leashes.detach(target, true);
        Leashes.attach(target, player);
        target.playSound(Leashes.TIED, 1, 1);
        if (!player.capabilities.isCreativeMode) stack.stackSize--;
        return true;
    }

    /** Shears cut the leash of something and all that it holds. */
    private static boolean cut(EntityPlayer player, Entity target) {
        ItemStack stack = player.getCurrentEquippedItem();
        if (stack == null || !(stack.getItem() instanceof ItemShears)) return false;
        List<Entity> leashed = Leashes.findLeashedTo(target, target);
        if (Leashes.getHolder(target) != null) leashed.add(target);
        if (leashed.isEmpty()) return false;
        if (target.worldObj.isRemote) return true;
        for (Entity entity : leashed) Leashes.detach(entity, true);
        target.playSound("mob.sheep.shear", 1, 1);
        stack.damageItem(1, player);
        return true;
    }

    private static boolean useKnot(EntityPlayer player, Entity knot) {
        if (cut(player, knot)) return true;
        if (knot.worldObj.isRemote) return true;
        boolean isMoved = Leashes.moveAll(Leashes.findLeashedTo(player, knot), knot);
        if (!isMoved && !player.isSneaking()) isMoved = Leashes.moveAll(Leashes.findLeashedTo(knot, knot), player);
        if (isMoved) player.worldObj.playSoundAtEntity(player, Leashes.TIED, 1, 1);
        return true;
    }

    /** Mobs are told by the game itself. */
    @SubscribeEvent
    public void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.target instanceof ILeashed) || Leashes.getHolder(event.target) == null) return;
        ((EntityPlayerMP) event.entityPlayer).playerNetServerHandler
            .sendPacket(new S1BPacketEntityAttach(1, event.target, Leashes.getHolder(event.target)));
    }
}
